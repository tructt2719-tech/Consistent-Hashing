package com.example.consistenthashing.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.consistenthashing.ui.theme.AlertRed
import com.example.consistenthashing.ui.theme.AlertRedContainer
import com.example.consistenthashing.ui.theme.BlueContainer
import com.example.consistenthashing.ui.theme.BluePrimary
import com.example.consistenthashing.ui.theme.CardBorder
import com.example.consistenthashing.ui.theme.CardSurface
import com.example.consistenthashing.ui.theme.TextPrimary
import com.example.consistenthashing.ui.theme.TextSecondary

enum class DialogActionType {
    ADD_SERVER,
    REMOVE_SERVER,
    ADD_KEY,
    REMOVE_KEY
}

@Composable
fun QuantityActionDialog(
    actionType: DialogActionType,
    currentCount: Int,
    existingServers: List<com.example.consistenthashing.ui.model.ServerInfo> = emptyList(),
    existingKeys: List<com.example.consistenthashing.ui.model.KeyInfo> = emptyList(),
    nextId: String = "S001",
    onDismiss: () -> Unit,
    onConfirmNames: (List<String>) -> Boolean = { false },
    onConfirmCount: (Int) -> Boolean = { false }
) {
    var selectedQuantity by remember { mutableIntStateOf(1) }
    val nameList = remember { mutableStateListOf<String>() }
    var validationError by remember { mutableStateOf<String?>(null) }
    val idPrefix = nextId.dropLastWhile { it.isDigit() }
    val idDigits = nextId.takeLastWhile { it.isDigit() }
    fun previewId(offset: Int): String = idPrefix + ((idDigits.toIntOrNull() ?: 0) + offset).toString().padStart(idDigits.length, '0')

    val isAdd = actionType == DialogActionType.ADD_SERVER || actionType == DialogActionType.ADD_KEY

    LaunchedEffect(selectedQuantity, actionType, nextId) {
        if (isAdd) {
            val prefix = if (actionType == DialogActionType.ADD_SERVER) "Server mới " else "Key mới "
            while (nameList.size < selectedQuantity) {
                nameList.add("$prefix${previewId(nameList.size)}")
            }
            while (nameList.size > selectedQuantity) {
                nameList.removeAt(nameList.lastIndex)
            }
        }
    }

    val title = when (actionType) {
        DialogActionType.ADD_SERVER -> "Thêm Server"
        DialogActionType.REMOVE_SERVER -> "Xóa Server"
        DialogActionType.ADD_KEY -> "Thêm Key"
        DialogActionType.REMOVE_KEY -> "Xóa Key"
    }

    val currentLabel = when (actionType) {
        DialogActionType.ADD_SERVER, DialogActionType.REMOVE_SERVER -> "Server hiện tại: $currentCount"
        DialogActionType.ADD_KEY, DialogActionType.REMOVE_KEY -> "Tổng số Key hiện tại: $currentCount"
    }

    val pickerLabel = when (actionType) {
        DialogActionType.ADD_SERVER -> "Số lượng Server muốn thêm:"
        DialogActionType.REMOVE_SERVER -> "Số lượng Server muốn xóa:"
        DialogActionType.ADD_KEY -> "Số lượng Key muốn thêm:"
        DialogActionType.REMOVE_KEY -> "Số lượng Key muốn xóa:"
    }

    val minValue = 1
    val maxValue = when (actionType) {
        DialogActionType.ADD_SERVER -> (500 - currentCount).coerceAtLeast(1)
        DialogActionType.REMOVE_SERVER -> (currentCount - 1).coerceAtLeast(1)
        DialogActionType.ADD_KEY -> (10000 - currentCount).coerceAtLeast(1)
        DialogActionType.REMOVE_KEY -> currentCount.coerceAtLeast(1)
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val isRemove = !isAdd
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(if (isRemove) AlertRedContainer else BlueContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isRemove) Icons.Outlined.Delete else Icons.Outlined.AddCircle,
                        contentDescription = null,
                        tint = if (isRemove) AlertRed else BluePrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = title,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = currentLabel,
                    fontSize = 14.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = pickerLabel,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    QuantityPicker(
                        value = selectedQuantity.coerceIn(minValue, maxValue),
                        onValueChange = { selectedQuantity = it },
                        minValue = minValue,
                        maxValue = maxValue
                    )
                }

                if (isAdd) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Nhập tên cho các phần tử mới:",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 180.dp)
                    ) {
                        itemsIndexed(nameList) { index, name ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = previewId(index),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextSecondary,
                                    modifier = Modifier.width(36.dp)
                                )
                                OutlinedTextField(
                                    value = name,
                                    onValueChange = { newName ->
                                        if (index < nameList.size) {
                                            nameList[index] = newName
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        unfocusedBorderColor = CardBorder,
                                        focusedBorderColor = BluePrimary
                                    ),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(12.dp))
                    val previewItems = if (actionType == DialogActionType.REMOVE_SERVER) {
                        existingServers.takeLast(selectedQuantity).map { "${it.id} - ${it.name}" }
                    } else {
                        existingKeys.takeLast(selectedQuantity).map { "${it.id} - ${it.value}" }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(AlertRedContainer.copy(alpha = 0.5f))
                            .padding(12.dp)
                    ) {
                        Column {
                            Text(
                                text = "Sẽ xóa ${previewItems.size} phần tử gần nhất · còn lại ${currentCount - selectedQuantity}:",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = AlertRed
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = previewItems.joinToString(", "),
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }

                validationError?.let { Text(it, color = AlertRed, fontSize = 12.sp) }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BlueContainer,
                            contentColor = BluePrimary
                        )
                    ) {
                        Text(
                            text = "Hủy",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Button(
                        onClick = {
                            if (isAdd) {
                                val values = nameList.map { it.trim() }
                                val existing = if (actionType == DialogActionType.ADD_SERVER) existingServers.map { it.name.trim().lowercase() } else existingKeys.map { it.value.trim().lowercase() }
                                validationError = when {
                                    values.any(String::isEmpty) -> "Tên không được để trống."
                                    values.distinctBy { it.lowercase() }.size != values.size || values.any { it.lowercase() in existing } -> "Tên không được trùng."
                                    actionType == DialogActionType.ADD_SERVER && currentCount + values.size > 500 -> "Tối đa 500 server."
                                    actionType == DialogActionType.ADD_KEY && currentCount + values.size > 10000 -> "Tối đa 10.000 key."
                                    else -> null
                                }
                                if (validationError == null && !onConfirmNames(values)) {
                                    validationError = "Không thể thêm dữ liệu. Kiểm tra lại tên và giới hạn."
                                }
                            } else {
                                validationError = if (actionType == DialogActionType.REMOVE_SERVER && currentCount - selectedQuantity < 1) "Phải giữ lại ít nhất một server." else null
                                if (validationError == null && !onConfirmCount(selectedQuantity)) {
                                    validationError = "Không thể xóa số lượng đã chọn. Kiểm tra lại dữ liệu hiện tại."
                                }
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isRemove) AlertRed else BluePrimary,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Xác nhận",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
