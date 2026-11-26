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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.example.consistenthashing.ui.components.toRingVisualization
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
fun VirtualNodesScreen(
    snapshot: HashingSnapshot? = null,
    onBackClick: () -> Unit = {},
    onConfigureVirtualNodes: (enabled: Boolean, count: Int) -> Unit = { _, _ -> },
    onTabSelected: (NavTab) -> Unit = {}
) {
    var isEnabled by remember(snapshot?.virtualNodesEnabled) {
        mutableStateOf(snapshot?.virtualNodesEnabled ?: true)
    }
    var vnCount by remember(snapshot?.virtualNodesPerServer) {
        mutableStateOf((snapshot?.virtualNodesPerServer ?: 2).toString())
    }

    val totalServers = snapshot?.servers?.size ?: 4
    val countInt = vnCount.toIntOrNull() ?: 2
    val totalPositions = totalServers * (if (isEnabled) countInt else 1)
    val appliedVirtualNodesEnabled = snapshot?.virtualNodesEnabled ?: false
    val ringVisualization = snapshot?.toRingVisualization()

    Scaffold(
        topBar = {
            HeaderBar(
                title = "Cấu hình Virtual Nodes",
                subtitle = "Từ Consistent Hashing · $totalServers server",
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
            // Main Settings Card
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
                        Column {
                            Text("Virtual Nodes", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                if (isEnabled) "$countInt vị trí = 1 chính + ${countInt - 1} bản sao / server" else "Virtual Nodes đang tắt",
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }

                        Switch(
                            checked = isEnabled,
                            onCheckedChange = {
                                isEnabled = it
                                onConfigureVirtualNodes(it, countInt)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = TealPrimary
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Số Virtual Nodes / server", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = vnCount,
                        onValueChange = { value -> if (value.all(Char::isDigit) && value.length <= 2) vnCount = value },
                        trailingIcon = { Text("node / server", fontSize = 13.sp, color = TextSecondary, modifier = Modifier.padding(end = 12.dp)) },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = CardBorder,
                            focusedBorderColor = TealPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Quick Suggestion Pills
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Gợi ý", fontSize = 12.sp, color = TextSecondary)
                        listOf("10", "20").forEach { suggestion ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(BlueContainer.copy(alpha = 0.5f))
                                    .clickable {
                                        vnCount = suggestion
                                        onConfigureVirtualNodes(isEnabled, suggestion.toInt())
                                    }
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(suggestion, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Stat Summary Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(BlueContainer.copy(alpha = 0.5f))
                    .padding(16.dp)
            ) {
                Column {
                    Text(String.format("%02d vị trí", totalPositions), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("$totalServers server × ${if (isEnabled) countInt else 1} Virtual Nodes trên Hash Ring", fontSize = 12.sp, color = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Hash Ring Comparison Preview Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Hash Ring hiện tại", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(
                        if (appliedVirtualNodesEnabled) "${snapshot?.virtualNodesPerServer ?: 1} vị trí / server" else "Virtual Nodes đang tắt · 1 vị trí / server",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    HashRingCanvas(
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        size = 240.dp,
                        isCompact = false,
                        showVirtualNodes = appliedVirtualNodesEnabled,
                        showKeys = false,
                        servers = ringVisualization?.physicalServers.orEmpty(),
                        virtualNodes = ringVisualization?.virtualNodes.orEmpty()
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Light Green Notice Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(TealContainer)
                    .padding(16.dp)
            ) {
                Column {
                    Text("Khi tắt, mỗi server chỉ có 1 vị trí.", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TealDark)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("Tổng vị trí trên ring khi đó là $totalServers.", fontSize = 13.sp, color = TealDark)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Apply Button
            Button(
                onClick = { onConfigureVirtualNodes(isEnabled, countInt) },
                enabled = countInt in 1..20,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Áp dụng cấu hình", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun VirtualNodesScreenPreview() {
    ConsistentHashingTheme {
        VirtualNodesScreen()
    }
}
