package com.example.consistenthashing

import com.example.consistenthashing.algorithm.ConsistentHashing
import com.example.consistenthashing.algorithm.HashFunction
import com.example.consistenthashing.algorithm.HashKey
import com.example.consistenthashing.algorithm.HashServer
import com.example.consistenthashing.algorithm.TraditionalHashing
import com.example.consistenthashing.data.HashingRepository
import com.example.consistenthashing.ui.viewmodel.HashingAlgorithm
import com.example.consistenthashing.ui.viewmodel.HashingViewModel
import org.junit.Assert.*
import org.junit.Test

class HashingUnitTest {

    @Test
    fun generatedIdsAreStableAndNeverReusedAfterRemoval() {
        val repo = HashingRepository()
        val firstServerId = repo.getSnapshot().nextServerId
        assertTrue(repo.addServersWithNames(listOf("Custom server")))
        assertEquals(firstServerId, repo.getServers().last().id)
        assertTrue(repo.removeServers(1))
        assertTrue(repo.addServersWithNames(listOf("Replacement server")))
        assertEquals("S006", repo.getServers().last().id)

        val firstKeyId = repo.getSnapshot().nextKeyId
        assertTrue(repo.addKeysWithValues(listOf("Custom key")))
        assertEquals(firstKeyId, repo.getKeys().last().id)
        assertTrue(repo.removeKeys(1))
        assertTrue(repo.addKeysWithValues(listOf("Replacement key")))
        assertEquals("K010", repo.getKeys().last().id)
    }

    @Test
    fun repositoryRejectsBlankDuplicateNamesAndLimitOverflow() {
        val repo = HashingRepository()
        assertFalse(repo.addServersWithNames(listOf("  ")))
        assertFalse(repo.addServersWithNames(listOf("Server A")))
        assertFalse(repo.addServersWithNames(listOf("same", "SAME")))
        assertFalse(repo.addKeysWithValues(listOf(" ")))
        assertFalse(repo.addKeysWithValues(listOf("Hà Nội")))
        assertFalse(repo.addKeysWithValues(listOf("same", "SAME")))
        assertFalse(repo.setServerCount(501))
        assertFalse(repo.setKeyCount(10001))
    }

    @Test
    fun repositoryKeepsSharedInputsAndVirtualNodesOnlyChangeConsistentResults() {
        val repo = HashingRepository()
        assertTrue(repo.addServersWithNames(listOf("New server")))
        assertTrue(repo.addKeysWithValues(listOf("New key")))
        val before = repo.getSnapshot()
        val newKey = repo.getKeys().last()
        assertEquals(HashFunction.hash(newKey.id), before.keys.last().hashValue)
        assertEquals(HashFunction.hash(newKey.id).rem(repo.getTotalServers()).toInt(),
            repo.lookupTraditional(newKey.id)?.let { repo.getServers().indexOfFirst { server -> server.id == it.serverId } })

        val traditionalBefore = before.traditionalDistribution
        assertTrue(repo.configureVirtualNodes(enabled = true, nodesPerServer = 3))
        val after = repo.getSnapshot()
        assertEquals(traditionalBefore, after.traditionalDistribution)
        assertEquals(repo.getTotalServers() * 3, after.consistentRingNodes.size)
        assertTrue(after.consistentRingNodes.all { it.isVirtual })
        assertTrue(after.consistentRingNodes.all { it.position == HashFunction.hash(it.nodeName) })
    }

    @Test
    fun keyChangesUpdateBothDistributionsWithoutRebuildingTheRingOrCountingMovement() {
        val repo = HashingRepository()
        val ringBefore = repo.getSnapshot().consistentRingNodes
        assertTrue(repo.addKeysWithValues(listOf("New key")))

        val afterAdd = repo.getSnapshot()
        assertEquals(ringBefore, afterAdd.consistentRingNodes)
        assertEquals(afterAdd.totalKeys, afterAdd.traditionalDistribution.values.sum())
        assertEquals(afterAdd.totalKeys, afterAdd.consistentDistribution.values.sum())
        assertEquals(0, afterAdd.traditionalRehashing.movedKeys)
        assertEquals(0, afterAdd.consistentRehashing.movedKeys)
        assertEquals(8, afterAdd.traditionalRehashing.unchangedKeys)
        assertEquals(8, afterAdd.consistentRehashing.unchangedKeys)
        assertEquals(8, afterAdd.traditionalRehashing.previousKeyCount)
        assertEquals(9, afterAdd.traditionalRehashing.currentKeyCount)

        assertTrue(repo.removeKeys(1))
        val afterRemove = repo.getSnapshot()
        assertEquals(ringBefore, afterRemove.consistentRingNodes)
        assertEquals(8, afterRemove.totalKeys)
        assertEquals(afterRemove.totalKeys, afterRemove.traditionalDistribution.values.sum())
        assertEquals(afterRemove.totalKeys, afterRemove.consistentDistribution.values.sum())
        assertEquals(0, afterRemove.consistentRehashing.movedKeys)
    }

