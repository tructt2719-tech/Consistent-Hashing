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
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.consistenthashing.ui.components.HashRingCanvas
import com.example.consistenthashing.ui.components.HeaderBar
import com.example.consistenthashing.ui.components.NavTab
import com.example.consistenthashing.ui.components.QuantityPicker
import com.example.consistenthashing.ui.components.toRingVisualization
import com.example.consistenthashing.ui.theme.AlertRed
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
import com.example.consistenthashing.ui.theme.WarningOrange
import com.example.consistenthashing.ui.theme.WarningOrangeContainer

@Composable
fun ComparisonScreen(
    snapshot: HashingSnapshot? = null,
    appliedMessage: String? = null,
    onBackClick: () -> Unit = {},
    onSetServerCount: (Int) -> Unit = {},
    onSetKeyCount: (Int) -> Unit = {},
    onApplyConfig: (Int, Int) -> Unit = { _, _ -> },
    onNavigateToKeyLookup: () -> Unit = {},
    onNavigateToServerLookup: () -> Unit = {},
    onTabSelected: (NavTab) -> Unit = {}
) {
    val totalServers = snapshot?.servers?.size ?: 0
    val totalKeys = snapshot?.totalKeys ?: 0
    val traditionalRehashing = snapshot?.traditionalRehashing
    val consistentRehashing = snapshot?.consistentRehashing
    val tradMoved = traditionalRehashing?.movedKeys ?: 0
    val consMoved = consistentRehashing?.movedKeys ?: 0
    val tradCompared = traditionalRehashing?.comparedKeyCount ?: 0
    val consCompared = consistentRehashing?.comparedKeyCount ?: 0
    val tradPct = traditionalRehashing?.movedPercentage?.toInt() ?: 0
    val consPct = consistentRehashing?.movedPercentage?.toInt() ?: 0

    var serverInput by remember(totalServers) { mutableStateOf(totalServers.toString()) }
    var keyInput by remember(totalKeys) { mutableStateOf(totalKeys.toString()) }
    var inputError by remember { mutableStateOf<String?>(null) }
    var isJustApplied by remember { mutableStateOf(false) }

    val currentServerVal = serverInput.toIntOrNull() ?: totalServers
    val currentKeyVal = keyInput.toIntOrNull() ?: totalKeys
    val isPendingChanges = currentServerVal != totalServers || currentKeyVal != totalKeys

    val keysList = snapshot?.keys ?: emptyList()
    val serverList = snapshot?.servers ?: emptyList()

    val ringVisualization = snapshot?.toRingVisualization()
    val serverNodes = ringVisualization?.physicalServers.orEmpty()
    val virtualNodes = ringVisualization?.virtualNodes.orEmpty()

    Scaffold(
        topBar = {
            HeaderBar(
                title = "So sánh thuật toán",
                subtitle = "Cùng dữ liệu · Hai cách phân phối",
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
            // Input Data Card with Adjustable Stepper Controls (Up/Down Arrows)
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Adjust",
                                tint = BluePrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Điều chỉnh số lượng Server & Key", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Server Count Stepper (Up/Down Arrow Buttons)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Số lượng Server (1–500)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                            Spacer(modifier = Modifier.height(4.dp))
                            QuantityPicker(
                                value = currentServerVal.coerceIn(1, 500),
                                onValueChange = {
                                    serverInput = it.toString()
                                    inputError = null
                                    isJustApplied = false
                                },
                                minValue = 1,
                                maxValue = 500
                            )
                        }

                        // Key Count Stepper (Up/Down Arrow Buttons)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Số lượng Key (0–10.000)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary)
                            Spacer(modifier = Modifier.height(4.dp))
                            QuantityPicker(
                                value = currentKeyVal.coerceIn(0, 10000),
                                onValueChange = {
                                    keyInput = it.toString()
                                    inputError = null
                                    isJustApplied = false
                                },
                                minValue = 0,
                                maxValue = 10000
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            val sVal = serverInput.toIntOrNull()
                            val kVal = keyInput.toIntOrNull()
                            if (sVal == null || sVal !in 1..500) {
                                inputError = "Số lượng server phải từ 1 đến 500."
                            } else if (kVal == null || kVal !in 0..10000) {
                                inputError = "Số lượng key phải từ 0 đến 10.000."
                            } else {
                                inputError = null
                                onApplyConfig(sVal, kVal)
                                isJustApplied = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(44.dp),
                        shape = RoundedCornerShape(22.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                    ) {
                        Text("Áp dụng cấu hình số lượng", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }

                    // Configuration Feedback & Status Badges
                    if (inputError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFFFEE2E2))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(inputError!!, fontSize = 12.sp, color = AlertRed, fontWeight = FontWeight.Bold)
                        }
                    } else if (isPendingChanges) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(WarningOrangeContainer)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = WarningOrange, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Có thay đổi chưa áp dụng (Đang dùng: $totalServers server, $totalKeys key)",
                                    fontSize = 12.sp,
                                    color = WarningOrange,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else if (isJustApplied || appliedMessage != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(TealContainer)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Đã áp dụng cấu hình ($totalServers server, $totalKeys key)",
                                    fontSize = 12.sp,
                                    color = TealDark,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Compact Data Table Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Key", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary, modifier = Modifier.weight(1f))
                        Text("Value", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary, modifier = Modifier.weight(1.5f))
                        Text("Hash", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary, modifier = Modifier.weight(1f))
                        Text("T", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = BluePrimary, modifier = Modifier.weight(0.8f))
                        Text("C", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TealPrimary, modifier = Modifier.weight(0.8f))
                    }

                    LazyColumn(modifier = Modifier.heightIn(max = 260.dp)) {
                        items(keysList, key = { it.id }) { keyItem ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(keyItem.id, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.weight(1f))
                                Text(keyItem.value, fontSize = 13.sp, color = TextPrimary, modifier = Modifier.weight(1.5f))
                                Text("${keyItem.hashValue}", fontSize = 13.sp, color = TextSecondary, modifier = Modifier.weight(1f))
                                Text(keyItem.traditionalServer, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BluePrimary, modifier = Modifier.weight(0.8f))
                                Text(keyItem.consistentServer, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TealPrimary, modifier = Modifier.weight(0.8f))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("T: Traditional · C: Consistent · Cùng dữ liệu đầu vào", fontSize = 11.sp, color = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Side-by-Side Algorithm Comparison Cards
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Left Card: Traditional
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Traditional Hashing", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BluePrimary)

                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(BlueContainer)
                                .padding(8.dp)
                        ) {
                            Column {
                                Text("hash(key) % N", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
                                Text("N = $totalServers server", fontSize = 10.sp, color = TextSecondary)
                                Text("Tính lại cho mọi key", fontSize = 10.sp, color = TextSecondary)
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Key / server phân phối", fontSize = 11.sp, color = TextSecondary)
                        Spacer(modifier = Modifier.height(8.dp))

                        val maxTrad = (serverList.maxOfOrNull { snapshot?.traditionalDistribution?.get(it.id) ?: 1 } ?: 4).coerceAtLeast(1)
                        LazyColumn(modifier = Modifier.heightIn(max = 220.dp)) {
                            items(serverList, key = { it.id }) { s ->
                                val count = snapshot?.traditionalDistribution?.get(s.id) ?: 0
                                MiniBar(s.id, count, maxTrad, s.color)
                            }
                        }
                    }
                }

                // Right Card: Consistent
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Consistent Hashing", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TealPrimary)

                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(68.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            HashRingCanvas(size = 64.dp, isCompact = true, showVirtualNodes = snapshot?.virtualNodesEnabled ?: false, showKeys = false, servers = serverNodes, virtualNodes = virtualNodes)
                        }

                        Text("${snapshot?.virtualNodesPerServer ?: 2} vị trí / server", fontSize = 10.sp, color = TextSecondary, modifier = Modifier.align(Alignment.CenterHorizontally))

                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Key / server phân phối", fontSize = 11.sp, color = TextSecondary)
                        Spacer(modifier = Modifier.height(8.dp))

                        val maxCons = (serverList.maxOfOrNull { snapshot?.consistentDistribution?.get(it.id) ?: 1 } ?: 4).coerceAtLeast(1)
                        LazyColumn(modifier = Modifier.heightIn(max = 220.dp)) {
                            items(serverList, key = { it.id }) { s ->
                                val count = snapshot?.consistentDistribution?.get(s.id) ?: 0
                                MiniBar(s.id, count, maxCons, s.color)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Comparison Summary Table Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(BlueContainer.copy(alpha = 0.4f))
                            .padding(8.dp)
                    ) {
                        Text("Chỉ số so sánh", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextSecondary, modifier = Modifier.weight(1.5f))
                        Text("Traditional", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = BluePrimary, modifier = Modifier.weight(1f))
                        Text("Consistent", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TealPrimary, modifier = Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    val tradMax = serverList.maxOfOrNull { snapshot?.traditionalDistribution?.get(it.id) ?: 0 } ?: 0
                    val tradMin = serverList.minOfOrNull { snapshot?.traditionalDistribution?.get(it.id) ?: 0 } ?: 0
                    val consMax = serverList.maxOfOrNull { snapshot?.consistentDistribution?.get(it.id) ?: 0 } ?: 0
                    val consMin = serverList.minOfOrNull { snapshot?.consistentDistribution?.get(it.id) ?: 0 } ?: 0

                    CompRow("Key di chuyển", "$tradMoved / $tradCompared key chung", "$consMoved / $consCompared key chung", WarningOrange, TealPrimary)
                    CompRow("Tỷ lệ di chuyển", "$tradPct%", "$consPct%", WarningOrange, TealPrimary)
                    CompRow("Độ lệch max–min", "${tradMax - tradMin} key", "${consMax - consMin} key", TextPrimary, TextPrimary)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Light Green Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(TealContainer)
                    .padding(16.dp)
            ) {
                Column {
                    val comparisonSummary = when {
                        consMoved < tradMoved -> "Consistent di chuyển ít key hơn Traditional."
                        consMoved > tradMoved -> "Consistent di chuyển nhiều key hơn Traditional."
                        else -> "Hai thuật toán có cùng số key di chuyển trong lần so sánh này."
                    }
                    Text("$consMoved/$consCompared key chung di chuyển với Consistent", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TealDark)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(comparisonSummary, fontSize = 13.sp, color = TealDark)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Two Bottom Action Pill Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onNavigateToKeyLookup,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BlueContainer, contentColor = BluePrimary)
                ) {
                    Text("Tra cứu Key", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }

                Button(
                    onClick = onNavigateToServerLookup,
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BlueContainer, contentColor = BluePrimary)
                ) {
                    Text("Tra cứu Server", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
private fun MiniBar(label: String, count: Int, maxCount: Int, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color, modifier = Modifier.width(14.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Box(
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(CardBorder)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(count.toFloat() / maxCount)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(color)
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text("$count", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun CompRow(label: String, tradVal: String, consVal: String, tradColor: Color, consColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 13.sp, color = TextSecondary, modifier = Modifier.weight(1.5f))
        Text(tradVal, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = tradColor, modifier = Modifier.weight(1f))
        Text(consVal, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = consColor, modifier = Modifier.weight(1f))
    }
}

@Preview(showBackground = true)
@Composable
fun ComparisonScreenPreview() {
    ConsistentHashingTheme {
        ComparisonScreen()
    }
}
