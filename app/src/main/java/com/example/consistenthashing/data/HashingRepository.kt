package com.example.consistenthashing.data

import androidx.compose.ui.graphics.Color
import com.example.consistenthashing.algorithm.ConsistentHashing
import com.example.consistenthashing.algorithm.HashFunction
import com.example.consistenthashing.algorithm.HashKey
import com.example.consistenthashing.algorithm.HashServer
import com.example.consistenthashing.algorithm.TraditionalHashing
import com.example.consistenthashing.algorithm.HashFunction.toRingPercent
import com.example.consistenthashing.ui.model.KeyInfo
import com.example.consistenthashing.ui.model.MockData
import com.example.consistenthashing.ui.model.ServerInfo
import com.example.consistenthashing.ui.theme.ServerAColor
import com.example.consistenthashing.ui.theme.ServerBColor
import com.example.consistenthashing.ui.theme.ServerCColor
import com.example.consistenthashing.ui.theme.ServerDColor

/**
 * Kết quả phân phối của cả hai thuật toán.
 */
data class HashingSnapshot(
    val servers: List<ServerInfo>,
    val keys: List<KeyInfo>,
    val traditionalDistribution: Map<String, Int>,
    val consistentDistribution: Map<String, Int>,
    val consistentRingNodes: List<com.example.consistenthashing.algorithm.RingNode>,
    val virtualNodesEnabled: Boolean,
    val virtualNodesPerServer: Int,
    val traditionalMovedKeys: Int,
    val consistentMovedKeys: Int,
    val totalKeys: Int,
    val nextServerId: String = "S001",
    val nextKeyId: String = "K001",
    val traditionalRehashing: RehashingSnapshot = RehashingSnapshot(),
    val consistentRehashing: RehashingSnapshot = RehashingSnapshot()
)

data class RehashingSnapshot(
    val hasChanges: Boolean = false,
    val previousServerNames: Map<String, String> = emptyMap(),
    val currentServerNames: Map<String, String> = emptyMap(),
    val previousKeyNames: Map<String, String> = emptyMap(),
    val currentKeyNames: Map<String, String> = emptyMap(),
    val previousMapping: Map<String, String> = emptyMap(),
    val currentMapping: Map<String, String> = emptyMap(),
    val previousServerCounts: Map<String, Int> = emptyMap(),
    val currentServerCounts: Map<String, Int> = emptyMap(),
    val previousServerCount: Int = 0,
    val currentServerCount: Int = 0,
    val previousKeyCount: Int = 0,
    val currentKeyCount: Int = 0,
    val comparedKeyCount: Int = 0,
    val movedKeys: Int = 0,
    val unchangedKeys: Int = 0,
    val movedPercentage: Double = 0.0
)

/**
 * Repository quản lý dữ liệu đầu vào dùng chung
 * và kết quả của hai thuật toán Hashing.
 */
