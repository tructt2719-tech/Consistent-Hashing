package com.example.consistenthashing.algorithm

/**
 * Thông tin một máy chủ dùng trong thuật toán.
 */
data class HashServer(
    val id: String,
    val name: String
)

/**
 * Thông tin một key và giá trị dữ liệu tương ứng.
 */
data class HashKey(
    val id: String,
    val value: String
)
/**
 * Kết quả phân phối của một key.
 */
data class KeyAssignment(
    val key: HashKey,
    val hashValue: Long,
    val serverIndex: Int,
    val serverCount: Int,
    val serverId: String,
    val serverName: String
)

/**
 * Kết quả thống kê sau khi thay đổi số lượng server.
 */
data class RehashingStats(
    val totalKeys: Int,
    val movedKeys: Int,
    val unchangedKeys: Int,
    val movedPercentage: Double,
    val previousMapping: Map<String, String>,
    val currentMapping: Map<String, String>
)

/**
 * Kết quả phân phối toàn bộ key.
 */
data class TraditionalDistribution(
    val assignments: List<KeyAssignment>,
    val serverKeyCounts: Map<String, Int>
)
/**
 * Thuật toán Traditional Hashing.
 *
 * Công thức:
 * serverIndex = hash(key) % N
 */
class TraditionalHashing(
    initialServers: List<HashServer>,
    initialKeys: List<HashKey>
) {
    private val servers = mutableListOf<HashServer>()
    private val keys = mutableListOf<HashKey>()
    var lastRehashing: RehashingStats? = null
        private set
    init {
        require(initialServers.isNotEmpty()) {
            "Hệ thống phải có ít nhất một server."
        }
        require(initialServers.map { it.id }.distinct().size ==
                initialServers.size) {
            "Server ID không được trùng nhau."
        }
        require(initialKeys.map { it.id }.distinct().size ==
                initialKeys.size) {
            "Key ID không được trùng nhau."
        }
        servers.addAll(initialServers)
        keys.addAll(initialKeys)
    }
    /**
     * Tính chỉ số server dựa trên hash của key.
     */
    private fun getServerIndex(key: HashKey): Int {
        val hashValue = HashFunction.hash(key.id)
        return (hashValue % servers.size).toInt()
    }

    /**
     * Tìm server chịu trách nhiệm lưu trữ key.
     */
    fun lookup(keyId: String): KeyAssignment? {
        val key = keys.find { it.id == keyId } ?: return null
        return assign(key)
    }

    private fun assign(key: HashKey): KeyAssignment {
        val hashValue = HashFunction.hash(key.id)
        val serverIndex = (hashValue % servers.size).toInt()
        val server = servers[serverIndex]
        return KeyAssignment(
            key = key,
            hashValue = hashValue,
            serverIndex = serverIndex,
            serverCount = servers.size,
            serverId = server.id,
            serverName = server.name
        )
    }
    /**
     * Tính lại toàn bộ phân phối key.
     */
    fun calculateDistribution(): TraditionalDistribution {
        val assignments = keys.map(::assign)
        val counts = servers.associate { it.id to 0 }.toMutableMap()
        assignments.forEach { assignment ->
            counts[assignment.serverId] = (counts[assignment.serverId] ?: 0) + 1
        }
        return TraditionalDistribution(
            assignments = assignments,
            serverKeyCounts = counts
        )
    }
    /**
     * Lấy danh sách server hiện tại.
     */
    fun getServers(): List<HashServer> {
        return servers.toList()
    }
    /**
     * Lấy danh sách key hiện tại.
     */
    fun getKeys(): List<HashKey> {
        return keys.toList()
    }
    /**
     * Thêm server mới.
     */
    fun addServer(server: HashServer): Boolean {
        if (servers.any { it.id == server.id }) {
            return false
        }
        val previousMapping = getCurrentMapping()
        servers.add(server)
        val currentMapping = getCurrentMapping()
        lastRehashing = calculateRehashing(
            previousMapping,
            currentMapping
        )
        return true
    }
    /**
     * Xóa server theo ID.
     */
    fun removeServer(serverId: String): Boolean {
        if (servers.size <= 1) {
            return false
        }
        val serverIndex = servers.indexOfFirst {
            it.id == serverId
        }
        if (serverIndex == -1) {
            return false
        }
        val previousMapping = getCurrentMapping()
        servers.removeAt(serverIndex)
        val currentMapping = getCurrentMapping()
        lastRehashing = calculateRehashing(
            previousMapping,
            currentMapping
        )

        return true
    }
    /**
     * Thêm key mới.
     */
    fun addKey(key: HashKey): Boolean {
        if (keys.any { it.id == key.id }) {
            return false
        }
        keys.add(key)
        return true
    }

    fun replaceKeys(newKeys: List<HashKey>): Boolean {
        if (newKeys.map { it.id }.distinct().size != newKeys.size) return false
        keys.clear()
        keys.addAll(newKeys)
        return true
    }
    /**
     * Xóa key theo ID.
     */
    fun removeKey(keyId: String): Boolean {
        return keys.removeAll {
            it.id == keyId
        }
    }
    /**
     * Lấy ánh xạ key -> server hiện tại.
     */
    private fun getCurrentMapping(): Map<String, String> {
        return keys.associate { key ->
            val serverIndex = getServerIndex(key)
            key.id to servers[serverIndex].id
        }
    }
    /**
     * So sánh phân phối trước và sau khi thay đổi server.
     */
    private fun calculateRehashing(
        previousMapping: Map<String, String>,
        currentMapping: Map<String, String>
    ): RehashingStats {
        val commonKeys = previousMapping.keys
            .intersect(currentMapping.keys)
        val movedKeys = commonKeys.count { keyId ->
            previousMapping[keyId] != currentMapping[keyId]
        }
        val unchangedKeys = commonKeys.size - movedKeys
        val percentage = if (commonKeys.isEmpty()) {
            0.0
        } else {
            movedKeys * 100.0 / commonKeys.size
        }
        return RehashingStats(
            totalKeys = commonKeys.size,
            movedKeys = movedKeys,
            unchangedKeys = unchangedKeys,
            movedPercentage = percentage,
            previousMapping = previousMapping,
            currentMapping = currentMapping
        )
    }
    /**
     * Lấy số key đang được lưu trên từng server.
     */
    fun getServerKeyCounts(): Map<String, Int> {
        return calculateDistribution().serverKeyCounts
    }
    /**
     * Lấy thông tin thống kê phân phối.
     */
    fun getTotalKeys(): Int {
        return keys.size
    }
    fun getTotalServers(): Int {
        return servers.size
    }
}
