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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.consistenthashing.data.HashingSnapshot
import com.example.consistenthashing.ui.components.AppBottomNavigation
import com.example.consistenthashing.ui.components.HeaderBar
import com.example.consistenthashing.ui.components.NavTab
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
fun ServerLookupScreen(
    snapshot: HashingSnapshot? = null,
    onBackClick: () -> Unit = {},
    onSwitchToKeyLookup: () -> Unit = {},
    onTabSelected: (NavTab) -> Unit = {}
) {
    val serversList = snapshot?.servers ?: emptyList()
    val keysList = snapshot?.keys ?: emptyList()
    val serverIds = remember(serversList) { serversList.map { it.id } }

    var selectedServerId by remember {
        mutableStateOf(serversList.firstOrNull()?.id.orEmpty())
    }
    var lookupServerId by remember { mutableStateOf(selectedServerId) }
    LaunchedEffect(serverIds) {
        if (selectedServerId !in serverIds) selectedServerId = serverIds.firstOrNull().orEmpty()
        if (lookupServerId !in serverIds) lookupServerId = serverIds.firstOrNull().orEmpty()
    }

    val tradKeys = keysList.filter { it.traditionalServer == lookupServerId }
    val consKeys = keysList.filter { it.consistentServer == lookupServerId }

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
            // Segmented Top Tab Bar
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
                            .clickable { onSwitchToKeyLookup() }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Tra cứu Key", fontSize = 14.sp, color = TextSecondary)
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CardSurface)
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Tra cứu Server", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Card: Select Server
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Chọn server cần tra cứu", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(modifier = Modifier.height(12.dp))

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(serversList, key = { it.id }) { s ->
                            val isSelected = s.id == selectedServerId
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isSelected) BlueContainer else BlueContainer.copy(0.3f))
                                    .clickable { selectedServerId = s.id }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isSelected) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    Text(
                                        s.id,
                                        fontSize = 15.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) BluePrimary else TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${serversList.size} server · kết quả theo lựa chọn", fontSize = 12.sp, color = TextSecondary)

                        Button(
                            onClick = { lookupServerId = selectedServerId },
                            enabled = selectedServerId in serverIds,
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                        ) {
                            Text("Tra cứu Server", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Result Header Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(BlueContainer.copy(alpha = 0.5f))
                    .padding(16.dp)
            ) {
                Column {
                    Text("Server $lookupServerId · ${keysList.size} key đầu vào chung", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("Hash 0–99 · Consistent: ${snapshot?.virtualNodesPerServer ?: 2} vị trí / server", fontSize = 12.sp, color = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Section 1: Traditional Hashing Card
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
                        Text("Traditional Hashing", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
                        Text("${tradKeys.size} key", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = BluePrimary)
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("hash(key.id) % ${serversList.size} → Server $lookupServerId", fontSize = 12.sp, color = TextSecondary)

                    Spacer(modifier = Modifier.height(12.dp))

                    // Table Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(BlueContainer.copy(0.4f))
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Text("Key", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary, modifier = Modifier.weight(1f))
                        Text("Value", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary, modifier = Modifier.weight(2f))
                        Text("Hash", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary, modifier = Modifier.weight(1f))
                    }

                    if (tradKeys.isEmpty()) {
                        Text("Không có key được phân phối.", fontSize = 12.sp, color = TextSecondary, modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp))
                    } else {
                        LazyColumn(modifier = Modifier.heightIn(max = 260.dp)) {
                        items(tradKeys, key = { it.id }) { keyItem ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(keyItem.id, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.weight(1f))
                                Text(keyItem.value, fontSize = 13.sp, color = TextPrimary, modifier = Modifier.weight(2f))
                                Text("${keyItem.hashValue}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = BluePrimary, modifier = Modifier.weight(1f))
                            }
                        } }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Section 2: Consistent Hashing Card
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
                        Text("Consistent Hashing", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TealPrimary)
                        Text("${consKeys.size} key", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TealPrimary)
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Tìm server đầu tiên theo chiều kim đồng hồ → Server $selectedServerId", fontSize = 12.sp, color = TextSecondary)

                    Spacer(modifier = Modifier.height(12.dp))

                    // Table Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(TealContainer)
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Text("Key", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary, modifier = Modifier.weight(1f))
                        Text("Value", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary, modifier = Modifier.weight(2f))
                        Text("Hash", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextSecondary, modifier = Modifier.weight(1f))
                    }

                    if (consKeys.isEmpty()) {
                        Text("Không có key được phân phối.", fontSize = 12.sp, color = TextSecondary, modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp))
                    } else {
                        LazyColumn(modifier = Modifier.heightIn(max = 260.dp)) {
                        items(consKeys, key = { it.id }) { keyItem ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp, horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(keyItem.id, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary, modifier = Modifier.weight(1f))
                                Text(keyItem.value, fontSize = 13.sp, color = TextPrimary, modifier = Modifier.weight(2f))
                                Text("${keyItem.hashValue}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TealPrimary, modifier = Modifier.weight(1f))
                            }
                        } }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Light Green Notice Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(TealContainer)
                    .padding(16.dp)
            ) {
                Column {
                    Text("Cùng server, danh sách key khác nhau", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TealDark)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("Traditional chọn theo phần dư; Consistent chọn vị trí đầu tiên theo chiều kim đồng hồ.", fontSize = 13.sp, color = TealDark)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ServerLookupScreenPreview() {
    ConsistentHashingTheme {
        ServerLookupScreen()
    }
}
