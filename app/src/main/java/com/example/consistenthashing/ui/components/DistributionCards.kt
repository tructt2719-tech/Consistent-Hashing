package com.example.consistenthashing.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.consistenthashing.ui.model.KeyInfo
import com.example.consistenthashing.ui.model.ServerInfo
import com.example.consistenthashing.ui.theme.CardBorder
import com.example.consistenthashing.ui.theme.CardSurface
import com.example.consistenthashing.ui.theme.TextPrimary
import com.example.consistenthashing.ui.theme.TextSecondary

/** Shared, presentation-only server distribution list for both algorithms. */
@Composable
fun ServerDistributionCard(
    servers: List<ServerInfo>,
    keys: List<KeyInfo>,
    keyServerId: (KeyInfo) -> String,
    distribution: Map<String, Int>,
    accentColor: Color
) {
    val keyIdsByServer = remember(keys, keyServerId) {
        keys.groupBy(keyServerId).mapValues { (_, serverKeys) ->
            serverKeys.joinToString(", ") { it.id }
        }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Phân phối sau cập nhật", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Spacer(modifier = Modifier.heightIn(min = 8.dp, max = 12.dp))

            if (servers.isEmpty()) {
                Text("Chưa có server.", fontSize = 13.sp, color = TextSecondary)
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(servers, key = { it.id }) { server ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 5.dp)
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(server.color)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = server.id,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = server.color,
                                modifier = Modifier.width(48.dp)
                            )
                            Text(
                                text = keyIdsByServer[server.id]?.takeIf(String::isNotEmpty) ?: "không có key",
                                fontSize = 13.sp,
                                color = TextSecondary,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${distribution[server.id] ?: 0} key",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                                textAlign = TextAlign.End,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Shared card frame and virtualized rows for the algorithm-specific distribution tables. */
@Composable
fun <T> DistributionTableCard(
    totalKeys: Int,
    description: String,
    headerColor: Color,
    rows: List<T>,
    rowKey: (T) -> Any,
    header: @Composable () -> Unit,
    row: @Composable (T) -> Unit
) {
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
                Text("Bảng phân phối", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text("$totalKeys key", fontSize = 12.sp, color = TextSecondary)
            }
            Text(description, fontSize = 12.sp, color = TextSecondary)
            Spacer(modifier = Modifier.heightIn(min = 8.dp, max = 12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(headerColor)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                header()
            }
            Spacer(modifier = Modifier.heightIn(min = 4.dp, max = 6.dp))

            if (rows.isEmpty()) {
                Text("Chưa có key.", fontSize = 13.sp, color = TextSecondary, modifier = Modifier.padding(vertical = 12.dp))
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 520.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(rows, key = rowKey) { item -> row(item) }
                }
            }
        }
    }
}
