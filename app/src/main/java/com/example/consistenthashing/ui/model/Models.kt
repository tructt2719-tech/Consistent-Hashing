package com.example.consistenthashing.ui.model

import androidx.compose.ui.graphics.Color
import com.example.consistenthashing.ui.theme.ServerAColor
import com.example.consistenthashing.ui.theme.ServerBColor
import com.example.consistenthashing.ui.theme.ServerCColor
import com.example.consistenthashing.ui.theme.ServerDColor

data class ServerInfo(
    val id: String,
    val name: String,
    val index: Int,
    val keyCount: Int,
    val color: Color,
    val isVirtual: Boolean = false,
    val hashPosition: Int = 0
)

data class KeyInfo(
    val id: String,
    val value: String,
    val hashValue: Long,
    val traditionalServer: String,
    val consistentServer: String,
    val consistentNode: String = "",
    val movedInTraditional: Boolean = false,
    val movedInConsistent: Boolean = false,
    val ringPosition: Int = hashValue.rem(100).toInt(),
    val traditionalServerIndex: Int = -1,
    val traditionalServerCount: Int = 0,
    val consistentNodePosition: Long = 0L
)

object MockData {
    val servers = listOf(
        ServerInfo("S001", "Server A", 0, 1, ServerAColor, hashPosition = 10),
        ServerInfo("S002", "Server B", 1, 1, ServerBColor, hashPosition = 35),
        ServerInfo("S003", "Server C", 2, 2, ServerCColor, hashPosition = 50),
        ServerInfo("S004", "Server D", 3, 4, ServerDColor, hashPosition = 25)
    )

    val keys = listOf(
        KeyInfo("K001", "Hà Nội", 12, "S001", "S004", movedInTraditional = false, movedInConsistent = true, ringPosition = 25),
        KeyInfo("K002", "Đà Nẵng", 27, "S004", "S002", movedInTraditional = true, movedInConsistent = false, ringPosition = 35),
        KeyInfo("K003", "Huế", 43, "S004", "S003", movedInTraditional = true, movedInConsistent = false, ringPosition = 50),
        KeyInfo("K004", "Cần Thơ", 58, "S003", "S001", movedInTraditional = true, movedInConsistent = false, ringPosition = 60),
        KeyInfo("K005", "Hải Phòng", 69, "S002", "S004", movedInTraditional = true, movedInConsistent = true, ringPosition = 70),
        KeyInfo("K006", "Nha Trang", 83, "S004", "S003", movedInTraditional = true, movedInConsistent = false, ringPosition = 95),
        KeyInfo("K007", "Đà Lạt", 91, "S004", "S003", movedInTraditional = true, movedInConsistent = false, ringPosition = 95),
        KeyInfo("K008", "Vũng Tàu", 98, "S003", "S001", movedInTraditional = false, movedInConsistent = false, ringPosition = 10)
    )
}
