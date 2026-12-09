package com.careful.hyperfvm.compose.data.configPackage

import java.util.Base64

/**
 * 游戏配置包 `config.data` 的解密。
 *
 * 移植自客户端反编译结果（`CZipFile` → `b_164`）：整包按 8 字节分块，每块做
 * 8 轮与 XXTEA 同构但轮数不同的变换（标准算法是 6 轮），块与块之间再按自定
 * 规则串成 CBC：
 *
 * - 第 0 块直接解密，首字节的低 3 位是填充长度 `pad`，紧随其后的 `pad` 字节也是填充；
 *   `pad` 最大 7，此时首块整块都是填充、没有数据字节，明文从第 1 块开始——这是
 *   合法形态（2026-12-09 服务端首次下发 `pad = 7` 的包，客户端可正常读取）；
 * - 第 i 块：`P[i] = D(C[i] xor P[i-1]) xor C[i-1]`；
 * - 末块只有第 1 个字节是数据，后 7 字节必须是 0，相当于结束标记。
 *
 * 明文不带头部长度的字段，长度只能反推：`(块数 - 1) * 8 - pad`。
 * 任何一步对不上都返回 null——加密方式变了就整体失效，而不是吐出半份坏数据。
 */
internal object ConfigPackageCipher {

    /** 客户端里硬编码的 32 字节密钥（Base64），只取前 16 字节当 4 个 little-endian uint32。 */
    private const val EncodedKey =
        "usWwkmoL5fNyJEnqmEk5YJZxcqLyblyxUu4Mt2Ez3aGky5kAipMALkSHcbycaUOK6j73HnvspqHtDrAs5oQwqw=="

    /** 标准 XXTEA 的 delta（0x9E3779B9），写成 Int 是为了让加减法自然回绕。 */
    private const val Delta = -0x61c88647

    private const val Rounds = 8

    private const val BlockSize = 8

    private val key: IntArray by lazy {
        val bytes = Base64.getDecoder().decode(EncodedKey)
        IntArray(4) { index -> readIntLe(bytes, index * 4) }
    }

    /**
     * 解密整个配置包；块数不足、填充非法或末块校验失败都返回 null。
     *
     * 1.6 MB 的包约 20 万个分块，全部就地处理，只额外分配三块 8 字节的缓冲。
     */
    fun decrypt(cipher: ByteArray): ByteArray? {
        if (cipher.size % BlockSize != 0) return null
        val blockCount = cipher.size / BlockSize
        // 首块负责携带填充长度，末块是结束标记，少于两块就不成立。
        if (blockCount < 2) return null

        val prev = ByteArray(BlockSize)
        val plain = ByteArray(BlockSize)
        val scratch = ByteArray(BlockSize)

        decryptBlock(cipher, 0, plain)
        val pad = plain[0].toInt() and 7
        val skip = 1 + pad
        // pad 只有 3 位、最大 7，skip 最大 8（首块整块填充）也是合法形态，无需拦截。
        val output = ByteArray((blockCount - 1) * BlockSize - pad)
        var written = 0
        plain.copyInto(output, written, skip, BlockSize)
        written += BlockSize - skip
        plain.copyInto(prev)

        for (index in 1 until blockCount - 1) {
            xorInto(scratch, cipher, index * BlockSize, prev)
            decryptBlock(scratch, 0, plain)
            xorInto(plain, cipher, (index - 1) * BlockSize, plain)
            plain.copyInto(output, written)
            written += BlockSize
            plain.copyInto(prev)
        }

        val lastIndex = blockCount - 1
        xorInto(scratch, cipher, lastIndex * BlockSize, prev)
        decryptBlock(scratch, 0, plain)
        xorInto(plain, cipher, (lastIndex - 1) * BlockSize, plain)
        if ((1 until BlockSize).any { plain[it] != 0.toByte() }) return null
        plain.copyInto(output, written, 0, 1)
        return output
    }

    /**
     * 解一块：[source] 的 [offset] 起 8 字节，结果写进 [output] 的开头。
     *
     * 源与目标允许是同一个数组：先读出 y/z，最后才写回，与 C 里原地处理等价。
     */
    private fun decryptBlock(source: ByteArray, offset: Int, output: ByteArray) {
        var y = readIntLe(source, offset)
        var z = readIntLe(source, offset + 4)
        var sum = Delta * Rounds
        repeat(Rounds) {
            z -= mix(y, sum, key[(sum ushr 11) and 3])
            sum -= Delta
            y -= mix(z, sum, key[sum and 3])
        }
        writeIntLe(output, 0, y)
        writeIntLe(output, 4, z)
    }

    /** `((y << 4) xor (y >>> 5)) + y` 再与 `sum + k` 异或；Int 溢出即回绕。 */
    private fun mix(y: Int, sum: Int, k: Int): Int =
        (((y shl 4) xor (y ushr 5)) + y) xor (sum + k)

    /**
     * `target[i] = source[offset + i] xor mask[i]`。
     *
     * [target] 与 [source] 可以是同一个数组（逐字节读写，不会互相覆盖）。
     */
    private fun xorInto(target: ByteArray, source: ByteArray, offset: Int, mask: ByteArray) {
        for (i in 0 until BlockSize) {
            target[i] = (source[offset + i].toInt() xor mask[i].toInt()).toByte()
        }
    }

    private fun readIntLe(source: ByteArray, offset: Int): Int =
        (source[offset].toInt() and 0xFF) or
            ((source[offset + 1].toInt() and 0xFF) shl 8) or
            ((source[offset + 2].toInt() and 0xFF) shl 16) or
            ((source[offset + 3].toInt() and 0xFF) shl 24)

    private fun writeIntLe(target: ByteArray, offset: Int, value: Int) {
        target[offset] = value.toByte()
        target[offset + 1] = (value ushr 8).toByte()
        target[offset + 2] = (value ushr 16).toByte()
        target[offset + 3] = (value ushr 24).toByte()
    }
}
