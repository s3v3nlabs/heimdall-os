// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.coreui.attestation

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class AttestationParserTest {

    private fun fixture(
        locked: Boolean = true,
        state: Int = 1, // SelfSigned — expected on GrapheneOS
        patch: Int = 202611,
        bootPatch: Int = 20261105,
        key: ByteArray = ByteArray(32) { (it * 7 + 3).toByte() },
        hash: ByteArray = ByteArray(32) { (it * 3).toByte() },
        challenge: ByteArray = "heimdall-test".toByteArray(),
        attLevel: Int = 2,
    ): ByteArray {
        val rot = DerWriter.sequence(
            listOf(
                DerWriter.octetString(key),
                DerWriter.bool(locked),
                DerWriter.enumerated(state),
                DerWriter.octetString(hash),
            ),
        )
        val tee = DerWriter.sequence(
            listOf(
                DerWriter.explicit(704, rot),
                DerWriter.explicit(705, DerWriter.integer(140000)),
                DerWriter.explicit(706, DerWriter.integer(patch.toLong())),
                DerWriter.explicit(718, DerWriter.integer(patch.toLong())),
                DerWriter.explicit(719, DerWriter.integer(bootPatch.toLong())),
            ),
        )
        val software = DerWriter.sequence(emptyList())
        return DerWriter.sequence(
            listOf(
                DerWriter.integer(4),
                DerWriter.enumerated(attLevel),
                DerWriter.integer(41),
                DerWriter.enumerated(attLevel),
                DerWriter.octetString(challenge),
                DerWriter.octetString(ByteArray(0)),
                software,
                tee,
            ),
        )
    }

    @Test
    fun parsesSelfSignedLockedGrapheneStyleRecord() {
        val result = AttestationParser.parseKeyDescription(fixture())
        assertThat(result).isInstanceOf(AttestationParseResult.Ok::class.java)
        val rec = (result as AttestationParseResult.Ok).record
        assertThat(rec.attestationVersion).isEqualTo(4)
        assertThat(rec.attestationSecurityLevel).isEqualTo(SecurityLevel.STRONGBOX)
        assertThat(rec.rootOfTrust!!.deviceLocked).isTrue()
        assertThat(rec.rootOfTrust!!.verifiedBootState).isEqualTo(VerifiedBootState.SELF_SIGNED)
        assertThat(rec.osPatchLevel).isEqualTo(202611)
        assertThat(rec.bootPatchLevel).isEqualTo(20261105)
        assertThat(rec.verifiedBootLabel()).isEqualTo("SELF_SIGNED")
        assertThat(rec.bootloaderLabel()).isEqualTo("LOCKED")
        assertThat(rec.avbFingerprint()).hasLength(64)
        assertThat(String(rec.attestationChallenge)).isEqualTo("heimdall-test")
    }

    @Test
    fun parsesUnverifiedUnlocked() {
        val result = AttestationParser.parseKeyDescription(
            fixture(locked = false, state = 2, attLevel = 1),
        )
        val rec = (result as AttestationParseResult.Ok).record
        assertThat(rec.rootOfTrust!!.deviceLocked).isFalse()
        assertThat(rec.rootOfTrust!!.verifiedBootState).isEqualTo(VerifiedBootState.UNVERIFIED)
        assertThat(rec.bootloaderLabel()).isEqualTo("UNLOCKED")
        assertThat(rec.attestationSecurityLevel).isEqualTo(SecurityLevel.TRUSTED_ENVIRONMENT)
    }

    @Test
    fun unwrapsOctetStringWrapper() {
        val inner = fixture()
        val wrapped = DerWriter.octetString(inner)
        val result = AttestationParser.parseKeyDescription(wrapped)
        assertThat(result).isInstanceOf(AttestationParseResult.Ok::class.java)
    }

    @Test
    fun malformedReturnsErrorNotThrow() {
        val result = AttestationParser.parseKeyDescription(byteArrayOf(0x30, 0x03, 0x01, 0x01, 0x00))
        assertThat(result).isInstanceOf(AttestationParseResult.Error::class.java)
        assertThat((result as AttestationParseResult.Error).message).isNotEmpty()
    }

    @Test
    fun emptyIsError() {
        val result = AttestationParser.parseKeyDescription(ByteArray(0))
        assertThat(result).isInstanceOf(AttestationParseResult.Error::class.java)
    }

    @Test
    fun verifiedStateAndLabels() {
        val rec = (AttestationParser.parseKeyDescription(fixture(state = 0)) as AttestationParseResult.Ok).record
        assertThat(rec.verifiedBootLabel()).isEqualTo("VERIFIED")
        assertThat(rec.patchLabel()).isEqualTo("2026-11")
    }
}
