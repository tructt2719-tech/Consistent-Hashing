package com.example.consistenthashing.algorithm

import java.util.TreeMap

/**
 * Một vị trí trên Hash Ring.
 *
 * Một server vật lý có thể có nhiều Virtual Node.
 */
data class RingNode(
    val serverId: String,
    val serverName: String,
    val virtualNodeIndex: Int,
    val position: Long,
    val isVirtual: Boolean = false
) {
    val nodeName: String
        get() = if (isVirtual) "$serverId#${virtualNodeIndex + 1}" else serverId
}

/**
 * Kết quả tra cứu trên Hash Ring.
 */
data class ConsistentLookupResult(
    val key: HashKey,
    val hashValue: Long,
    val ringPosition: Long,
    val virtualNode: RingNode,
    val serverId: String,
    val serverName: String
)

/**
 * Kết quả phân phối của Consistent Hashing.
 */
data class ConsistentDistribution(
    val assignments: List<ConsistentLookupResult>,
    val serverKeyCounts: Map<String, Int>,
    val ringNodes: List<RingNode>
)

/**
 * Thuật toán Consistent Hashing.
 *
 * - Server và key sử dụng cùng một hàm băm.
 * - Server được đưa lên Hash Ring.
 * - Key được tìm server theo chiều kim đồng hồ.
 * - Hỗ trợ bật/tắt Virtual Nodes.
 */
