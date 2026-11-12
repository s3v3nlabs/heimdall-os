// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.coreui.attestation

import llc.singularitydefense.heimdall.coreui.formatPatchLevel
import llc.singularitydefense.heimdall.coreui.hexFingerprint
import java.security.cert.X509Certificate

const val KEY_DESCRIPTION_OID = "1.3.6.1.4.1.11129.2.1.17"

enum class SecurityLevel(val code: Int) {
    SOFTWARE(0),
    TRUSTED_ENVIRONMENT(1),
    STRONGBOX(2),
    UNKNOWN(-1);
    companion object {
        fun from(code: Int) = entries.firstOrNull { it.code == code } ?: UNKNOWN
    }
}

enum class VerifiedBootState(val code: Int) {
    VERIFIED(0),
    SELF_SIGNED(1),
    UNVERIFIED(2),
    FAILED(3),
    UNKNOWN(-1);
    companion object {
        fun from(code: Int) = entries.firstOrNull { it.code == code } ?: UNKNOWN
    }
}

data class RootOfTrust(
    val verifiedBootKey: ByteArray,
    val deviceLocked: Boolean,
    val verifiedBootState: VerifiedBootState,
    val verifiedBootHash: ByteArray = ByteArray(0),
) {
    fun keyFingerprint(): String = hexFingerprint(verifiedBootKey)
}

data class AuthorizationList(
    val rootOfTrust: RootOfTrust? = null,
    val osVersion: Int? = null,
    val osPatchLevel: Int? = null,
    val vendorPatchLevel: Int? = null,
    val bootPatchLevel: Int? = null,
    val origin: Int? = null,
)

data class AttestationRecord(
    val attestationVersion: Int,
    val attestationSecurityLevel: SecurityLevel,
    val keymasterVersion: Int,
    val keymasterSecurityLevel: SecurityLevel,
    val attestationChallenge: ByteArray,
    val uniqueId: ByteArray,
    val softwareEnforced: AuthorizationList,
    val hardwareEnforced: AuthorizationList,
) {
    val rootOfTrust: RootOfTrust?
        get() = hardwareEnforced.rootOfTrust ?: softwareEnforced.rootOfTrust
    val osPatchLevel: Int?
        get() = hardwareEnforced.osPatchLevel ?: softwareEnforced.osPatchLevel
    val vendorPatchLevel: Int?
        get() = hardwareEnforced.vendorPatchLevel ?: softwareEnforced.vendorPatchLevel
    val bootPatchLevel: Int?
        get() = hardwareEnforced.bootPatchLevel ?: softwareEnforced.bootPatchLevel
    val osVersion: Int?
        get() = hardwareEnforced.osVersion ?: softwareEnforced.osVersion

    fun verifiedBootLabel(): String = rootOfTrust?.verifiedBootState?.name ?: "UNAVAILABLE"
    fun bootloaderLabel(): String = when (rootOfTrust?.deviceLocked) {
        true -> "LOCKED"
        false -> "UNLOCKED"
        null -> "UNAVAILABLE"
    }
    fun patchLabel(): String = osPatchLevel?.let { formatPatchLevel(it) } ?: "UNAVAILABLE"
    fun avbFingerprint(): String = rootOfTrust?.keyFingerprint()?.ifBlank { "UNAVAILABLE" } ?: "UNAVAILABLE"
}

sealed class AttestationParseResult {
    data class Ok(val record: AttestationRecord) : AttestationParseResult()
    data class Error(val message: String, val cause: Throwable? = null) : AttestationParseResult()
}

object AttestationParser {
    fun parseKeyDescription(der: ByteArray): AttestationParseResult {
        return try {
            val top = DerInput(der).readValue()
            val seq = if (top.isOctetString) DerInput(top.content).readValue() else top
            if (!seq.isSequence) throw DerException("KeyDescription is not a SEQUENCE")
            val ch = seq.children()
            if (ch.size < 8) throw DerException("KeyDescription has ${ch.size} fields, expected 8")
            val record = AttestationRecord(
                attestationVersion = ch[0].asInt(),
                attestationSecurityLevel = SecurityLevel.from(ch[1].asInt()),
                keymasterVersion = ch[2].asInt(),
                keymasterSecurityLevel = SecurityLevel.from(ch[3].asInt()),
                attestationChallenge = if (ch[4].isOctetString) ch[4].content else ByteArray(0),
                uniqueId = if (ch[5].isOctetString) ch[5].content else ByteArray(0),
                softwareEnforced = parseAuthList(ch[6]),
                hardwareEnforced = parseAuthList(ch[7]),
            )
            AttestationParseResult.Ok(record)
        } catch (t: Throwable) {
            AttestationParseResult.Error(t.message ?: t.javaClass.simpleName, t)
        }
    }

    fun parseCertificate(cert: X509Certificate): AttestationParseResult {
        val ext = cert.getExtensionValue(KEY_DESCRIPTION_OID)
            ?: return AttestationParseResult.Error("no attestation extension")
        return parseKeyDescription(ext)
    }

    fun parseChain(certs: List<X509Certificate>): AttestationParseResult {
        if (certs.isEmpty()) return AttestationParseResult.Error("empty chain")
        return parseCertificate(certs.first())
    }

    private fun parseAuthList(value: DerValue): AuthorizationList {
        val kids = if (value.isSequence) value.children() else emptyList()
        var rot: RootOfTrust? = null
        var osVersion: Int? = null
        var osPatch: Int? = null
        var vendor: Int? = null
        var boot: Int? = null
        var origin: Int? = null
        for (c in kids) {
            if (!c.isContext) continue
            val inner = try { c.unwrapExplicit() } catch (_: Throwable) { continue }
            when (c.tag.tag) {
                704 -> rot = parseRoT(inner)
                705 -> osVersion = inner.asInt()
                706 -> osPatch = inner.asInt()
                702 -> origin = inner.asInt()
                718 -> vendor = inner.asInt()
                719 -> boot = inner.asInt()
            }
        }
        return AuthorizationList(rot, osVersion, osPatch, vendor, boot, origin)
    }

    private fun parseRoT(seq: DerValue): RootOfTrust {
        val body = if (seq.isSequence) seq.children() else emptyList()
        if (body.size < 3) throw DerException("RootOfTrust too short")
        val key = if (body[0].isOctetString) body[0].content else ByteArray(0)
        val locked = body[1].asBoolean()
        val state = VerifiedBootState.from(body[2].asInt())
        val hash = if (body.size > 3 && body[3].isOctetString) body[3].content else ByteArray(0)
        return RootOfTrust(key, locked, state, hash)
    }
}
