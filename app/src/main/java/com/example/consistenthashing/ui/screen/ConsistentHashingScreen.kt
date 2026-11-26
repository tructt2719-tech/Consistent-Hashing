package com.example.consistenthashing.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.consistenthashing.data.HashingSnapshot
import com.example.consistenthashing.ui.components.AppBottomNavigation
import com.example.consistenthashing.ui.components.DistributionTableCard
import com.example.consistenthashing.ui.components.ServerDistributionCard
import com.example.consistenthashing.ui.components.HashRingCanvas
import com.example.consistenthashing.ui.components.HeaderBar
import com.example.consistenthashing.ui.components.NavTab
import com.example.consistenthashing.ui.components.SimulationAdjustmentPanel
import com.example.consistenthashing.ui.components.toRingVisualization
import com.example.consistenthashing.ui.theme.AppBackground
import com.example.consistenthashing.ui.theme.CardBorder
import com.example.consistenthashing.ui.theme.CardSurface
import com.example.consistenthashing.ui.theme.ConsistentHashingTheme
import com.example.consistenthashing.ui.theme.TealContainer
import com.example.consistenthashing.ui.theme.TealDark
import com.example.consistenthashing.ui.theme.TealPrimary
import com.example.consistenthashing.ui.theme.TextPrimary
import com.example.consistenthashing.ui.theme.TextSecondary
import com.example.consistenthashing.ui.theme.WarningOrange
import com.example.consistenthashing.ui.theme.WarningOrangeContainer

@Composable
private fun TealStatBox(value: String, label: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(TealContainer)
            .padding(12.dp)
    ) {
        Column {
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TealPrimary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(label, fontSize = 11.sp, color = TextSecondary)
        }
    }
}

