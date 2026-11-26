package com.example.consistenthashing.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.consistenthashing.ui.theme.BlueContainer
import com.example.consistenthashing.ui.theme.BluePrimary
import com.example.consistenthashing.ui.theme.CardBorder
import com.example.consistenthashing.ui.theme.CardSurface

@Composable
fun QuantityPicker(
    value: Int,
    onValueChange: (Int) -> Unit,
    minValue: Int = 1,
    maxValue: Int = 20,
    modifier: Modifier = Modifier
) {
    var textValue by remember(value) { mutableStateOf(value.toString()) }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = textValue,
            onValueChange = { newText ->
                if (newText.all { it.isDigit() } && newText.length <= 6) {
                    textValue = newText
                    val parsed = newText.toIntOrNull()
                    if (parsed != null && parsed in minValue..maxValue) {
                        onValueChange(parsed)
                    }
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = CardSurface,
                focusedContainerColor = CardSurface,
                unfocusedBorderColor = CardBorder,
                focusedBorderColor = BluePrimary
            ),
            singleLine = true,
            textStyle = TextStyle(
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            ),
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(6.dp))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            IconButton(
                onClick = {
                    if (value < maxValue) {
                        val next = value + 1
                        textValue = next.toString()
                        onValueChange(next)
                    }
                },
                enabled = value < maxValue,
                modifier = Modifier
                    .width(38.dp)
                    .height(26.dp)
                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                    .background(if (value < maxValue) BlueContainer else BlueContainer.copy(0.3f))
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowDropUp,
                    contentDescription = "Increase",
                    tint = if (value < maxValue) BluePrimary else BluePrimary.copy(0.4f)
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            IconButton(
                onClick = {
                    if (value > minValue) {
                        val next = value - 1
                        textValue = next.toString()
                        onValueChange(next)
                    }
                },
                enabled = value > minValue,
                modifier = Modifier
                    .width(38.dp)
                    .height(26.dp)
                    .clip(RoundedCornerShape(bottomStart = 8.dp, bottomEnd = 8.dp))
                    .background(if (value > minValue) BlueContainer else BlueContainer.copy(0.3f))
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Decrease",
                    tint = if (value > minValue) BluePrimary else BluePrimary.copy(0.4f)
                )
            }
        }
    }
}
