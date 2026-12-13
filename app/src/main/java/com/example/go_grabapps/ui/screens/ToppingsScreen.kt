package com.example.go_grabapps.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.go_grabapps.data.MockData
import com.example.go_grabapps.model.Topping
import com.example.go_grabapps.ui.components.BiIcon
import com.example.go_grabapps.ui.components.PriceText
import com.example.go_grabapps.ui.theme.*
import com.example.go_grabapps.viewmodel.CartViewModel

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@Composable
fun ToppingsContent(
    viewModel: CartViewModel,
    onApply: () -> Unit
) {
    val currentSelected by viewModel.selectedToppings.collectAsState()
    val allToppings = MockData.toppings

    var selectedList by remember(currentSelected) {
        mutableStateOf(currentSelected.map { it.id }.toSet())
    }

    val totalToppingPrice = allToppings.filter { selectedList.contains(it.id) }.sumOf { it.price }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PrimaryDark)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        // Header
        Text(
            text = "Extra Toppings",
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = CardSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Multiple toppings can be added to your drink",
            fontFamily = InterFontFamily,
            fontSize = 13.sp,
            color = CreamBackground
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Checkbox Rows
        allToppings.forEach { topping ->
            val isChecked = selectedList.contains(topping.id)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clip(CardShape)
                    .background(if (isChecked) PrimaryTeal else PrimaryDark)
                    .border(
                        1.dp,
                        if (isChecked) PrimaryTeal else BorderColor.copy(alpha = 0.3f),
                        CardShape
                    )
                    .clickable {
                        selectedList = if (isChecked) {
                            selectedList - topping.id
                        } else {
                            selectedList + topping.id
                        }
                    }
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Custom Checkbox
                        BiIcon(
                            name = if (isChecked) "check-square-fill" else "square",
                            size = 20.dp,
                            tint = if (isChecked) CardSurface else TanText
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = topping.name,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = CardSurface
                        )
                    }

                    val linePriceStr = "Rp" + String.format("%,d", topping.price).replace(',', '.')
                    Text(
                        text = "+$linePriceStr",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = CardSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Sticky Apply Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.ButtonHeight)
                .clip(ButtonShape)
                .background(PrimaryTeal)
                .clickable {
                    val newToppings = allToppings.filter { selectedList.contains(it.id) }
                    viewModel.applyToppingsSelection(newToppings)
                    onApply()
                },
            contentAlignment = Alignment.Center
        ) {
            val priceStr = "Rp" + String.format("%,d", totalToppingPrice).replace(',', '.')
            Text(
                text = if (totalToppingPrice > 0) "Apply Toppings (+$priceStr)" else "Apply Toppings",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = CardSurface
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}
