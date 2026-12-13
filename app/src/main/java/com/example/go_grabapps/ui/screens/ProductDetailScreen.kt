package com.example.go_grabapps.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.go_grabapps.navigation.ScreenRoutes
import com.example.go_grabapps.ui.components.*
import com.example.go_grabapps.ui.theme.*
import com.example.go_grabapps.viewmodel.CartViewModel

@Composable
fun ProductDetailScreen(
    viewModel: CartViewModel,
    onNavigate: (String) -> Unit,
    onBackClick: () -> Unit,
    onOpenToppings: () -> Unit
) {
    val drink by viewModel.selectedDrink.collectAsState()
    val selectedSize by viewModel.selectedSize.collectAsState()
    val selectedSugar by viewModel.selectedSugar.collectAsState()
    val selectedIce by viewModel.selectedIce.collectAsState()
    val selectedToppings by viewModel.selectedToppings.collectAsState()
    val quantity by viewModel.detailQuantity.collectAsState()
    val cartCount = viewModel.itemCount

    val itemToppingsCost = selectedToppings.sumOf { it.price }
    val calculatedTotal = viewModel.calculatedDetailTotalPrice

    if (drink == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = PrimaryTeal)
        }
        return
    }

    val currentDrink = drink!!

    Scaffold(
        bottomBar = {
            // Sticky Bottom Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardSurface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(BorderColor)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.ScreenPaddingHorizontal, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Calculated Total",
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                        PriceText(price = calculatedTotal, fontSize = 22)
                    }

                    Box(
                        modifier = Modifier
                            .width(180.dp)
                            .height(48.dp)
                            .clip(ButtonShape)
                            .background(PrimaryDark)
                            .clickable {
                                viewModel.addCurrentDetailToCart()
                                onNavigate(ScreenRoutes.Cart.route)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Add to Cart",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = CardSurface
                        )
                    }
                }
            }
        },
        containerColor = CreamBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            // Top Hero Image Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            ) {
                Image(
                    painter = painterResource(id = currentDrink.imageResId),
                    contentDescription = currentDrink.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Overlay Top Buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(CardSurface.copy(alpha = 0.9f))
                            .clickable(onClick = onBackClick),
                        contentAlignment = Alignment.Center
                    ) {
                        BiIcon(name = "arrow-left", size = 20.dp, tint = TextPrimary)
                    }

                    CartBadgeIcon(
                        count = cartCount,
                        onClick = { onNavigate(ScreenRoutes.Cart.route) }
                    )
                }

                // Top-Right Salmon Pill Badge "Amira's Favorite"
                Box(
                    modifier = Modifier
                        .padding(16.dp)
                        .align(Alignment.TopEnd)
                        .offset(y = 48.dp)
                        .clip(PillShape)
                        .background(AccentSalmon)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Amira's Favorite",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = CardSurface
                    )
                }
            }

            // Body Content on Cream
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.ScreenPaddingHorizontal, vertical = 16.dp)
            ) {
                // Name
                Text(
                    text = currentDrink.name,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Description
                Text(
                    text = currentDrink.description,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = TextSecondary,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Starting price
                PriceText(price = currentDrink.basePrice, fontSize = 18)

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = BorderColor)
                Spacer(modifier = Modifier.height(16.dp))

                // 1. Select Size
                Text(
                    text = "Select Size",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PillChip(
                        text = "Regular",
                        isSelected = selectedSize == "Regular",
                        onClick = { viewModel.setDetailSize("Regular") }
                    )
                    PillChip(
                        text = "Large (+Rp4.000)",
                        isSelected = selectedSize == "Large",
                        onClick = { viewModel.setDetailSize("Large") }
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 2. Sugar Sweetness
                Text(
                    text = "Sugar Sweetness",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("Less (50%)", "Normal (100%)", "Extra").forEach { sug ->
                        PillChip(
                            text = sug,
                            isSelected = selectedSugar == sug,
                            onClick = { viewModel.setDetailSugar(sug) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 3. Ice Level
                Text(
                    text = "Ice Level",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("Less Ice", "Regular Ice", "No Ice").forEach { ice ->
                        PillChip(
                            text = ice,
                            isSelected = selectedIce == ice,
                            onClick = { viewModel.setDetailIce(ice) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // 4. Extra Toppings Row Card
                val toppingCount = selectedToppings.size
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CardShape)
                        .background(CardSurface)
                        .border(1.dp, BorderColor, CardShape)
                        .clickable(onClick = onOpenToppings)
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Extra Toppings",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (toppingCount > 0)
                                    "$toppingCount Selected (+Rp" + String.format("%,d", itemToppingsCost).replace(',', '.') + ")"
                                else "Customize with shots, syrup, or drizzle",
                                fontFamily = InterFontFamily,
                                fontSize = 13.sp,
                                color = if (toppingCount > 0) PrimaryTeal else TextSecondary
                            )
                        }

                        BiIcon(name = "chevron-right", size = 18.dp, tint = TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Quantity Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Quantity",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = TextPrimary
                    )

                    QuantityStepper(
                        quantity = quantity,
                        onDecrease = { viewModel.setDetailQuantity(quantity - 1) },
                        onIncrease = { viewModel.setDetailQuantity(quantity + 1) }
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun ProductDetailScreenPreview() {
    GoGrabTheme {
        ProductDetailScreen(
            viewModel = CartViewModel(),
            onNavigate = {},
            onBackClick = {},
            onOpenToppings = {}
        )
    }
}
