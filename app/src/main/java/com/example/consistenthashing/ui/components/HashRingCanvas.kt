package com.example.consistenthashing.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.consistenthashing.ui.theme.CardBorder
import com.example.consistenthashing.ui.theme.TealPrimary

data class RingNode(
    val label: String,
    val position: Int, // 0..99
    val color: Color,
    val isVirtual: Boolean = false
)

data class RingKey(
    val label: String,
    val position: Int,
    val color: Color = Color(0xFFD97706)
)

@Composable
fun HashRingCanvas(
    modifier: Modifier = Modifier,
    size: Dp = 280.dp,
    showVirtualNodes: Boolean = true,
    showKeys: Boolean = true,
    isCompact: Boolean = false,
    highlightKeyText: String? = null,
    highlightWalk: Pair<Int, Int>? = null,
    highlightColor: Color = TealPrimary,
    servers: List<RingNode> = emptyList(),
    virtualNodes: List<RingNode> = emptyList(),
    keys: List<RingKey> = emptyList()
) {
    val textMeasurer = rememberTextMeasurer()

    val effectiveServers = servers
    val effectiveVirtuals = if (showVirtualNodes) virtualNodes else emptyList()
    val effectiveKeys = if (showKeys) keys else emptyList()

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = this.center
            val ringRadius = size.toPx() * if (isCompact) 0.38f else 0.34f
            val strokeWidth = if (isCompact) 3f else 4f

            // 1. Base grey ring
            drawCircle(
                color = CardBorder,
                radius = ringRadius,
                center = center,
                style = Stroke(width = strokeWidth)
            )

            fun posToAngle(pos: Int): Double {
                return (pos / 100.0) * 360.0 - 90.0
            }

            fun posToOffset(pos: Int, radiusOffset: Float = 0f): Offset {
                val rad = Math.toRadians(posToAngle(pos))
                val r = ringRadius + radiusOffset
                return Offset(
                    center.x + r * Math.cos(rad).toFloat(),
                    center.y + r * Math.sin(rad).toFloat()
                )
            }

            // 2. Color Arcs for partitions
            val nodesByDisplayPosition = (effectiveServers + effectiveVirtuals)
                .groupBy { it.position }
                .toSortedMap()
            val allNodesSorted = nodesByDisplayPosition.map { (position, collisions) ->
                collisions.first().copy(
                    label = if (collisions.size == 1) collisions.first().label else "${collisions.first().label} +${collisions.size - 1}"
                )
            }
            if (allNodesSorted.isNotEmpty()) {
                for (i in allNodesSorted.indices) {
                    val curr = allNodesSorted[i]
                    val prev = if (i == 0) allNodesSorted.last() else allNodesSorted[i - 1]

                    val startAngle = posToAngle(prev.position).toFloat()
                    var endAngle = posToAngle(curr.position).toFloat()
                    if (endAngle < startAngle) {
                        endAngle += 360f
                    }
                    val sweep = endAngle - startAngle

                    drawArc(
                        color = curr.color,
                        startAngle = startAngle,
                        sweepAngle = sweep,
                        useCenter = false,
                        topLeft = Offset(center.x - ringRadius, center.y - ringRadius),
                        size = Size(ringRadius * 2, ringRadius * 2),
                        style = Stroke(width = strokeWidth * 1.5f, cap = StrokeCap.Round)
                    )
                }
            }

            // Highlight walk path if specified
            if (highlightWalk != null) {
                val (startPos, endPos) = highlightWalk
                val startAngle = posToAngle(startPos).toFloat()
                var endAngle = posToAngle(endPos).toFloat()
                if (endAngle < startAngle) endAngle += 360f
                val sweep = endAngle - startAngle

                drawArc(
                    color = highlightColor,
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(center.x - ringRadius, center.y - ringRadius),
                    size = Size(ringRadius * 2, ringRadius * 2),
                    style = Stroke(width = strokeWidth * 2.5f, cap = StrokeCap.Round)
                )
            }

            // 3. Draw Keys
            val keysByDisplayPosition = effectiveKeys.groupBy { it.position }
            keysByDisplayPosition.forEach { (position, keysAtPosition) ->
                val key = keysAtPosition.first()
                val point = posToOffset(position)
                val dotRadius = if (isCompact) 3f else 4f
                drawCircle(
                    color = key.color,
                    radius = dotRadius,
                    center = point
                )

                if (!isCompact) {
                    val label = if (keysAtPosition.size == 1) key.label else "${keysAtPosition.size} keys"
                    val labelOffset = posToOffset(position, -16.dp.toPx())
                    val textLayout = textMeasurer.measure(
                        text = label,
                        style = TextStyle(fontSize = 9.sp, color = Color(0xFF64748B), fontWeight = FontWeight.SemiBold)
                    )
                    drawText(
                        textLayoutResult = textLayout,
                        topLeft = Offset(labelOffset.x - textLayout.size.width / 2, labelOffset.y - textLayout.size.height / 2)
                    )
                }
            }

            // 4. Draw Server Nodes & Virtual Nodes
            allNodesSorted.forEach { node ->
                val point = posToOffset(node.position)
                if (node.isVirtual) {
                    val rectSize = if (isCompact) 8f else 12f
                    val path = Path().apply {
                        addRect(
                            Rect(
                                point.x - rectSize / 2,
                                point.y - rectSize / 2,
                                point.x + rectSize / 2,
                                point.y + rectSize / 2
                            )
                        )
                    }
                    drawPath(
                        path = path,
                        color = node.color,
                        style = Stroke(width = 2.dp.toPx())
                    )
                } else {
                    val nodeRadius = if (isCompact) 5f else 7f
                    drawCircle(
                        color = node.color,
                        radius = nodeRadius,
                        center = point
                    )
                }

                if (!isCompact) {
                    val textOffset = posToOffset(node.position, 18.dp.toPx())
                    val textLayout = textMeasurer.measure(
                        text = node.label,
                        style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = node.color)
                    )
                    drawText(
                        textLayoutResult = textLayout,
                        topLeft = Offset(textOffset.x - textLayout.size.width / 2, textOffset.y - textLayout.size.height / 2)
                    )
                }
            }

            // 5. Center Text & Clockwise Arrow
            val centerTitle = "Hash Ring"
            val titleLayout = textMeasurer.measure(
                text = centerTitle,
                style = TextStyle(
                    fontSize = if (isCompact) 11.sp else 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
            )
            drawText(
                textLayoutResult = titleLayout,
                topLeft = Offset(center.x - titleLayout.size.width / 2, center.y - (if (isCompact) 12 else 20).dp.toPx())
            )

            if (!isCompact) {
                val subText = highlightKeyText ?: "0–99"
                val subLayout = textMeasurer.measure(
                    text = subText,
                    style = TextStyle(fontSize = 12.sp, color = if (highlightKeyText != null) TealPrimary else Color(0xFF64748B), fontWeight = FontWeight.SemiBold)
                )
                drawText(
                    textLayoutResult = subLayout,
                    topLeft = Offset(center.x - subLayout.size.width / 2, center.y + 2.dp.toPx())
                )

                val arrowText = "↺"
                val arrowLayout = textMeasurer.measure(
                    text = arrowText,
                    style = TextStyle(fontSize = 18.sp, color = TealPrimary, fontWeight = FontWeight.Bold)
                )
                drawText(
                    textLayoutResult = arrowLayout,
                    topLeft = Offset(center.x - arrowLayout.size.width / 2, center.y + 20.dp.toPx())
                )
            }
        }
    }
}
