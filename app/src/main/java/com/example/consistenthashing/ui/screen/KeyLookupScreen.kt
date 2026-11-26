package com.example.consistenthashing.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.consistenthashing.algorithm.ConsistentLookupResult
import com.example.consistenthashing.algorithm.HashFunction
import com.example.consistenthashing.algorithm.KeyAssignment
import com.example.consistenthashing.data.HashingSnapshot
import com.example.consistenthashing.ui.components.AppBottomNavigation
import com.example.consistenthashing.ui.components.HashRingCanvas
import com.example.consistenthashing.ui.components.HeaderBar
import com.example.consistenthashing.ui.components.NavTab
import com.example.consistenthashing.ui.components.toRingVisualization
import com.example.consistenthashing.ui.theme.AlertRed
import com.example.consistenthashing.ui.theme.AlertRedContainer
import com.example.consistenthashing.ui.theme.AppBackground
import com.example.consistenthashing.ui.theme.BlueContainer
import com.example.consistenthashing.ui.theme.BluePrimary
import com.example.consistenthashing.ui.theme.CardBorder
import com.example.consistenthashing.ui.theme.CardSurface
import com.example.consistenthashing.ui.theme.ConsistentHashingTheme
import com.example.consistenthashing.ui.theme.TealContainer
import com.example.consistenthashing.ui.theme.TealDark
import com.example.consistenthashing.ui.theme.TealPrimary
import com.example.consistenthashing.ui.theme.TextPrimary
import com.example.consistenthashing.ui.theme.TextSecondary

