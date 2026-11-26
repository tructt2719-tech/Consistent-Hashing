package com.example.consistenthashing.ui.components

import androidx.compose.ui.graphics.Color
import com.example.consistenthashing.algorithm.HashFunction
import com.example.consistenthashing.data.HashingSnapshot
import com.example.consistenthashing.ui.theme.TextSecondary

data class RingVisualization(
    val physicalServers: List<RingNode>,
    val virtualNodes: List<RingNode>,
    val keys: List<RingKey>
)

/** Projects the repository's actual ring snapshot onto the compact 0..99 drawing scale. */
fun HashingSnapshot.toRingVisualization(): RingVisualization {
    val serverColors = servers.associate { it.id to it.color }
    val nodes = consistentRingNodes.map { node ->
        RingNode(
            label = "${node.nodeName} · ${HashFunction.toRingPercent(node.position)}",
            position = HashFunction.toRingPercent(node.position),
            color = serverColors[node.serverId] ?: TextSecondary,
            isVirtual = node.isVirtual
        )
    }
    return RingVisualization(
        physicalServers = nodes.filterNot { it.isVirtual },
        virtualNodes = nodes.filter { it.isVirtual },
        keys = keys.map { RingKey(label = it.id, position = it.ringPosition) }
    )
}