@Composable
fun ConsistentHashingScreen(
    snapshot: HashingSnapshot? = null,
    isHashRingDirty: Boolean = true,
    onBackClick: () -> Unit = {},
    onAddServersWithNames: (List<String>) -> Boolean = { false },
    onRemoveServers: (Int) -> Boolean = { false },
    onAddKeysWithValues: (List<String>) -> Boolean = { false },
    onRemoveKeys: (Int) -> Boolean = { false },
    onUpdateHashRing: () -> Unit = {},
    onNavigateToVirtualNodes: () -> Unit = {},
    onNavigateToRehashing: () -> Unit = {},
    onTabSelected: (NavTab) -> Unit = {}
) {
    val totalServers = snapshot?.servers?.size ?: 4
    val totalKeys = snapshot?.keys?.size ?: 8
    val ringPositions = snapshot?.consistentRingNodes?.size ?: 8
    val vnEnabled = snapshot?.virtualNodesEnabled ?: true


    val ringVisualization = snapshot?.toRingVisualization()
    val serverNodes = ringVisualization?.physicalServers.orEmpty()
    val virtualNodes = ringVisualization?.virtualNodes.orEmpty()
    val keyNodes = ringVisualization?.keys.orEmpty()

    Scaffold(
        topBar = {
            HeaderBar(
                title = "Consistent Hashing",
                subtitle = "Mô phỏng phân phối trên Hash Ring",
                showBack = true,
                backBgColor = TealContainer,
                backIconColor = TealPrimary,
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            AppBottomNavigation(currentTab = NavTab.HOME, onTabSelected = onTabSelected)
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
            // Top Badge
            Text(
                text = "CONSISTENT HASHING (HASH RING)",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TealPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 3 Stat Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TealStatBox(String.format("%02d", totalServers), "server", modifier = Modifier.weight(1f))
                TealStatBox(String.format("%02d", totalKeys), "tổng số key", modifier = Modifier.weight(1f))
                TealStatBox(String.format("%02d", ringPositions), "vị trí trên ring", modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Hash Ring Main Card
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Vòng băm hiện tại", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(TealContainer)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("$ringPositions vị trí", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TealPrimary)
                        }
                    }

                    Text(
                        text = if (vnEnabled) "Virtual Nodes bật · ${snapshot?.virtualNodesPerServer ?: 2} vị trí / server" else "Virtual Nodes tắt · 1 vị trí / server",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Dynamic Hash Ring Canvas
                    HashRingCanvas(
                        size = 280.dp,
                        showVirtualNodes = vnEnabled,
                        showKeys = true,
                        servers = serverNodes,
                        virtualNodes = virtualNodes,
                        keys = keyNodes
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Ring Legend
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("● Server", fontSize = 12.sp, color = TextSecondary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("□ Virtual Node", fontSize = 12.sp, color = TextSecondary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("• Key", fontSize = 12.sp, color = TextSecondary)
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    val activeServers = snapshot?.servers ?: emptyList()
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(activeServers, key = { it.id }) { s ->
                            Text("● ${s.id}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = s.color)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "↺ Theo chiều kim đồng hồ → gặp server đầu tiên.",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TealPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Info Banner
            val movedCount = snapshot?.consistentRehashing?.movedKeys ?: 0
            val unchangedCount = snapshot?.consistentRehashing?.unchangedKeys ?: 0
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(TealContainer)
                    .padding(16.dp)
            ) {
                Column {
                    Text(
                        text = "Chỉ $movedCount/$totalKeys key di chuyển khi thay đổi",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TealDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("$unchangedCount keys unchanged", fontSize = 13.sp, color = TealDark)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Giảm thiểu tối đa việc phân phối lại dữ liệu.", fontSize = 12.sp, color = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            SimulationAdjustmentPanel(
                snapshot = snapshot ?: remember { com.example.consistenthashing.data.HashingRepository().getSnapshot() },
                nextServerId = snapshot?.nextServerId ?: "S001",
                nextKeyId = snapshot?.nextKeyId ?: "K001",
                consistent = true,
                isHashRingDirty = isHashRingDirty,
                onAddServers = onAddServersWithNames,
                onRemoveServers = onRemoveServers,
                onAddKeys = onAddKeysWithValues,
                onRemoveKeys = onRemoveKeys,
                onPrimaryAction = { onUpdateHashRing(); onNavigateToRehashing() },
                onConfigureVirtualNodes = onNavigateToVirtualNodes
            )

            Spacer(modifier = Modifier.height(16.dp))

            
            ServerDistributionCard(
                servers = snapshot?.servers.orEmpty(),
                keys = snapshot?.keys.orEmpty(),
                keyServerId = { it.consistentServer },
                distribution = snapshot?.consistentDistribution.orEmpty(),
                accentColor = TealPrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            val keysList = snapshot?.keys.orEmpty()
            val serverNames = remember(snapshot?.servers) { snapshot?.servers.orEmpty().associate { it.id to it.name } }
            DistributionTableCard(
                totalKeys = totalKeys,
                description = "Consistent Hashing · Hash Ring · Virtual Nodes ${if (vnEnabled) "bật" else "tắt"}",
                headerColor = TealContainer,
                rows = keysList,
                rowKey = { it.id },
                header = {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Key / name", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary, modifier = Modifier.weight(1.3f))
                        Text("Hash(key)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary, modifier = Modifier.weight(1f))
                        Text("Ring", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary, modifier = Modifier.weight(0.8f))
                        Text("Node", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary, modifier = Modifier.weight(1f))
                        Text("Server", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary, modifier = Modifier.weight(1f))
                    }
                },
                row = { keyItem ->
                    val isMoved = keyItem.movedInConsistent
                    val serverName = serverNames[keyItem.consistentServer].orEmpty()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isMoved) WarningOrangeContainer else TealContainer)
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${keyItem.id}\n${keyItem.value}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.weight(1.3f))
                        Text("${keyItem.hashValue}", fontSize = 11.sp, color = TextPrimary, modifier = Modifier.weight(1f))
                        Text("${keyItem.ringPosition}", fontSize = 11.sp, color = TextSecondary, modifier = Modifier.weight(0.8f))
                        Text(keyItem.consistentNode, fontSize = 10.sp, color = TextSecondary, modifier = Modifier.weight(1f))
                        Text("${keyItem.consistentServer}\n$serverName", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isMoved) WarningOrange else TealPrimary, modifier = Modifier.weight(1f))
                    }
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ConsistentHashingScreenPreview() {
    ConsistentHashingTheme {
        ConsistentHashingScreen()
    }
}