@Composable
fun KeyLookupScreen(
    snapshot: HashingSnapshot? = null,
    onBackClick: () -> Unit = {},
    onSwitchToServerLookup: () -> Unit = {},
    onLookupTraditional: (String) -> KeyAssignment? = { null },
    onLookupConsistent: (String) -> ConsistentLookupResult? = { null },
    onTabSelected: (NavTab) -> Unit = {}
) {
    val keysList = snapshot?.keys ?: emptyList()
    val totalServers = snapshot?.servers?.size ?: 0

    var selectedKeyId by remember {
        mutableStateOf(keysList.firstOrNull()?.id.orEmpty())
    }

    // Auto update selectedKeyId if deleted or missing from snapshot
    val availableKeyIds = remember(keysList) { keysList.map { it.id } }
    LaunchedEffect(availableKeyIds) {
        if (selectedKeyId !in availableKeyIds) {
            selectedKeyId = availableKeyIds.firstOrNull().orEmpty()
        }
    }

    var dropdownExpanded by remember { mutableStateOf(false) }

    // Lookup results state (null when not looked up or reset)
    var lookedUpKeyId by remember { mutableStateOf<String?>(null) }
    var traditionalLookup by remember { mutableStateOf<KeyAssignment?>(null) }
    var consistentLookup by remember { mutableStateOf<ConsistentLookupResult?>(null) }
    var hasAttemptedLookup by remember { mutableStateOf(false) }

    // Invalidate lookup when snapshot or selectedKeyId changes
    LaunchedEffect(snapshot, selectedKeyId) {
        lookedUpKeyId = null
        traditionalLookup = null
        consistentLookup = null
        hasAttemptedLookup = false
    }

    val currentKeyItem = keysList.find { it.id == selectedKeyId }
    val ringVisualization = snapshot?.toRingVisualization()
    val serverNodes = ringVisualization?.physicalServers.orEmpty()
    val virtualNodes = ringVisualization?.virtualNodes.orEmpty()
    val keyNodes = ringVisualization?.keys.orEmpty()

    Scaffold(
        topBar = {
            HeaderBar(
                title = "Chi tiết tra cứu",
                subtitle = "Cùng dữ liệu · Hai thuật toán",
                showBack = true,
                backBgColor = TealContainer,
                backIconColor = TealPrimary,
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            AppBottomNavigation(currentTab = NavTab.COMPARE, onTabSelected = onTabSelected)
        },
        containerColor = AppBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Segmented Top Navigation Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(BlueContainer.copy(alpha = 0.5f))
                    .padding(4.dp)
            ) {
                Row {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CardSurface)
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Tra cứu Key", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSwitchToServerLookup() }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Tra cứu Server", fontSize = 14.sp, color = TextSecondary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Card: Select Key & Perform Lookup Action
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Chọn key cần tra cứu", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = currentKeyItem?.let { "${it.id} · ${it.value}" } ?: "Không có key trong hệ thống",
                                onValueChange = {},
                                readOnly = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedBorderColor = CardBorder,
                                    focusedBorderColor = BluePrimary
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = keysList.isNotEmpty()) { dropdownExpanded = true }
                            )

                            DropdownMenu(
                                expanded = dropdownExpanded,
                                onDismissRequest = { dropdownExpanded = false }
                            ) {
                                LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                                    items(keysList, key = { it.id }) { key ->
                                        DropdownMenuItem(
                                            text = { Text("${key.id} · ${key.value}") },
                                            onClick = {
                                                selectedKeyId = key.id
                                                dropdownExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                currentKeyItem?.let { key ->
                                    traditionalLookup = onLookupTraditional(key.id)
                                    consistentLookup = onLookupConsistent(key.id)
                                    lookedUpKeyId = key.id
                                    hasAttemptedLookup = true
                                }
                            },
                            enabled = currentKeyItem != null,
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
                            modifier = Modifier.height(52.dp)
                        ) {
                            Text("Tra cứu", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // STATE A: No Keys Available
            if (currentKeyItem == null) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Chưa có Key nào trong hệ thống.",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Vui lòng thêm Key tại màn hình Traditional/Consistent Hashing hoặc So sánh.",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
            // STATE B: Key Selected, Waiting for User to click "Tra cứu"
            else if (!hasAttemptedLookup || lookedUpKeyId != currentKeyItem.id) {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Search, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Đã chọn Key: ${currentKeyItem.id} · ${currentKeyItem.value}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Nhấn nút 'Tra cứu' ở trên để thực thi thuật toán băm và xem chi tiết phân phối.",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Default Hash Ring Canvas (without walk path highlight)
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Vòng băm Hash Ring",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        val vnEnabled = snapshot?.virtualNodesEnabled ?: false
                        val vnCount = snapshot?.virtualNodesPerServer ?: 1
                        Text(
                            text = if (vnEnabled) "Virtual Nodes: Đang bật ($vnCount node/server · ${snapshot?.consistentRingNodes?.size ?: 0} vị trí)"
                                   else "Virtual Nodes: Đã tắt (1 vị trí vật lý/server · ${snapshot?.consistentRingNodes?.size ?: 0} vị trí)",
                            fontSize = 12.sp,
                            color = TextSecondary,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        HashRingCanvas(
                            size = 260.dp,
                            showVirtualNodes = vnEnabled,
                            showKeys = true,
                            servers = serverNodes,
                            virtualNodes = virtualNodes,
                            keys = keyNodes
                        )
                    }
                }
            }
            // STATE C: Lookup Performed for Current Key
            else {
                val keyId = currentKeyItem.id
                val trad = traditionalLookup
                val cons = consistentLookup

                // Top Result Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(BlueContainer.copy(alpha = 0.5f))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            val displayHash = trad?.hashValue ?: cons?.hashValue ?: HashFunction.hash(keyId)
                            Text("Key: $keyId (${currentKeyItem.value})", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("hash($keyId) = $displayHash (0x${HashFunction.hashHex(keyId)})", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = BluePrimary)
                        }
                        Text("$totalServers server", fontSize = 12.sp, color = TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Section 1: Traditional Hashing Result
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Traditional Hashing (Modulo N)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
                        Spacer(modifier = Modifier.height(8.dp))

                        if (trad != null) {
                            Text(
                                text = "${trad.hashValue} % ${trad.serverCount} = ${trad.serverIndex} → Server ${trad.serverId} (${trad.serverName})",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Lấy phần dư phép chia băm ID key ($keyId) cho tổng số $totalServers Server.",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                            Text(
                                text = "Chỉ số ${trad.serverIndex} ứng với Server ${trad.serverId} (${trad.serverName}).",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AlertRedContainer)
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "Không thể tra cứu Key $keyId bằng thuật toán Traditional Hashing.",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AlertRed
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Section 2: Consistent Hashing Result & Ring Walk Visualizer
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Consistent Hashing (Hash Ring)", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TealPrimary, modifier = Modifier.align(Alignment.Start))
                        Spacer(modifier = Modifier.height(4.dp))

                        val vnEnabled = snapshot?.virtualNodesEnabled ?: false
                        val vnCount = if (vnEnabled) snapshot?.virtualNodesPerServer ?: 1 else 1
                        Text(
                            text = if (vnEnabled) "Virtual Nodes: Đang bật ($vnCount node/server · ${snapshot?.consistentRingNodes?.size ?: 0} vị trí)"
                                   else "Virtual Nodes: Đã tắt (1 vị trí vật lý/server · ${snapshot?.consistentRingNodes?.size ?: 0} vị trí)",
                            fontSize = 12.sp,
                            color = TextSecondary,
                            modifier = Modifier.align(Alignment.Start)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        if (cons != null) {
                            val keyStartPercent = HashFunction.toRingPercent(cons.hashValue)
                            val targetEndPercent = HashFunction.toRingPercent(cons.virtualNode.position)
                            val serverColor = snapshot?.servers?.find { it.id == cons.serverId }?.color ?: TealPrimary

                            HashRingCanvas(
                                size = 280.dp,
                                showVirtualNodes = vnEnabled,
                                showKeys = true,
                                highlightKeyText = "$keyId → ${cons.virtualNode.nodeName}",
                                highlightWalk = Pair(keyStartPercent, targetEndPercent),
                                highlightColor = serverColor,
                                servers = serverNodes,
                                virtualNodes = virtualNodes,
                                keys = keyNodes
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "↺ Băm $keyId = ${cons.hashValue} → theo chiều kim đồng hồ gặp Node ${cons.virtualNode.nodeName} (${cons.serverName})",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TealPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Vị trí Node đích trên ring: ${cons.virtualNode.position} (vùng 0..99: $targetEndPercent%).",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AlertRedContainer)
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = "Không thể tra cứu Key $keyId bằng thuật toán Consistent Hashing.",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AlertRed
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Summary Notice Card
                if (cons != null || trad != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(TealContainer)
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("KẾT QUẢ TRA CỨU MÁY CHỦ PHỤ TRÁCH", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TealPrimary)
                                Spacer(modifier = Modifier.height(2.dp))
                                val targetText = cons?.let { "${it.serverName} (${it.serverId})" } ?: trad?.let { "${it.serverName} (${it.serverId})" } ?: ""
                                Text(targetText, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TealDark)
                            }
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(28.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Traditional: ${trad?.serverId ?: "Lỗi"} · Consistent: ${cons?.serverId ?: "Lỗi"} (${cons?.virtualNode?.nodeName ?: ""})",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun KeyLookupScreenPreview() {
    ConsistentHashingTheme {
        KeyLookupScreen()
    }
}
