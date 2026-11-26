package com.example.consistenthashing.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.consistenthashing.data.HashingSnapshot
import com.example.consistenthashing.data.RehashingSnapshot
import com.example.consistenthashing.ui.components.AppBottomNavigation
import com.example.consistenthashing.ui.components.HeaderBar
import com.example.consistenthashing.ui.components.NavTab
import com.example.consistenthashing.ui.theme.*
import com.example.consistenthashing.ui.viewmodel.HashingAlgorithm

@Composable
fun RehashingScreen(
    snapshot: HashingSnapshot? = null,
    selectedAlgorithm: HashingAlgorithm = HashingAlgorithm.TRADITIONAL,
    onSelectAlgorithm: (HashingAlgorithm) -> Unit = {},
    onBackClick: () -> Unit = {},
    onTabSelected: (NavTab) -> Unit = {}
) {
    val result = when (selectedAlgorithm) {
        HashingAlgorithm.TRADITIONAL -> snapshot?.traditionalRehashing ?: RehashingSnapshot()
        HashingAlgorithm.CONSISTENT -> snapshot?.consistentRehashing ?: RehashingSnapshot()
    }
    val algorithmName = if (selectedAlgorithm == HashingAlgorithm.TRADITIONAL) "Traditional Hashing" else "Consistent Hashing"
    val serverIds = (result.previousServerNames.keys + result.currentServerNames.keys).distinct()
    val keyIds = (result.previousMapping.keys + result.currentMapping.keys).distinct()
    val maxCount = (result.previousServerCounts.values + result.currentServerCounts.values).maxOrNull()?.coerceAtLeast(1) ?: 1
    val movedPercent = result.movedPercentage.toInt()

    Scaffold(
        topBar = { HeaderBar(title = "Rehashing results", subtitle = algorithmName, showBack = true, onBackClick = onBackClick) },
        bottomBar = { AppBottomNavigation(currentTab = NavTab.HOME, onTabSelected = onTabSelected) },
        containerColor = AppBackground
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AlgorithmTab("Traditional Hashing", selectedAlgorithm == HashingAlgorithm.TRADITIONAL, Modifier.weight(1f)) { onSelectAlgorithm(HashingAlgorithm.TRADITIONAL) }
                AlgorithmTab("Consistent Hashing", selectedAlgorithm == HashingAlgorithm.CONSISTENT, Modifier.weight(1f)) { onSelectAlgorithm(HashingAlgorithm.CONSISTENT) }
            }
            Spacer(Modifier.height(12.dp))
            Card(colors = CardDefaults.cardColors(containerColor = if (result.hasChanges) TealContainer else BlueContainer), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(if (result.hasChanges) "Latest change | $algorithmName" else "No changes to report", fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(Modifier.height(4.dp))
                    Text("Server: ${result.previousServerCount} -> ${result.currentServerCount} | Keys: ${result.previousKeyCount} -> ${result.currentKeyCount}", color = TextSecondary, fontSize = 13.sp)
                    if (selectedAlgorithm == HashingAlgorithm.CONSISTENT) {
                        Text("Virtual Nodes: ${snapshot?.virtualNodesPerServer ?: 0}/server | ${if (snapshot?.virtualNodesEnabled == true) "enabled" else "disabled"}", color = TextSecondary, fontSize = 12.sp)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Stat("${result.currentKeyCount}", "Total keys", BluePrimary, BlueContainer, Modifier.weight(1f))
                Stat("${result.unchangedKeys}", "Unchanged", TealPrimary, TealContainer, Modifier.weight(1f))
                Stat("${result.movedKeys} ($movedPercent%)", "Moved", WarningOrange, WarningOrangeContainer, Modifier.weight(1f))
            }
            Text("Comparing ${result.comparedKeyCount} keys present in both states.", Modifier.padding(top = 8.dp), color = TextSecondary, fontSize = 12.sp)
            Spacer(Modifier.height(16.dp))
            Card(colors = CardDefaults.cardColors(containerColor = CardSurface), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Keys per server | before / after", fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(Modifier.height(12.dp))
                    if (serverIds.isEmpty()) Text("No server data.", color = TextSecondary)
                    LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                    items(serverIds, key = { it }) { id ->
                        val name = result.currentServerNames[id] ?: result.previousServerNames[id] ?: id
                        GroupedBar(name, result.previousServerCounts[id] ?: 0, result.currentServerCounts[id] ?: 0, maxCount)
                    } }
                }
            }
            Spacer(Modifier.height(16.dp))
            Card(colors = CardDefaults.cardColors(containerColor = CardSurface), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Key details", fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth().background(BlueContainer).padding(8.dp)) {
                        Text("Key / name", Modifier.weight(1.2f), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Text("Previous server", Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Text("Current server", Modifier.weight(1f), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Text("Status", Modifier.weight(0.9f), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                    if (keyIds.isEmpty()) Text("No keys to compare.", Modifier.padding(top = 8.dp), color = TextSecondary)
                    LazyColumn(modifier = Modifier.heightIn(max = 520.dp)) {
                    items(keyIds, key = { it }) { keyId ->
                        val oldServer = result.previousMapping[keyId]
                        val newServer = result.currentMapping[keyId]
                        val status = when {
                            oldServer == null -> "Added"
                            newServer == null -> "Removed"
                            oldServer != newServer -> "Moved"
                            else -> "Unchanged"
                        }
                        val oldName = oldServer?.let { result.previousServerNames[it] ?: it } ?: "?"
                        val newName = newServer?.let { result.currentServerNames[it] ?: it } ?: "?"
                        val keyName = result.currentKeyNames[keyId] ?: result.previousKeyNames[keyId] ?: ""
                        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(8.dp)).background(if (status == "Moved") WarningOrangeContainer else Color.Transparent).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("$keyId\n$keyName", Modifier.weight(1.2f), fontSize = 11.sp, color = TextPrimary)
                            Text(oldName, Modifier.weight(1f), fontSize = 11.sp, color = TextSecondary)
                            Text(newName, Modifier.weight(1f), fontSize = 11.sp, color = TextSecondary)
                            Text(status, Modifier.weight(0.9f), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (status == "Moved") WarningOrange else TealPrimary)
                        }
                    } }
                }
            }
        }
    }
}

