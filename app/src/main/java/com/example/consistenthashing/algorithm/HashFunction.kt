package com.example.consistenthashing.algorithm
import java.nio.charset.StandardCharsets

/**
 * Hàm băm FNV-1a 32-bit.
 * Chuyển chuỗi đầu vào thành giá trị hash không dấu
 * trong khoảng 0 đến 2^32 - 1.
 */
object HashFunction {
    private const val OFFSET_BASIS = 2166136261L
    private const val FNV_PRIME = 16777619L
    private const val UINT32_MASK = 0xFFFFFFFFL

    /**
     * Tính giá trị hash FNV-1a 32-bit của một chuỗi.
     */
    fun hash(input: String): Long {
        var hash = OFFSET_BASIS
        val bytes = input.toByteArray(StandardCharsets.UTF_8)
        for (byte in bytes) {
            // Chuyển byte có dấu thành giá trị từ 0 đến 255
            val unsignedByte = byte.toInt() and 0xFF
            // XOR với byte hiện tại
            hash = hash xor unsignedByte.toLong()
            // Nhân với FNV Prime và giữ lại 32 bit
            hash = (hash * FNV_PRIME) and UINT32_MASK
        }
        return hash
    }
    /**
     * Chuyển giá trị hash sang chuỗi Hexadecimal
     * để dễ quan sát và kiểm tra.
     */
    fun hashHex(input: String): String {
        return hash(input).toString(16)
            .uppercase()
            .padStart(8, '0')
    }

    /** Maps an unsigned 32-bit hash to the 0..99 display scale used by ring diagrams. */
    fun toRingPercent(hashValue: Long): Int {
        val unsignedHash = hashValue and UINT32_MASK
        return ((unsignedHash * 100L) / (1L shl 32)).toInt()
    }
}