    @Test
    fun traditionalSnapshotCarriesModuloAssignmentsAndIncludesEmptyServers() {
        val repo = HashingRepository(
            initialServers = listOf(
                HashServer("S001", "One"),
                HashServer("S002", "Two"),
                HashServer("S003", "Three")
            ),
            initialKeys = listOf(HashKey("K001", "Only key"))
        )

        val snapshot = repo.getSnapshot()
        val key = snapshot.keys.single()
        val expectedIndex = (HashFunction.hash(key.id) % snapshot.servers.size).toInt()

        assertEquals(HashFunction.hash(key.id), key.hashValue)
        assertEquals(snapshot.servers.size, key.traditionalServerCount)
        assertEquals(expectedIndex, key.traditionalServerIndex)
        assertEquals(snapshot.servers[expectedIndex].id, key.traditionalServer)
        assertEquals(3, snapshot.traditionalDistribution.size)
        assertEquals(1, snapshot.traditionalDistribution.values.sum())
        assertEquals(2, snapshot.traditionalDistribution.values.count { it == 0 })
    }

    @Test
    fun traditionalSnapshotRefreshesAfterAddingAndRemovingServersAndKeys() {
        val repo = HashingRepository()

        fun assertModuloSnapshot() {
            val snapshot = repo.getSnapshot()
            assertEquals(snapshot.servers.map { it.id }.toSet(), snapshot.traditionalDistribution.keys)
            assertEquals(snapshot.totalKeys, snapshot.traditionalDistribution.values.sum())
            snapshot.keys.forEach { key ->
                val index = (HashFunction.hash(key.id) % snapshot.servers.size).toInt()
                assertEquals(index, key.traditionalServerIndex)
                assertEquals(snapshot.servers[index].id, key.traditionalServer)
            }
        }

        assertModuloSnapshot()
        assertTrue(repo.addServersWithNames(listOf("Traditional UI server")))
        assertModuloSnapshot()
        assertTrue(repo.removeServers(1))
        assertModuloSnapshot()
        assertTrue(repo.addKeysWithValues(listOf("Traditional UI key")))
        assertModuloSnapshot()
        assertTrue(repo.removeKeys(1))
        assertModuloSnapshot()
    }

    @Test
    fun viewModelEmitsFreshSharedSnapshotAndSelectionThroughStateFlow() {
        val viewModel = HashingViewModel()
        assertTrue(viewModel.addServersWithNames(listOf("From Traditional")))
        val afterServer = viewModel.uiState.value.snapshot
        assertEquals("From Traditional", afterServer.servers.last().name)
        assertEquals(afterServer.servers.map { it.id }.toSet(), afterServer.consistentRingNodes.map { it.serverId }.toSet())

        assertTrue(viewModel.addKeysWithValues(listOf("From Consistent")))
        val afterKey = viewModel.uiState.value.snapshot
        assertEquals("From Consistent", afterKey.keys.last().value)
        assertEquals(afterKey.totalKeys, afterKey.traditionalDistribution.values.sum())
        assertEquals(afterKey.totalKeys, afterKey.consistentDistribution.values.sum())

        viewModel.selectAlgorithm(HashingAlgorithm.CONSISTENT)
        assertEquals(HashingAlgorithm.CONSISTENT, viewModel.uiState.value.selectedAlgorithm)
    }

    @Test
    fun bothAlgorithmsHashIdsAndNamesDoNotAffectPositions() {
        val keysA = listOf(HashKey("K001", "Original name"))
        val keysB = listOf(HashKey("K001", "Renamed key"))
        val serversA = listOf(HashServer("S001", "Original server"), HashServer("S002", "Other"))
        val serversB = listOf(HashServer("S001", "Renamed server"), HashServer("S002", "Other"))

        val traditionalA = TraditionalHashing(serversA, keysA).lookup("K001")
        val traditionalB = TraditionalHashing(serversB, keysB).lookup("K001")
        assertEquals(HashFunction.hash("K001"), traditionalA?.hashValue)
        assertEquals(traditionalA?.serverId, traditionalB?.serverId)

        val consistentA = ConsistentHashing(serversA, keysA, true, 3).lookup("K001")
        val consistentB = ConsistentHashing(serversB, keysB, true, 3).lookup("K001")
        assertEquals(HashFunction.hash("K001"), consistentA?.hashValue)
        assertEquals(consistentA?.virtualNode?.position, consistentB?.virtualNode?.position)
        val ring = ConsistentHashing(serversA, keysA, true, 3).getRingNodes()
        assertEquals(HashFunction.hash("S001#1"), ring.first { it.nodeName == "S001#1" }.position)
    }