class HashingRepository(
    initialServers: List<HashServer> = MockData.servers.map {
        HashServer(
            id = it.id,
            name = it.name
        )
    },
    initialKeys: List<HashKey> = MockData.keys.map {
        HashKey(
            id = it.id,
            value = it.value
        )
    }
) {

    // Dữ liệu đầu vào dùng chung.
    private val servers = mutableListOf<HashServer>()
    private val keys = mutableListOf<HashKey>()

    private var serverCounter = initialServers.mapNotNull { it.id.removePrefix("S").toIntOrNull() }.maxOrNull() ?: 0
    private var keyCounter = initialKeys.mapNotNull { it.id.removePrefix("K").toIntOrNull() }.maxOrNull() ?: 0

    // Cấu hình Virtual Nodes.
    private var virtualNodesEnabled = false
    private var virtualNodesPerServer = 1

    // Hai thuật toán hoạt động độc lập.
    private lateinit var traditionalHashing: TraditionalHashing
    private lateinit var consistentHashing: ConsistentHashing

    // Lưu kết quả trước đó để so sánh Rehashing.
    private var previousTraditionalMapping =
        emptyMap<String, String>()

    private var previousConsistentMapping =
        emptyMap<String, String>()

    private var previousServerNames = emptyMap<String, String>()
    private var previousKeyNames = emptyMap<String, String>()
    private var traditionalRehashing = RehashingSnapshot()
    private var consistentRehashing = RehashingSnapshot()

    private var traditionalMovedKeys = 0
    private var consistentMovedKeys = 0

    init {
        require(initialServers.isNotEmpty()) {
            "Phải có ít nhất một server."
        }

        require(initialServers.map { it.id }.distinct().size ==
                initialServers.size) {
            "Server ID không được trùng nhau."
        }

        require(initialKeys.map { it.id }.distinct().size ==
                initialKeys.size) {
            "Key ID không được trùng nhau."
        }

        require(initialServers.size <= 500 && initialKeys.size <= 10000) { "Initial data exceeds the configured limits." }
        require(initialServers.all { it.name.isNotBlank() } && initialServers.map { it.name.trim().lowercase() }.distinct().size == initialServers.size) { "Server names must be non-blank and unique." }
        require(initialKeys.all { it.value.isNotBlank() } && initialKeys.map { it.value.trim().lowercase() }.distinct().size == initialKeys.size) { "Key names must be non-blank and unique." }

        servers.addAll(initialServers.map { it.copy(name = it.name.trim()) })
        keys.addAll(initialKeys.map { it.copy(value = it.value.trim()) })

        rebuildAlgorithms()
        saveCurrentMappings()
    }

    fun generateServerId(): String {
        serverCounter++
        return String.format(java.util.Locale.US, "S%03d", serverCounter)
    }

    fun generateKeyId(): String {
        keyCounter++
        return String.format(java.util.Locale.US, "K%03d", keyCounter)
    }

    fun previewServerId(offset: Int = 1): String = String.format(java.util.Locale.US, "S%03d", serverCounter + offset)
    fun previewKeyId(offset: Int = 1): String = String.format(java.util.Locale.US, "K%03d", keyCounter + offset)

    private fun uniqueDisplayName(base: String, existing: Collection<String>): String {
        val used = existing.map { it.trim().lowercase() }.toSet()
        if (base.trim().lowercase() !in used) return base
        var suffix = 2
        while ("$base ($suffix)".trim().lowercase() in used) suffix++
        return "$base ($suffix)"
    }

    /**
     * Khởi tạo lại hai thuật toán từ cùng dữ liệu đầu vào.
     */
    private fun rebuildAlgorithms() {

        traditionalHashing = TraditionalHashing(
            initialServers = servers.toList(),
            initialKeys = keys.toList()
        )

        consistentHashing = ConsistentHashing(
            initialServers = servers.toList(),
            initialKeys = keys.toList(),
            virtualNodesEnabled = virtualNodesEnabled,
            virtualNodesPerServer = virtualNodesPerServer
        )
    }

    /**
     * Lấy ánh xạ key -> server của Traditional Hashing.
     */
    private fun getTraditionalMapping(): Map<String, String> {

        return traditionalHashing
            .calculateDistribution()
            .assignments
            .associate {
                it.key.id to it.serverId
            }
    }

    /**
     * Lấy ánh xạ key -> server của Consistent Hashing.
     */
    private fun getConsistentMapping(): Map<String, String> {

        return consistentHashing
            .calculateDistribution()
            .assignments
            .associate {
                it.key.id to it.serverId
            }
    }

    /**
     * Lưu kết quả phân phối hiện tại.
     */
    private fun saveCurrentMappings() {

        previousTraditionalMapping = getTraditionalMapping()
        previousConsistentMapping = getConsistentMapping()
        previousServerNames = servers.associate { it.id to it.name }
        previousKeyNames = keys.associate { it.id to it.value }
        traditionalRehashing = createRehashingSnapshot(previousTraditionalMapping, previousTraditionalMapping, previousServerNames, previousKeyNames)
        consistentRehashing = createRehashingSnapshot(previousConsistentMapping, previousConsistentMapping, previousServerNames, previousKeyNames)
    }

    /**
     * Đếm số key thay đổi server sau khi cập nhật.
     */
    private fun countMovedKeys(
        previous: Map<String, String>,
        current: Map<String, String>
    ): Int {

        return previous.keys
            .intersect(current.keys)
            .count { keyId ->
                previous[keyId] != current[keyId]
            }
    }

    /**
     * Cập nhật lại hai thuật toán sau khi dữ liệu thay đổi.
     */
    private fun refreshAlgorithms() {

        val oldTraditional = previousTraditionalMapping
        val oldConsistent = previousConsistentMapping
        val oldServerNames = previousServerNames
        val oldKeyNames = previousKeyNames

        rebuildAlgorithms()

        val newTraditional = getTraditionalMapping()
        val newConsistent = getConsistentMapping()

        traditionalRehashing = createRehashingSnapshot(oldTraditional, newTraditional, oldServerNames, oldKeyNames)
        consistentRehashing = createRehashingSnapshot(oldConsistent, newConsistent, oldServerNames, oldKeyNames)

        traditionalMovedKeys = countMovedKeys(
            oldTraditional,
            newTraditional
        )

        consistentMovedKeys = countMovedKeys(
            oldConsistent,
            newConsistent
        )

        previousTraditionalMapping = newTraditional
        previousConsistentMapping = newConsistent
        previousServerNames = servers.associate { it.id to it.name }
        previousKeyNames = keys.associate { it.id to it.value }
    }


    private fun refreshKeyAssignments() {
        val oldTraditional = previousTraditionalMapping
        val oldConsistent = previousConsistentMapping
        val oldServerNames = previousServerNames
        val oldKeyNames = previousKeyNames
        traditionalHashing.replaceKeys(keys.toList())
        consistentHashing.replaceKeys(keys.toList())
        val newTraditional = getTraditionalMapping()
        val newConsistent = getConsistentMapping()
        traditionalRehashing = createRehashingSnapshot(oldTraditional, newTraditional, oldServerNames, oldKeyNames)
        consistentRehashing = createRehashingSnapshot(oldConsistent, newConsistent, oldServerNames, oldKeyNames)
        traditionalMovedKeys = countMovedKeys(oldTraditional, newTraditional)
        consistentMovedKeys = countMovedKeys(oldConsistent, newConsistent)
        previousTraditionalMapping = newTraditional
        previousConsistentMapping = newConsistent
        previousKeyNames = keys.associate { it.id to it.value }
    }

    private fun createRehashingSnapshot(
        before: Map<String, String>,
        after: Map<String, String>,
        oldServers: Map<String, String>,
        oldKeys: Map<String, String>,
        forceChanged: Boolean = false
    ): RehashingSnapshot {
        val common = before.keys.intersect(after.keys)
        val moved = common.count { before[it] != after[it] }
        val unchanged = common.size - moved
        val currentServers = servers.associate { it.id to it.name }
        val currentKeys = keys.associate { it.id to it.value }
        val previousCounts = oldServers.keys.associateWith { id -> before.values.count { it == id } }
        val currentCounts = currentServers.keys.associateWith { id -> after.values.count { it == id } }
        val changed = forceChanged || before != after || oldServers != currentServers || oldKeys != currentKeys
        return RehashingSnapshot(
            hasChanges = changed,
            previousServerNames = oldServers,
            currentServerNames = currentServers,
            previousKeyNames = oldKeys,
            currentKeyNames = currentKeys,
            previousMapping = before,
            currentMapping = after,
            previousServerCounts = previousCounts,
            currentServerCounts = currentCounts,
            previousServerCount = oldServers.size,
            currentServerCount = currentServers.size,
            previousKeyCount = oldKeys.size,
            currentKeyCount = currentKeys.size,
            comparedKeyCount = common.size,
            movedKeys = moved,
            unchangedKeys = unchanged,
            movedPercentage = if (common.isEmpty()) 0.0 else moved * 100.0 / common.size
        )
    }

    /**
     * Thêm server dùng chung cho hai thuật toán.
     */
    fun addServer(server: HashServer): Boolean {

        if (servers.size >= 500 || server.name.isBlank() || servers.any { it.id == server.id || it.name.trim().equals(server.name.trim(), ignoreCase = true) }) {
            return false
        }

        servers.add(server.copy(name = server.name.trim()))
        refreshAlgorithms()

        return true
    }

    /**
     * Xóa server khỏi dữ liệu chung.
     */
    fun removeServer(serverId: String): Boolean {

        if (servers.size <= 1) {
            return false
        }

        val removed = servers.removeAll {
            it.id == serverId
        }

        if (!removed) {
            return false
        }

        refreshAlgorithms()

        return true
    }

    /**
     * Thêm key dùng chung cho hai thuật toán.
     */
    fun addKey(key: HashKey): Boolean {

        if (keys.size >= 10000 || key.value.isBlank() || keys.any { it.id == key.id || it.value.trim().equals(key.value.trim(), ignoreCase = true) }) {
            return false
        }

        keys.add(key.copy(value = key.value.trim()))
        refreshKeyAssignments()

        return true
    }

    /**
     * Xóa key khỏi dữ liệu chung.
     */
    fun removeKey(keyId: String): Boolean {

        val removed = keys.removeAll {
            it.id == keyId
        }

        if (removed) refreshKeyAssignments()

        return removed
    }

    /**
     * Cấu hình Virtual Nodes.
     * Chỉ xây dựng lại Consistent Hashing.
     */
    fun configureVirtualNodes(
        enabled: Boolean,
        nodesPerServer: Int
    ): Boolean {

        if (nodesPerServer !in 1..20) {
            return false
        }
        if (virtualNodesEnabled == enabled && virtualNodesPerServer == nodesPerServer) return true

        val oldMapping = previousConsistentMapping

        virtualNodesEnabled = enabled
        virtualNodesPerServer = nodesPerServer

        consistentHashing = ConsistentHashing(
            initialServers = servers.toList(),
            initialKeys = keys.toList(),
            virtualNodesEnabled = virtualNodesEnabled,
            virtualNodesPerServer = virtualNodesPerServer
        )

        val newMapping = getConsistentMapping()
        consistentRehashing = createRehashingSnapshot(
            oldMapping,
            newMapping,
            previousServerNames,
            previousKeyNames,
            forceChanged = true
        )

        consistentMovedKeys = countMovedKeys(
            oldMapping,
            newMapping
        )

        previousConsistentMapping = newMapping

        return true
    }

    /**
     * Tra cứu một key bằng Traditional Hashing.
     */
    fun lookupTraditional(keyId: String) =
        traditionalHashing.lookup(keyId)

    /**
     * Tra cứu một key bằng Consistent Hashing.
     */
    fun lookupConsistent(keyId: String) =
        consistentHashing.lookup(keyId)

    private val serverPalette = listOf(
        ServerAColor,
        ServerBColor,
        ServerCColor,
        ServerDColor,
        Color(0xFF3B82F6),
        Color(0xFF10B981),
        Color(0xFF8B5CF6),
        Color(0xFFF59E0B),
        Color(0xFFEC4899),
        Color(0xFF06B6D4)
    )

    /**
     * Chuyển màu server theo index.
     */
    private fun getServerColor(index: Int): Color {
        return serverPalette[index % serverPalette.size]
    }

    /**
     * Chuyển dữ liệu thuật toán thành model UI.
     */
    fun getSnapshot(): HashingSnapshot {

        val traditional =
            traditionalHashing.calculateDistribution()

        val consistent =
            consistentHashing.calculateDistribution()

        val traditionalAssignments = traditional.assignments.associateBy {
            it.key.id
        }

        val consistentMap = consistent.assignments.associate {
            it.key.id to it.serverId
        }
        val consistentNodeMap = consistent.assignments.associate {
            it.key.id to it.virtualNode.nodeName
        }
        val consistentNodePositionMap = consistent.assignments.associate {
            it.key.id to it.virtualNode.position
        }

        val serverInfos = servers.mapIndexed { index, server ->

            val keyCount = consistent.serverKeyCounts[server.id] ?: 0

            ServerInfo(
                id = server.id,
                name = server.name,
                index = index,
                keyCount = keyCount,
                color = getServerColor(index)
            )
        }

        val keyInfos = keys.map { key ->

            val traditionalAssignment = traditionalAssignments[key.id]

            val traditionalServer = traditionalAssignment?.serverId.orEmpty()

            val consistentServer =
                consistentMap[key.id] ?: ""

            val hashValue = traditionalAssignment?.hashValue ?: HashFunction.hash(key.id)

            KeyInfo(
                id = key.id,
                value = key.value,
                hashValue = hashValue,
                traditionalServer = traditionalServer,
                consistentServer = consistentServer,
                consistentNode = consistentNodeMap[key.id] ?: "",
                movedInTraditional = traditionalRehashing.previousMapping[key.id]?.let { it != traditionalServer } ?: false,
                movedInConsistent = consistentRehashing.previousMapping[key.id]?.let { it != consistentServer } ?: false,
                ringPosition = toRingPercent(hashValue),
                traditionalServerIndex = traditionalAssignment?.serverIndex ?: -1,
                traditionalServerCount = traditionalAssignment?.serverCount ?: servers.size,
                consistentNodePosition = consistentNodePositionMap[key.id] ?: 0L
            )
        }
        return HashingSnapshot(
            servers = serverInfos,
            keys = keyInfos,
            traditionalDistribution =
                traditional.serverKeyCounts,
            consistentDistribution =
                consistent.serverKeyCounts,
            consistentRingNodes =
                consistent.ringNodes,
            virtualNodesEnabled = virtualNodesEnabled,
            virtualNodesPerServer = virtualNodesPerServer,
            traditionalMovedKeys = traditionalMovedKeys,
            consistentMovedKeys = consistentMovedKeys,
            totalKeys = keys.size,
            nextServerId = previewServerId(),
            nextKeyId = previewKeyId(),
            traditionalRehashing = traditionalRehashing,
            consistentRehashing = consistentRehashing
        )
    }
    /**
     * Lấy danh sách server đầu vào.
     */
    fun getServers(): List<HashServer> {
        return servers.toList()
    }
    /**
     * Lấy danh sách key đầu vào.
     */
    fun getKeys(): List<HashKey> {
        return keys.toList()
    }
    fun getTotalServers(): Int {
        return servers.size
    }
    fun getTotalKeys(): Int {
        return keys.size
    }
    fun isVirtualNodesEnabled(): Boolean {
        return virtualNodesEnabled
    }
    fun getVirtualNodesPerServer(): Int {
        return virtualNodesPerServer
    }

    fun setServerCount(targetCount: Int): Boolean {
        if (targetCount <= 0 || targetCount > 500) return false
        val oldSize = servers.size
        while (servers.size < targetCount) {
            val id = generateServerId()
            val name = "Server $id"
            if (servers.any { it.name.equals(name, ignoreCase = true) }) continue
            servers.add(HashServer(id, name))
        }
        while (servers.size > targetCount && servers.size > 1) servers.removeAt(servers.lastIndex)
        if (servers.size != oldSize) refreshAlgorithms()
        return servers.size == targetCount
    }

    fun setKeyCount(targetCount: Int): Boolean {
        if (targetCount < 0 || targetCount > 10000) return false
        val oldSize = keys.size
        while (keys.size < targetCount) {
            val id = generateKeyId()
            keys.add(HashKey(id, uniqueDisplayName("Key $id", keys.map { it.value })))
        }
        while (keys.size > targetCount) keys.removeAt(keys.lastIndex)
        if (keys.size != oldSize) refreshKeyAssignments()
        return keys.size == targetCount
    }

    fun addServersWithNames(names: List<String>): Boolean {
        val cleaned = names.map(String::trim)
        if (cleaned.isEmpty() || servers.size + cleaned.size > 500 || cleaned.any(String::isEmpty)) return false
        val existingNames = servers.map { it.name.trim().lowercase() }.toSet()
        if (cleaned.distinctBy { it.lowercase() }.size != cleaned.size || cleaned.any { it.lowercase() in existingNames }) return false
        cleaned.forEach { name -> servers.add(HashServer(generateServerId(), name)) }
        refreshAlgorithms()
        return true
    }

    fun addServers(count: Int): Boolean {
        if (count <= 0) return false
        if (servers.size + count > 500) return false
        repeat(count) {
            val id = generateServerId()
            val baseName = "Server $id"
            val uniqueName = uniqueDisplayName(baseName, servers.map { it.name })
            servers.add(HashServer(id, uniqueName))
        }
        refreshAlgorithms()
        return true
    }

    fun removeServers(count: Int): Boolean {
        if (count <= 0 || servers.size - count < 1) return false
        repeat(count) { servers.removeAt(servers.lastIndex) }
        refreshAlgorithms()
        return true
    }

    fun addKeysWithValues(values: List<String>): Boolean {
        val cleaned = values.map(String::trim)
        if (cleaned.isEmpty() || keys.size + cleaned.size > 10000 || cleaned.any(String::isEmpty)) return false
        val existingNames = keys.map { it.value.trim().lowercase() }.toSet()
        if (cleaned.distinctBy { it.lowercase() }.size != cleaned.size || cleaned.any { it.lowercase() in existingNames }) return false
        cleaned.forEach { value -> keys.add(HashKey(generateKeyId(), value)) }
        refreshKeyAssignments()
        return true
    }

    fun addKeys(count: Int): Boolean {
        if (count <= 0 || keys.size + count > 10000) return false
        repeat(count) {
            val id = generateKeyId()
            val name = uniqueDisplayName("Key $id", keys.map { it.value })
            keys.add(HashKey(id, name))
        }
        refreshKeyAssignments()
        return true
    }

    fun removeKeys(count: Int): Boolean {
        if (count <= 0 || keys.size - count < 0) return false
        repeat(count) { keys.removeAt(keys.lastIndex) }
        refreshKeyAssignments()
        return true
    }
}
