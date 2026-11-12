// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.coreui.attestation

internal class DerException(message: String) : Exception(message)

internal data class DerTag(val tagClass: Int, val constructed: Boolean, val tag: Int)

internal data class DerValue(
    val tag: DerTag,
    val content: ByteArray,
) {
    val isSequence get() = tag.tagClass == 0 && tag.tag == 0x10 && tag.constructed
    val isInteger get() = tag.tagClass == 0 && tag.tag == 0x02
    val isOctetString get() = tag.tagClass == 0 && tag.tag == 0x04
    val isBoolean get() = tag.tagClass == 0 && tag.tag == 0x01
    val isEnumerated get() = tag.tagClass == 0 && tag.tag == 0x0A
    val isContext get() = tag.tagClass == 2

    fun children(): List<DerValue> = DerInput(content).readAll()

    fun asLong(): Long {
        if (content.isEmpty()) throw DerException("empty integer")
        var v = content[0].toLong() // sign-extend first byte
        for (i in 1 until content.size) {
            v = (v shl 8) or (content[i].toLong() and 0xFF)
        }
        return v
    }

    fun asInt(): Int = asLong().toInt()

    fun asBoolean(): Boolean {
        if (content.isEmpty()) throw DerException("empty boolean")
        return content[0] != 0.toByte()
    }

    fun unwrapExplicit(): DerValue {
        if (content.isEmpty()) throw DerException("empty explicit")
        return DerInput(content).readValue()
    }
}

internal class DerInput(
    private val data: ByteArray,
    private var pos: Int = 0,
    private val end: Int = data.size,
) {
    fun eof(): Boolean = pos >= end

    private fun readByte(): Int {
        if (pos >= end) throw DerException("truncated DER")
        return data[pos++].toInt() and 0xFF
    }

    private fun readExact(n: Int): ByteArray {
        if (n < 0 || pos + n > end) throw DerException("truncated DER")
        val out = data.copyOfRange(pos, pos + n)
        pos += n
        return out
    }

    fun readTag(): DerTag {
        val b = readByte()
        val tagClass = b shr 6
        val constructed = (b and 0x20) != 0
        var tag = b and 0x1F
        if (tag == 0x1F) {
            tag = 0
            var count = 0
            do {
                val more = readByte()
                tag = (tag shl 7) or (more and 0x7F)
                count++
                if (count > 5) throw DerException("tag too long")
                if (more and 0x80 == 0) break
            } while (true)
        }
        return DerTag(tagClass, constructed, tag)
    }

    fun readLength(): Int {
        val b = readByte()
        if (b and 0x80 == 0) return b
        val n = b and 0x7F
        if (n == 0) throw DerException("indefinite length not supported")
        if (n > 4) throw DerException("length too large")
        var len = 0
        repeat(n) { len = (len shl 8) or readByte() }
        if (len < 0) throw DerException("negative length")
        return len
    }

    fun readValue(): DerValue {
        val tag = readTag()
        val len = readLength()
        return DerValue(tag, readExact(len))
    }

    fun readAll(): List<DerValue> {
        val out = mutableListOf<DerValue>()
        while (!eof()) out += readValue()
        return out
    }
}

internal object DerWriter {
    fun lengthBytes(n: Int): ByteArray {
        require(n >= 0)
        return if (n < 128) byteArrayOf(n.toByte())
        else {
            val body = when {
                n < 0x100 -> byteArrayOf(n.toByte())
                n < 0x10000 -> byteArrayOf((n shr 8).toByte(), n.toByte())
                n < 0x1000000 -> byteArrayOf((n shr 16).toByte(), (n shr 8).toByte(), n.toByte())
                else -> byteArrayOf((n shr 24).toByte(), (n shr 16).toByte(), (n shr 8).toByte(), n.toByte())
            }
            byteArrayOf((0x80 or body.size).toByte()) + body
        }
    }

    fun tagBytes(tagClass: Int, constructed: Boolean, tag: Int): ByteArray {
        val cbit = if (constructed) 0x20 else 0
        if (tag < 31) return byteArrayOf(((tagClass shl 6) or cbit or tag).toByte())
        val parts = mutableListOf<Int>()
        var t = tag
        parts += t and 0x7F
        t = t shr 7
        while (t > 0) {
            parts += (t and 0x7F) or 0x80
            t = t shr 7
        }
        parts.reverse()
        return byteArrayOf(((tagClass shl 6) or cbit or 0x1F).toByte()) +
            parts.map { it.toByte() }.toByteArray()
    }

    fun tlv(tagClass: Int, constructed: Boolean, tag: Int, content: ByteArray): ByteArray =
        tagBytes(tagClass, constructed, tag) + lengthBytes(content.size) + content

    fun integer(n: Long): ByteArray {
        val raw = java.math.BigInteger.valueOf(n).toByteArray()
        return tlv(0, false, 0x02, raw)
    }

    fun enumerated(n: Int): ByteArray {
        val raw = java.math.BigInteger.valueOf(n.toLong()).toByteArray()
        return tlv(0, false, 0x0A, raw)
    }

    fun octetString(d: ByteArray): ByteArray = tlv(0, false, 0x04, d)

    fun bool(v: Boolean): ByteArray =
        tlv(0, false, 0x01, byteArrayOf(if (v) 0xFF.toByte() else 0x00))

    fun sequence(parts: List<ByteArray>): ByteArray {
        val content = parts.fold(ByteArray(0)) { a, b -> a + b }
        return tlv(0, true, 0x10, content)
    }

    fun explicit(tag: Int, inner: ByteArray): ByteArray = tlv(2, true, tag, inner)
}