    @Test
    fun testHashFunctionConsistency() {
        val hash1 = HashFunction.hash("k01")
        val hash2 = HashFunction.hash("k01")
        assertEquals(hash1, hash2)

        val unicodeHash = HashFunction.hash("Hà Nội")
        assertTrue(unicodeHash > 0)
    }

    @Test
    fun testTraditionalHashingBasic() {
        val servers = listOf(HashServer("A", "Server A"), HashServer("B", "Server B"))
        val keys = listOf(HashKey("k01", "Hà Nội"), HashKey("k02", "Đà Nẵng"))
        val traditional = TraditionalHashing(servers, keys)

        assertEquals(2, traditional.getTotalServers())
        assertEquals(2, traditional.getTotalKeys())

        val lookup = traditional.lookup("k01")
        assertNotNull(lookup)
        assertEquals(lookup?.serverId, traditional.getServers()[(HashFunction.hash("k01") % 2).toInt()].id)

        // Add server
        val added = traditional.addServer(HashServer("C", "Server C"))
        assertTrue(added)
        assertEquals(3, traditional.getTotalServers())
        assertNotNull(traditional.lastRehashing)

        // Remove non-existent server
        val removedFake = traditional.removeServer("Z")
        assertFalse(removedFake)

        // Remove server leaving at least 1
        val removedC = traditional.removeServer("C")
        assertTrue(removedC)
        assertEquals(2, traditional.getTotalServers())

        // Try removing down to 0 servers (should fail)
        traditional.removeServer("B")
        val removedA = traditional.removeServer("A")
        assertFalse(removedA) // Can't remove last server
    }

    @Test
    fun testConsistentHashingBasic() {
        val servers = listOf(HashServer("A", "Server A"), HashServer("B", "Server B"))
        val keys = listOf(HashKey("k01", "Hà Nội"), HashKey("k02", "Đà Nẵng"))
        val consistent = ConsistentHashing(servers, keys, virtualNodesEnabled = true, virtualNodesPerServer = 5)

        assertEquals(2, consistent.getTotalServers())
        assertEquals(10, consistent.getTotalRingPositions()) // 2 servers * 5 VNs

        val lookup = consistent.lookup("k01")
        assertNotNull(lookup)

        // Configure virtual nodes with invalid count
        val invalidVN = consistent.configureVirtualNodes(true, 0)
        assertFalse(invalidVN)

        // Configure virtual nodes valid
        val validVN = consistent.configureVirtualNodes(true, 10)
        assertTrue(validVN)
        assertEquals(20, consistent.getTotalRingPositions())
    }

    @Test
    fun testLargeScalePerformance() {
        val servers = (1..500).map { HashServer("S$it", "Server $it") }
        val keys = (1..10000).map { HashKey("key$it", "Value $it") }

        val repo = HashingRepository(initialServers = servers.take(4), initialKeys = keys.take(100))
        val snapshot = repo.getSnapshot()
        assertEquals(4, snapshot.servers.size)
        assertEquals(100, snapshot.keys.size)

        // Set server count to 500 and key count to 10000
        val setServers = repo.setServerCount(500)
        assertTrue(setServers)
        assertEquals(500, repo.getTotalServers())

        val setKeys = repo.setKeyCount(10000)
        assertTrue(setKeys)
        assertEquals(10000, repo.getTotalKeys())

        val largeSnapshot = repo.getSnapshot()
        assertEquals(500, largeSnapshot.servers.size)
        assertEquals(10000, largeSnapshot.keys.size)
        assertEquals(500, largeSnapshot.traditionalDistribution.size)
        assertEquals(10000, largeSnapshot.traditionalDistribution.values.sum())
        largeSnapshot.keys.forEach { key ->
            val expectedIndex = (HashFunction.hash(key.id) % largeSnapshot.servers.size).toInt()
            assertEquals(expectedIndex, key.traditionalServerIndex)
            assertEquals(largeSnapshot.servers[expectedIndex].id, key.traditionalServer)
            assertEquals(largeSnapshot.servers.size, key.traditionalServerCount)
        }
    }
}
