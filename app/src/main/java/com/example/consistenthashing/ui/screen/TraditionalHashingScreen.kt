package com.example.consistenthashing.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.consistenthashing.data.HashingRepository
import com.example.consistenthashing.data.HashingSnapshot
import com.example.consistenthashing.ui.components.AppBottomNavigation
import com.example.consistenthashing.ui.components.DistributionTableCard
import com.example.consistenthashing.ui.components.HeaderBar
import com.example.consistenthashing.ui.components.NavTab
import com.example.consistenthashing.ui.components.ServerDistributionCard
import com.example.consistenthashing.ui.components.SimulationAdjustmentPanel
import com.example.consistenthashing.ui.theme.AppBackground
import com.example.consistenthashing.ui.theme.BlueContainer
import com.example.consistenthashing.ui.theme.BluePrimary
import com.example.consistenthashing.ui.theme.TealContainer
import com.example.consistenthashing.ui.theme.TealPrimary
import com.example.consistenthashing.ui.theme.TextPrimary
import com.example.consistenthashing.ui.theme.TextSecondary
import com.example.consistenthashing.ui.theme.WarningOrange
import com.example.consistenthashing.ui.theme.WarningOrangeContainer

@Composable
fun TraditionalHashingScreen(
    snapshot: HashingSnapshot? = null,
    onBackClick: () -> Unit = {},
    onAddServersWithNames: (List<String>) -> Boolean = { false },
    onRemoveServers: (Int) -> Boolean = { false },
    onAddKeysWithValues: (List<String>) -> Boolean = { false },
    onRemoveKeys: (Int) -> Boolean = { false },
    onNavigateToRehashing: () -> Unit = {},
    onTabSelected: (NavTab) -> Unit = {}
) {
    val data = snapshot ?: remember { HashingRepository().getSnapshot() }
    val totalServers = data.servers.size
    val totalKeys = data.keys.size
    val movedKeys = data.traditionalRehashing.movedKeys
    val movedPct = data.traditionalRehashing.movedPercentage.toInt()
    val serverNames = remember(data.servers) { data.servers.associate { it.id to it.name } }

    Scaffold(
        topBar = {
            HeaderBar(
                title = "Traditional Hashing",
                subtitle = "Mô phỏng phân phối theo modulo",
                showBack = true,
                onBackClick = onBackClick
            )
        },
        bottomBar = { AppBottomNavigation(currentTab = NavTab.HOME, onTabSelected = onTabSelected) },
        containerColor = AppBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text(
                text = "TRADITIONAL HASHING (MODULO)",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = BluePrimary
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatBox(String.format("%02d", totalServers), "server", modifier = Modifier.weight(1f))
                StatBox(String.format("%02d", totalKeys), "tổng số key", modifier = Modifier.weight(1f))
                StatBox("$movedPct%", "key di chuyển", modifier = Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(BlueContainer)
                    .padding(16.dp)
            ) {
                Column {
                    Text("QUY TẮC PHÂN PHỐI", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("serverIndex = hash(key.id) % N", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("N = $totalServers • Chỉ số 0–${totalServers - 1} tương ứng vị trí server", fontSize = 13.sp, color = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = WarningOrangeContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = WarningOrange, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "$movedKeys moved | ${data.traditionalRehashing.unchangedKeys} unchanged",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarningOrange
                        )
                        Text(
                            text = "So sánh các key còn tồn tại trước và sau thay đổi (N: $totalServers).",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            SimulationAdjustmentPanel(
                snapshot = data,
                nextServerId = data.nextServerId,
                nextKeyId = data.nextKeyId,
                consistent = false,
                isHashRingDirty = false,
                onAddServers = onAddServersWithNames,
                onRemoveServers = onRemoveServers,
                onAddKeys = onAddKeysWithValues,
                onRemoveKeys = onRemoveKeys,
                onPrimaryAction = onNavigateToRehashing,
                onConfigureVirtualNodes = null
            )

            Spacer(modifier = Modifier.height(16.dp))

            ServerDistributionCard(
                servers = data.servers,
                keys = data.keys,
                keyServerId = { it.traditionalServer },
                distribution = data.traditionalDistribution,
                accentColor = BluePrimary
            )

            Spacer(modifier = Modifier.height(16.dp))

            DistributionTableCard(
                totalKeys = totalKeys,
                description = "Traditional Hashing · Modulo N",
                headerColor = BlueContainer,
                rows = data.keys,
                rowKey = { it.id },
                header = {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        TableCell("Key / name", 1.35f, header = true)
                        TableCell("Hash(key)", 1.05f, header = true)
                        TableCell("Hash % N", 1.65f, header = true)
                        TableCell("Server", 1.15f, header = true)
                    }
                },
                row = { key ->
                    val serverId = key.traditionalServer
                    val serverName = serverNames[serverId].orEmpty()
                    val isMoved = key.movedInTraditional

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isMoved) WarningOrangeContainer else TealContainer)
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TableCell("${key.id}\n${key.value}", 1.35f, bold = true)
                        TableCell(key.hashValue.toString(), 1.05f)
                        TableCell(
                            "${key.hashValue} % ${key.traditionalServerCount} = ${key.traditionalServerIndex}",
                            1.65f
                        )
                        TableCell("$serverId\n$serverName", 1.15f, bold = true, color = if (isMoved) WarningOrange else TealPrimary)
                    }
                }
            )
        }
    }
}

@Composable
private fun RowScope.TableCell(
    text: String,
    weight: Float,
    header: Boolean = false,
    bold: Boolean = false,
    color: androidx.compose.ui.graphics.Color = if (header) TextSecondary else TextPrimary
) {
    Text(
        text = text,
        fontSize = if (header) 10.sp else 11.sp,
        fontWeight = if (header || bold) FontWeight.Bold else FontWeight.Normal,
        color = color,
        maxLines = if (header) 2 else Int.MAX_VALUE,
        overflow = if (header) TextOverflow.Ellipsis else TextOverflow.Clip,
        modifier = Modifier.weight(weight)
    )
}

@Composable
private fun StatBox(value: String, label: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier.clip(RoundedCornerShape(16.dp)).background(BlueContainer).padding(12.dp)) {
        Column {
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(label, fontSize = 11.sp, color = TextSecondary)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TraditionalHashingScreenPreview() {
    com.example.consistenthashing.ui.theme.ConsistentHashingTheme {
        TraditionalHashingScreen()
    }
}
