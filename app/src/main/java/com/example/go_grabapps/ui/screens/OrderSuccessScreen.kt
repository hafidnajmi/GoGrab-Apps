package com.example.go_grabapps.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.go_grabapps.R
import com.example.go_grabapps.navigation.ScreenRoutes
import com.example.go_grabapps.ui.components.BiIcon
import com.example.go_grabapps.ui.components.PriceText
import com.example.go_grabapps.ui.theme.*
import com.example.go_grabapps.viewmodel.CartViewModel

@Composable
fun OrderSuccessScreen(
    viewModel: CartViewModel,
    onNavigate: (String) -> Unit
) {
    val user by viewModel.user.collectAsState()
    val lastOrder by viewModel.lastCompletedOrder.collectAsState()
    val outlet by viewModel.selectedOutlet.collectAsState()
    val pickupSlot by viewModel.pickupTimeSlot.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.clearCart()
    }

    val displayTotal = lastOrder?.totalAmount ?: 65600L
    val earnedPts = (displayTotal / 1000L).toInt()

    Scaffold(
        containerColor = CreamBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenPaddingHorizontal, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Large Teal Circle with checkmark
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(PrimaryTeal),
                contentAlignment = Alignment.Center
            ) {
                BiIcon(name = "check-lg", size = 36.dp, tint = CardSurface)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Order Confirmed!",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Your order has been sent to the barista.",
                fontFamily = InterFontFamily,
                fontSize = 14.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Points Pill
            Box(
                modifier = Modifier
                    .clip(PillShape)
                    .background(SalmonLight)
                    .border(1.dp, AccentSalmon.copy(alpha = 0.5f), PillShape)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Points (+$earnedPts pts) credited to ${user.name.split(" ").first()}'s account",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = PriceBrown
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // White Receipt Card with Brand Logo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CardShape)
                    .background(CardSurface)
                    .border(1.dp, BorderColor, CardShape)
                    .padding(20.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Official Brand Logo
                    Image(
                        painter = painterResource(id = R.drawable.ic_gograb_logo),
                        contentDescription = "Go-Grab Coffee Co. Logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .height(48.dp)
                            .padding(vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = BorderColor)
                    Spacer(modifier = Modifier.height(16.dp))

                    ReceiptRow("Order Number", lastOrder?.orderId ?: "#GG-20241120")
                    ReceiptRow("Customer", user.name)
                    ReceiptRow(
                        "Purchased Items",
                        "1x Iced Vanilla Latte, 2x Iced Americano"
                    )
                    ReceiptRow("Pickup Outlet", outlet.name)
                    ReceiptRow("Estimated Pickup", pickupSlot)

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = BorderColor)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Payment Total",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        )
                        PriceText(price = displayTotal, fontSize = 18)
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Action Buttons
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.ButtonHeight)
                    .clip(ButtonShape)
                    .background(PrimaryDark)
                    .clickable { onNavigate(ScreenRoutes.OngoingOrder.route) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Track My Order",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = CardSurface
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.ButtonHeight)
                    .clip(ButtonShape)
                    .background(CardSurface)
                    .border(1.dp, BorderColor, ButtonShape)
                    .clickable { onNavigate(ScreenRoutes.Home.route) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Back to Home",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun OrderSuccessScreenPreview() {
    GoGrabTheme {
        OrderSuccessScreen(
            viewModel = CartViewModel(),
            onNavigate = {}
        )
    }
}

@Composable
private fun ReceiptRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontSize = 13.sp,
            color = TextSecondary,
            modifier = Modifier.weight(0.4f)
        )
        Text(
            text = value,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = TextPrimary,
            modifier = Modifier.weight(0.6f),
            textAlign = TextAlign.End
        )
    }
}
