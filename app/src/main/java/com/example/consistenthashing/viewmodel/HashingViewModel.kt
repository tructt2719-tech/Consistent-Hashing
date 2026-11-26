package com.example.consistenthashing.ui.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

import com.example.consistenthashing.data.HashingRepository
import com.example.consistenthashing.data.HashingSnapshot
import com.example.consistenthashing.algorithm.HashKey
import com.example.consistenthashing.algorithm.HashServer
import com.example.consistenthashing.algorithm.ConsistentLookupResult
import com.example.consistenthashing.algorithm.KeyAssignment

/**
 * Thuật toán đang được người dùng lựa chọn.
 */
enum class HashingAlgorithm {
    TRADITIONAL,
    CONSISTENT
}

/**
 * Trạng thái tổng thể của ứng dụng.
 */
data class HashingUiState(
    val snapshot: HashingSnapshot,
    val selectedAlgorithm: HashingAlgorithm =
        HashingAlgorithm.TRADITIONAL,
    val isHashRingDirty: Boolean = true,
    val message: String? = null
)

/**
 * ViewModel quản lý dữ liệu và trạng thái giao diện.
 */
class HashingViewModel(
    private val repository: HashingRepository =
        HashingRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        HashingUiState(
            snapshot = repository.getSnapshot()
        )
    )

    val uiState: StateFlow<HashingUiState> =
        _uiState.asStateFlow()

    /**
     * Cập nhật dữ liệu từ Repository lên giao diện và đánh dấu hash ring cần cập nhật.
     */
    private fun refresh(message: String? = null, makeDirty: Boolean = true) {
        _uiState.value = _uiState.value.copy(
            snapshot = repository.getSnapshot(),
            isHashRingDirty = if (makeDirty) true else _uiState.value.isHashRingDirty,
            message = message
        )
    }

    /**
     * Cập nhật vòng băm (Consistent Hashing update).
     */
    fun updateHashRing() {
        _uiState.value = _uiState.value.copy(
            snapshot = repository.getSnapshot(),
            isHashRingDirty = false,
            message = "Vòng băm đã được cập nhật!"
        )
    }

    /**
     * Chọn thuật toán muốn mô phỏng.
     */
    fun selectAlgorithm(algorithm: HashingAlgorithm) {
        _uiState.value = _uiState.value.copy(
            selectedAlgorithm = algorithm,
            message = null
        )
    }

    /**
     * Thêm server mới.
     */
    fun addServer(serverName: String): Boolean {
        val name = serverName.trim()
        if (name.isEmpty()) {
            refresh("Tên server không được để trống.", makeDirty = false)
            return false
        }

        if (repository.getTotalServers() >= 500 || repository.getServers().any { it.name.trim().equals(name, ignoreCase = true) }) {
            refresh("Server limit reached or name already exists.", makeDirty = false)
            return false
        }
        val id = repository.generateServerId()
        val server = HashServer(id = id, name = name)
        val success = repository.addServer(server)

        if (!success) {
            refresh("Không thể thêm server.", makeDirty = false)
            return false
        }

        refresh("Đã thêm $name thành công.")
        return true
    }

    fun addNextServer(): Boolean {
        val id = repository.previewServerId()
        val name = "Server $id"
        val success = repository.addServers(1)
        if (success) {
            refresh("Đã thêm $name thành công.")
        } else {
            refresh("Không thể thêm server mới.", makeDirty = false)
        }
        return success
    }

    fun removeLastServer(): Boolean {
        val currentServers = repository.getServers()
        if (currentServers.size <= 1) {
            refresh("Phải duy trì ít nhất 1 server trong hệ thống.", makeDirty = false)
            return false
        }
        val lastServer = currentServers.last()
        return removeServer(lastServer.id)
    }

    fun removeServer(serverId: String): Boolean {
        val success = repository.removeServer(serverId)
        if (!success) {
            refresh("Không thể xóa server. Hãy kiểm tra ID hoặc số server hiện tại.", makeDirty = false)
            return false
        }
        refresh("Đã xóa server $serverId.")
        return true
    }

    fun addServers(count: Int): Boolean {
        if (count <= 0) {
            refresh("Số lượng thêm phải lớn hơn 0.", makeDirty = false)
            return false
        }
        val success = repository.addServers(count)
        if (success) {
            refresh("Đã thêm $count server thành công.")
        } else {
            refresh("Không thể thêm server.", makeDirty = false)
        }
        return success
    }

    fun removeServers(count: Int): Boolean {
        if (count <= 0) {
            refresh("Số lượng xóa phải lớn hơn 0.", makeDirty = false)
            return false
        }
        val success = repository.removeServers(count)
        if (success) {
            refresh("Đã xóa $count server thành công.")
        } else {
            refresh("Không thể xóa server. Phải giữ lại ít nhất 1 server.", makeDirty = false)
        }
        return success
    }

    fun addKey(keyId: String, value: String): Boolean {
        val id = keyId.trim()
        val keyValue = value.trim()
        if (id.isEmpty() || keyValue.isEmpty()) {
            refresh("Key và value không được để trống.", makeDirty = false)
            return false
        }

        val key = HashKey(id = id, value = keyValue)
        val success = repository.addKey(key)

        if (!success) {
            refresh("Key đã tồn tại hoặc không hợp lệ.", makeDirty = false)
            return false
        }

        refresh("Đã thêm key $id thành công.", makeDirty = false)
        return true
    }

    fun addDefaultNextKey(): Boolean {
        val success = repository.addKeys(1)
        refresh(if (success) "Added a key." else "Unable to add a key.", makeDirty = false)
        return success
    }

    fun removeLastKey(): Boolean {
        val currentKeys = repository.getKeys()
        if (currentKeys.isEmpty()) {
            refresh("Danh sách key hiện đang rỗng.", makeDirty = false)
            return false
        }
        val lastKey = currentKeys.last()
        return removeKey(lastKey.id)
    }

    fun removeKey(keyId: String): Boolean {
        val success = repository.removeKey(keyId)
        if (!success) {
            refresh("Không tìm thấy key $keyId.", makeDirty = false)
            return false
        }
        refresh("Đã xóa key $keyId.", makeDirty = false)
        return true
    }

    fun addKeys(count: Int): Boolean {
        if (count <= 0) {
            refresh("Số lượng thêm phải lớn hơn 0.", makeDirty = false)
            return false
        }
        val success = repository.addKeys(count)
        if (success) {
            refresh("Đã thêm $count key thành công.", makeDirty = false)
        } else {
            refresh("Không thể thêm key.", makeDirty = false)
        }
        return success
    }

    fun addServersWithNames(names: List<String>): Boolean {
        val validNames = names.map { it.trim() }
        if (validNames.isEmpty() || validNames.any { it.isEmpty() }) {
            refresh("Tên server không được để trống.", makeDirty = false)
            return false
        }
        val success = repository.addServersWithNames(validNames)
        if (success) {
            refresh("Đã thêm ${validNames.size} server thành công.")
        } else {
            refresh("Không thể thêm server.", makeDirty = false)
        }
        return success
    }

    fun addKeysWithValues(values: List<String>): Boolean {
        val validValues = values.map { it.trim() }
        if (validValues.isEmpty() || validValues.any { it.isEmpty() }) {
            refresh("Giá trị key không được để trống.", makeDirty = false)
            return false
        }
        val success = repository.addKeysWithValues(validValues)
        if (success) {
            refresh("Đã thêm ${validValues.size} key thành công.", makeDirty = false)
        } else {
            refresh("Không thể thêm key.", makeDirty = false)
        }
        return success
    }

    fun removeKeys(count: Int): Boolean {
        if (count <= 0) {
            refresh("Số lượng xóa phải lớn hơn 0.", makeDirty = false)
            return false
        }
        val success = repository.removeKeys(count)
        if (success) {
            refresh("Đã xóa $count key thành công.", makeDirty = false)
        } else {
            refresh("Không thể xóa quá số lượng key hiện có.", makeDirty = false)
        }
        return success
    }

    /**
     * Đặt trực tiếp số lượng Server (cho màn hình Comparison).
     */
    fun setServerCount(count: Int): Boolean {
        if (count <= 0 || count > 500) {
            refresh("Số lượng Server phải từ 1 đến 500.", makeDirty = false)
            return false
        }
        val success = repository.setServerCount(count)
        if (success) {
            refresh("Đã áp dụng cấu hình: $count server.")
        } else {
            refresh("Không thể cập nhật số lượng server.", makeDirty = false)
        }
        return success
    }

    /**
     * Đặt trực tiếp số lượng Key (cho màn hình Comparison).
     */
    fun setKeyCount(count: Int): Boolean {
        if (count < 0 || count > 10000) {
            refresh("Số lượng Key phải từ 0 đến 10000.", makeDirty = false)
            return false
        }
        val success = repository.setKeyCount(count)
        if (success) {
            refresh("Đã áp dụng cấu hình: $count key.", makeDirty = false)
        } else {
            refresh("Không thể cập nhật số lượng key.", makeDirty = false)
        }
        return success
    }

    /**
     * Áp dụng đồng thời cả số lượng Server và Key cho màn hình Comparison.
     */
    fun applyServerAndKeyCount(serverCount: Int, keyCount: Int): Boolean {
        if (serverCount !in 1..500) {
            refresh("Số lượng Server phải từ 1 đến 500.", makeDirty = false)
            return false
        }
        if (keyCount !in 0..10000) {
            refresh("Số lượng Key phải từ 0 đến 10.000.", makeDirty = false)
            return false
        }
        val sSuccess = repository.setServerCount(serverCount)
        val kSuccess = repository.setKeyCount(keyCount)
        val success = sSuccess && kSuccess
        if (success) {
            refresh("Đã áp dụng cấu hình")
        } else {
            refresh("Không thể áp dụng cấu hình.", makeDirty = false)
        }
        return success
    }

    fun configureVirtualNodes(enabled: Boolean, nodesPerServer: Int): Boolean {
        if (nodesPerServer !in 1..20) {
            refresh("Số Virtual Nodes phải lớn hơn 0.", makeDirty = false)
            return false
        }

        val success = repository.configureVirtualNodes(enabled = enabled, nodesPerServer = nodesPerServer)
        if (!success) {
            refresh("Không thể cập nhật cấu hình Virtual Nodes.", makeDirty = false)
            return false
        }

        val message = if (enabled) {
            "Đã bật Virtual Nodes: $nodesPerServer node/server."
        } else {
            "Đã tắt Virtual Nodes."
        }
        refresh(message)
        return true
    }

    fun lookupTraditional(keyId: String): KeyAssignment? {
        return repository.lookupTraditional(keyId)
    }

    fun lookupConsistent(keyId: String): ConsistentLookupResult? {
        return repository.lookupConsistent(keyId)
    }

    fun refreshData() {
        refresh(makeDirty = false)
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }

    fun getCurrentSnapshot(): HashingSnapshot {
        return _uiState.value.snapshot
    }
}
