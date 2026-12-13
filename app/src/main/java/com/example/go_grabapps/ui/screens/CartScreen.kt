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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.go_grabapps.R
import com.example.go_grabapps.model.CartItem
import com.example.go_grabapps.navigation.ScreenRoutes
import com.example.go_grabapps.ui.components.*
import com.example.go_grabapps.ui.theme.*
import com.example.go_grabapps.viewmodel.CartViewModel

@Composable
fun CartScreen(
    viewModel: CartViewModel,
    onNavigate: (String) -> Unit,
    onBackClick: () -> Unit
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val promoCode by viewModel.promoCode.collectAsState()

    // Dynamically recompute totals on every cartItems or promoCode change
    val itemCount = remember(cartItems) { cartItems.sumOf { it.quantity } }
    val subtotal = remember(cartItems) { cartItems.sumOf { it.totalPrice } }
    val discount = remember(subtotal, promoCode) {
        if (promoCode != null && subtotal > 0) (subtotal * 0.20).toLong() else 0L
    }
    val grandTotal = remember(subtotal, discount) {
        (subtotal - discount).coerceAtLeast(0L)
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "My Cart ($itemCount ${if (itemCount == 1) "item" else "items"})",
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            if (cartItems.isNotEmpty()) {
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
                                text = "Total Due",
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                            PriceText(price = grandTotal, fontSize = 22)
                        }

                        Box(
                            modifier = Modifier
                                .width(190.dp)
                                .height(48.dp)
                                .clip(ButtonShape)
                                .background(PrimaryDark)
                                .clickable { onNavigate(ScreenRoutes.Pickup.route) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Continue to Pickup",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = CardSurface
                            )
                        }
                    }
                }
            }
        },
        containerColor = CreamBackground
    ) { innerPadding ->
        if (cartItems.isEmpty()) {
            // Empty State
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(BorderColor.copy(alpha = 0.5f))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_empty_cart),
                            contentDescription = "Empty Cart",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Your cart is empty",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Looks like you haven't added any delicious drinks yet.",
                        fontFamily = InterFontFamily,
                        fontSize = 14.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Box(
                        modifier = Modifier
                            .width(180.dp)
                            .height(44.dp)
                            .clip(ButtonShape)
                            .background(PrimaryDark)
                            .clickable { onNavigate(ScreenRoutes.Menu.route) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Browse Menu",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = CardSurface
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Dimens.ScreenPaddingHorizontal, vertical = 12.dp)
            ) {
                // Cart Items List
                cartItems.forEach { item ->
                    CartItemCard(
                        cartItem = item,
                        onQuantityDecrease = { viewModel.updateQuantity(item.cartItemId, item.quantity - 1) },
                        onQuantityIncrease = { viewModel.updateQuantity(item.cartItemId, item.quantity + 1) },
                        onRemoveClick = { viewModel.removeCartItem(item.cartItemId) }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Promo Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CardShape)
                        .background(CardSurface)
                        .border(1.dp, BorderColor, CardShape)
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            BiIcon(name = "tag-fill", size = 18.dp, tint = PrimaryTeal)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Promo: AMIRA20 (20% Student Discount Applied)",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = PrimaryTeal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        BiIcon(name = "check-circle-fill", size = 18.dp, tint = SuccessGreen)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Order Summary Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CardShape)
                        .background(CardSurface)
                        .border(1.dp, BorderColor, CardShape)
                        .padding(16.dp)
                ) {
                    Column {
                        Text(
                            text = "Order Summary",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = TextPrimary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Each item line
                        cartItems.forEach { item ->
                            val linePriceStr = "Rp" + String.format("%,d", item.totalPrice).replace(',', '.')
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${item.drink.name} (${item.quantity}x)",
                                    fontFamily = InterFontFamily,
                                    fontSize = 13.sp,
                                    color = TextSecondary
                                )
                                Text(
                                    text = linePriceStr,
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp,
                                    color = TextPrimary
                                )
                            }
                        }

                        // Subtotal before discount
                        val subtotalStr = "Rp" + String.format("%,d", subtotal).replace(',', '.')
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Items Subtotal",
                                fontFamily = InterFontFamily,
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                            Text(
                                text = subtotalStr,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                color = TextPrimary
                            )
                        }

                        if (discount > 0) {
                            val discountStr = "-Rp" + String.format("%,d", discount).replace(',', '.')
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Student Discount (20%)",
                                    fontFamily = InterFontFamily,
                                    fontSize = 13.sp,
                                    color = PrimaryTeal
                                )
                                Text(
                                    text = discountStr,
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = PrimaryTeal
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = BorderColor)
                        Spacer(modifier = Modifier.height(10.dp))

                        // Total Due line
                        val grandTotalStr = "Rp" + String.format("%,d", grandTotal).replace(',', '.')
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Total Due",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = TextPrimary
                            )
                            Text(
                                text = grandTotalStr,
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = TextPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun CartItemCard(
    cartItem: CartItem,
    onQuantityDecrease: () -> Unit,
    onQuantityIncrease: () -> Unit,
    onRemoveClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(CardSurface)
            .border(1.dp, BorderColor, CardShape)
            .padding(Dimens.CardInnerPadding)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Photo thumbnail left
                ProductImage(
                    imageResId = cartItem.drink.imageResId,
                    contentDescription = cartItem.drink.name,
                    size = 64.dp,
                    shape = ProductImageShape
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = cartItem.drink.name,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    // Options line
                    Text(
                        text = cartItem.optionsDescription,
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )

                    // Add-ons line in Teal
                    Text(
                        text = cartItem.toppingsDescription,
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = PrimaryTeal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Remove X button top-right
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onRemoveClick),
                    contentAlignment = Alignment.Center
                ) {
                    BiIcon(name = "x-lg", size = 16.dp, tint = TextSecondary)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Bottom Row: Price left, Stepper right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PriceText(price = cartItem.totalPrice, fontSize = 16)

                QuantityStepper(
                    quantity = cartItem.quantity,
                    onDecrease = onQuantityDecrease,
                    onIncrease = onQuantityIncrease
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun CartScreenPreview() {
    GoGrabTheme {
        CartScreen(
            viewModel = CartViewModel(),
            onNavigate = {},
            onBackClick = {}
        )
    }
}