class ConsistentHashing(
    initialServers: List<HashServer>,
    initialKeys: List<HashKey>,
    virtualNodesEnabled: Boolean = false,
    virtualNodesPerServer: Int = 1
) {

    private val servers = mutableListOf<HashServer>()
    private val keys = mutableListOf<HashKey>()

    /**
     * TreeMap tự động sắp xếp các vị trí trên Hash Ring tăng dần.
     *
     * Một vị trí có thể chứa nhiều RingNode nếu xảy ra hash collision.
     */
    private val hashRing =
        TreeMap<Long, MutableList<RingNode>>()

    var isVirtualNodesEnabled: Boolean =
        virtualNodesEnabled
        private set

    var virtualNodesPerServer: Int =
        virtualNodesPerServer
        private set

    var lastRehashing: RehashingStats? = null
        private set

    init {
        require(initialServers.isNotEmpty()) {
            "Hệ thống phải có ít nhất một server."
        }

        require(virtualNodesPerServer in 1..20) {
            "Số Virtual Nodes phải từ 1 đến 20."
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

        rebuildHashRing()
    }

    /**
     * Số vị trí của mỗi server trên Hash Ring.
     *
     * Khi tắt Virtual Nodes, mỗi server chỉ có một vị trí.
     */
    private fun getNodeCount(): Int {
        return if (isVirtualNodesEnabled) {
            virtualNodesPerServer
        } else {
            1
        }
    }

    /**
     * Tạo tên Virtual Node.
     */
    private fun createNodeName(
        serverId: String,
        index: Int
    ): String {
        return if (isVirtualNodesEnabled) "$serverId#${index + 1}" else serverId
    }

    /**
     * Đưa các server lên Hash Ring.
     */
    private fun rebuildHashRing() {

        hashRing.clear()

        val nodeCount = getNodeCount()

        servers.forEach { server ->

            repeat(nodeCount) { index ->

                val nodeName = createNodeName(
                    server.id,
                    index
                )

                val position =
                    HashFunction.hash(nodeName)

                val ringNode = RingNode(
                    serverId = server.id,
                    serverName = server.name,
                    virtualNodeIndex = index,
                    position = position,
                    isVirtual = isVirtualNodesEnabled
                )

                hashRing
                    .getOrPut(position) {
                        mutableListOf()
                    }
                    .add(ringNode)
            }
        }

        // Xử lý trường hợp nhiều node có cùng vị trí hash.
        hashRing.values.forEach { nodes ->
            nodes.sortWith(
                compareBy<RingNode> { it.serverId }
                    .thenBy { it.virtualNodeIndex }
            )
        }
    }

    /**
     * Tìm Virtual Node đầu tiên theo chiều kim đồng hồ.
     */
    private fun findClockwiseNode(
        keyHash: Long
    ): RingNode? {

        if (hashRing.isEmpty()) {
            return null
        }

        // Tìm vị trí đầu tiên có hash >= hash của key.
        val entry = hashRing.ceilingEntry(keyHash)

        // Nếu vượt quá cuối vòng, quay lại đầu vòng.
        val nodes = entry?.value
            ?: hashRing.firstEntry()?.value
            ?: return null

        return nodes.firstOrNull()
    }

    /**
     * Tra cứu server chịu trách nhiệm lưu key.
     */
    fun lookup(keyId: String): ConsistentLookupResult? {

        val key = keys.find {
            it.id == keyId
        } ?: return null

        return assign(key)
    }

    private fun assign(key: HashKey): ConsistentLookupResult? {
        val keyHash = HashFunction.hash(key.id)
        val targetNode = findClockwiseNode(keyHash) ?: return null
        return ConsistentLookupResult(
            key = key,
            hashValue = keyHash,
            ringPosition = keyHash,
            virtualNode = targetNode,
            serverId = targetNode.serverId,
            serverName = targetNode.serverName
        )
    }

    /**
     * Tính phân phối của toàn bộ key.
     */
    fun calculateDistribution(): ConsistentDistribution {

        val assignments = keys.mapNotNull(::assign)

        val counts = servers.associate { it.id to 0 }.toMutableMap()
        assignments.forEach { assignment ->
            counts[assignment.serverId] = (counts[assignment.serverId] ?: 0) + 1
        }

        return ConsistentDistribution(
            assignments = assignments,
            serverKeyCounts = counts,
            ringNodes = getRingNodes()
        )
    }

    /**
     * Lấy toàn bộ vị trí trên Hash Ring theo thứ tự tăng dần.
     */
    fun getRingNodes(): List<RingNode> {

        return hashRing.values
            .flatten()
            .sortedWith(
                compareBy<RingNode> { it.position }
                    .thenBy { it.serverId }
                    .thenBy { it.virtualNodeIndex }
            )
    }

    /**
     * Lấy danh sách server.
     */
    fun getServers(): List<HashServer> {
        return servers.toList()
    }

    /**
     * Lấy danh sách key.
     */
    fun getKeys(): List<HashKey> {
        return keys.toList()
    }

    /**
     * Thêm server và tính lại phân phối.
     */
    fun addServer(server: HashServer): Boolean {

        if (servers.any { it.id == server.id }) {
            return false
        }

        val previousMapping = getCurrentMapping()

        servers.add(server)

        rebuildHashRing()

        val currentMapping = getCurrentMapping()

        lastRehashing = calculateRehashing(
            previousMapping,
            currentMapping
        )

        return true
    }

    /**
     * Xóa server và các Virtual Nodes của server đó.
     */
    fun removeServer(serverId: String): Boolean {

        if (servers.size <= 1) {
            return false
        }

        val previousMapping = getCurrentMapping()

        val removed = servers.removeAll {
            it.id == serverId
        }

        if (!removed) {
            return false
        }

        rebuildHashRing()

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
     * Xóa key.
     */
    fun removeKey(keyId: String): Boolean {

        return keys.removeAll {
            it.id == keyId
        }
    }

    /**
     * Bật hoặc tắt Virtual Nodes.
     *
     * Khi thay đổi cấu hình, Hash Ring được xây dựng lại.
     */
    fun configureVirtualNodes(
        enabled: Boolean,
        nodesPerServer: Int = virtualNodesPerServer
    ): Boolean {

        if (nodesPerServer !in 1..20) {
            return false
        }

        val previousMapping = getCurrentMapping()

        isVirtualNodesEnabled = enabled
        virtualNodesPerServer = nodesPerServer

        rebuildHashRing()

        val currentMapping = getCurrentMapping()

        lastRehashing = calculateRehashing(
            previousMapping,
            currentMapping
        )

        return true
    }

    /**
     * Lấy ánh xạ key -> server hiện tại.
     */
    private fun getCurrentMapping(): Map<String, String> {

        return keys.associate { key ->

            val keyHash = HashFunction.hash(key.id)

            val node = findClockwiseNode(keyHash)

            key.id to (node?.serverId ?: "")
        }
    }

    /**
     * So sánh kết quả trước và sau thay đổi.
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
     * Lấy số key trên từng server.
     */
    fun getServerKeyCounts(): Map<String, Int> {
        return calculateDistribution().serverKeyCounts
    }

    /**
     * Thống kê hệ thống.
     */
    fun getTotalKeys(): Int {
        return keys.size
    }

    fun getTotalServers(): Int {
        return servers.size
    }

    fun getTotalRingPositions(): Int {
        return hashRing.values.sumOf { it.size }
    }
}
