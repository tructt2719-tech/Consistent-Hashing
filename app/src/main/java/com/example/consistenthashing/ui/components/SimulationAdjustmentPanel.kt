package com.example.consistenthashing.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.consistenthashing.data.HashingSnapshot
import com.example.consistenthashing.ui.theme.*

@Composable
fun SimulationAdjustmentPanel(
    snapshot: HashingSnapshot,
    nextServerId: String,
    nextKeyId: String,
    consistent: Boolean,
    isHashRingDirty: Boolean = false,
    onAddServers: (List<String>) -> Boolean,
    onRemoveServers: (Int) -> Boolean,
    onAddKeys: (List<String>) -> Boolean,
    onRemoveKeys: (Int) -> Boolean,
    onPrimaryAction: () -> Unit,
    onConfigureVirtualNodes: (() -> Unit)?
) {
    var action by remember { mutableStateOf<DialogActionType?>(null) }
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = CardSurface), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Điều chỉnh mô phỏng", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Spacer(Modifier.height(12.dp))
            listOf("Thêm server", "Xóa server", "Thêm key", "Xóa key").chunked(2).forEachIndexed { row, labels ->
                if (row > 0) Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    labels.forEachIndexed { col, label ->
                        val kind = if (row == 0) DialogActionType.entries[col] else DialogActionType.entries[col + 2]
                        val enabled = when (kind) {
                            DialogActionType.ADD_SERVER -> snapshot.servers.size < 500
                            DialogActionType.REMOVE_SERVER -> snapshot.servers.size > 1
                            DialogActionType.ADD_KEY -> snapshot.keys.size < 10000
                            DialogActionType.REMOVE_KEY -> snapshot.keys.isNotEmpty()
                        }
                        OutlinedButton(onClick = { action = kind }, enabled = enabled, modifier = Modifier.weight(1f), shape = RoundedCornerShape(20.dp)) {
                            Icon(if (kind.name.startsWith("ADD")) Icons.Default.Add else Icons.Default.Remove, null)
                            Spacer(Modifier.width(4.dp)); Text(label, fontSize = 13.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Button(onClick = onPrimaryAction, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(24.dp), colors = ButtonDefaults.buttonColors(containerColor = if (consistent && isHashRingDirty) TealPrimary else BluePrimary)) {
                Text(if (consistent) "Cập nhật vòng băm" else "Xem kết quả Rehashing")
            }
            if (onConfigureVirtualNodes != null) {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = onConfigureVirtualNodes, modifier = Modifier.fillMaxWidth()) { Text("Configure Virtual Nodes") }
            }
        }
    }
    action?.let { selected ->
        val isServer = selected == DialogActionType.ADD_SERVER || selected == DialogActionType.REMOVE_SERVER
        QuantityActionDialog(
            actionType = selected,
            currentCount = if (isServer) snapshot.servers.size else snapshot.keys.size,
            existingServers = snapshot.servers,
            existingKeys = snapshot.keys,
            nextId = if (isServer) nextServerId else nextKeyId,
            onDismiss = { action = null },
            onConfirmNames = { names ->
                val added = if (isServer) onAddServers(names) else onAddKeys(names)
                if (added) action = null
                added
            },
            onConfirmCount = { count ->
                val removed = if (isServer) onRemoveServers(count) else onRemoveKeys(count)
                if (removed) action = null
                removed
            }
        )
    }
}
