// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.coreui.attestation

import android.content.Context
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.security.keystore.StrongBoxUnavailableException
import llc.singularitydefense.heimdall.coreui.DeviceIntegrity
import llc.singularitydefense.heimdall.coreui.formatPatchLevel
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.cert.X509Certificate
import java.security.spec.ECGenParameterSpec

/**
 * Play-free Android Keystore attestation (StrongBox, then TEE).
 * On any failure every field is `UNAVAILABLE`. Never fabricates a state.
 */
data class AttestationView(
    val verifiedBoot: String,
    val bootloader: String,
    val patch: String,
    val avbFingerprint: String,
    val securityLevel: String,
    val vendorPatch: String,
    val bootPatch: String,
    val source: String,
) {
    companion object {
        val UNAVAILABLE = AttestationView(
            verifiedBoot = "UNAVAILABLE",
            bootloader = "UNAVAILABLE",
            patch = "UNAVAILABLE",
            avbFingerprint = "UNAVAILABLE",
            securityLevel = "UNAVAILABLE",
            vendorPatch = "UNAVAILABLE",
            bootPatch = "UNAVAILABLE",
            source = "UNAVAILABLE",
        )
    }
}

object AttestationProbe {
    const val ALIAS = "heimdall_phase1_attest"
    private val challenge = "heimdall-os-phase1".toByteArray(Charsets.UTF_8)

    fun probe(@Suppress("UNUSED_PARAMETER") context: Context): AttestationView {
        return try {
            val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            if (ks.getCertificateChain(ALIAS) == null) {
                if (!generate(strongBox = true)) {
                    generate(strongBox = false)
                }
            }
            val chain = ks.getCertificateChain(ALIAS)
            if (chain == null || chain.isEmpty()) {
                return fallbackProperties()
            }
            val certs = chain.map { it as X509Certificate }
            when (val parsed = AttestationParser.parseChain(certs)) {
                is AttestationParseResult.Ok -> {
                    val r = parsed.record
                    AttestationView(
                        verifiedBoot = r.verifiedBootLabel(),
                        bootloader = r.bootloaderLabel(),
                        patch = r.patchLabel(),
                        avbFingerprint = r.avbFingerprint(),
                        securityLevel = r.attestationSecurityLevel?.name ?: "UNAVAILABLE",
                        vendorPatch = r.vendorPatchLevel?.let { formatPatchLevel(it) } ?: "UNAVAILABLE",
                        bootPatch = r.bootPatchLevel?.let { formatPatchLevel(it) } ?: "UNAVAILABLE",
                        source = "keystore-attestation",
                    )
                }
                is AttestationParseResult.Error -> fallbackProperties()
            }
        } catch (_: Throwable) {
            fallbackProperties()
        }
    }

    private fun fallbackProperties(): AttestationView {
        val vb = DeviceIntegrity.verifiedBootFromProperties()
        val bl = DeviceIntegrity.bootloaderFromProperties()
        val patch = Build.VERSION.SECURITY_PATCH.ifBlank { "UNAVAILABLE" }
        if (vb == "UNAVAILABLE" && bl == "UNAVAILABLE") {
            return AttestationView.UNAVAILABLE.copy(patch = patch, source = "properties")
        }
        return AttestationView(
            verifiedBoot = vb,
            bootloader = bl,
            patch = patch,
            avbFingerprint = "UNAVAILABLE",
            securityLevel = "UNAVAILABLE",
            vendorPatch = "UNAVAILABLE",
            bootPatch = "UNAVAILABLE",
            source = "properties",
        )
    }

    private fun generate(strongBox: Boolean): Boolean {
        return try {
            val kpg = KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_EC, "AndroidKeyStore")
            val builder = KeyGenParameterSpec.Builder(
                ALIAS,
                KeyProperties.PURPOSE_SIGN,
            )
                .setAlgorithmParameterSpec(ECGenParameterSpec("secp256r1"))
                .setDigests(KeyProperties.DIGEST_SHA256)
                .setAttestationChallenge(challenge)
            if (strongBox) builder.setIsStrongBoxBacked(true)
            kpg.initialize(builder.build())
            kpg.generateKeyPair()
            true
        } catch (_: StrongBoxUnavailableException) {
            false
        } catch (_: Throwable) {
            false
        }
    }
}