@Composable
private fun AlgorithmTab(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Row(modifier.clip(RoundedCornerShape(12.dp)).background(if (selected) CardSurface else BlueContainer).clickable(onClick = onClick).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
        if (selected) Icon(Icons.Default.Check, null, tint = BluePrimary, modifier = Modifier.size(14.dp))
        Text(label, Modifier.padding(start = 4.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextPrimary)
    }
}

@Composable
private fun Stat(value: String, label: String, color: Color, bg: Color, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(14.dp)).background(bg).padding(12.dp)) {
        Text(value, color = color, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Text(label, color = TextSecondary, fontSize = 11.sp)
    }
}

@Composable
private fun GroupedBar(label: String, before: Int, after: Int, maxCount: Int) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.width(110.dp), fontSize = 11.sp, color = TextSecondary)
        Text("$before", Modifier.width(28.dp), fontSize = 11.sp, color = TextSecondary)
        Box(Modifier.weight(1f).height(10.dp).clip(RoundedCornerShape(6.dp)).background(CardBorder)) {
            Box(Modifier.fillMaxWidth(before.toFloat() / maxCount).fillMaxHeight().background(BluePrimary))
        }
        Spacer(Modifier.width(8.dp))
        Text("$after", Modifier.width(28.dp), fontSize = 11.sp, color = TealPrimary)
        Box(Modifier.weight(1f).height(10.dp).clip(RoundedCornerShape(6.dp)).background(CardBorder)) {
            Box(Modifier.fillMaxWidth(after.toFloat() / maxCount).fillMaxHeight().background(TealPrimary))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RehashingScreenPreview() { ConsistentHashingTheme { RehashingScreen() } }
