package com.example.go_grabapps.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.go_grabapps.navigation.ScreenRoutes
import com.example.go_grabapps.ui.components.AppTopBar
import com.example.go_grabapps.ui.components.BiIcon
import com.example.go_grabapps.ui.components.PriceText
import com.example.go_grabapps.ui.theme.*
import com.example.go_grabapps.viewmodel.CartViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PaymentScreen(
    viewModel: CartViewModel,
    onNavigate: (String) -> Unit,
    onBackClick: () -> Unit
) {
    val paymentMethods by viewModel.paymentMethods.collectAsState()
    val selectedPayment by viewModel.selectedPayment.collectAsState()
    val pickupDay by viewModel.pickupDay.collectAsState()
    val pickupTimeSlot by viewModel.pickupTimeSlot.collectAsState()
    val grandTotal = viewModel.grandTotal

    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Payment",
                onBackClick = onBackClick
            )
        },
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
                            text = "Total Due",
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                        PriceText(price = grandTotal, fontSize = 22)
                    }

                    Box(
                        modifier = Modifier
                            .width(160.dp)
                            .height(48.dp)
                            .clip(ButtonShape)
                            .background(PrimaryDark)
                            .clickable(enabled = !isLoading) {
                                scope.launch {
                                    isLoading = true
                                    delay(800) // Brief loading state
                                    viewModel.processPayment {
                                        onNavigate(ScreenRoutes.OrderSuccess.createRoute("GG-20241120"))
                                    }
                                    isLoading = false
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = CardSurface,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Pay Now",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = CardSurface
                            )
                        }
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
                .padding(horizontal = Dimens.ScreenPaddingHorizontal, vertical = 16.dp)
        ) {
            // Summary Card Top
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CardShape)
                    .background(CardSurface)
                    .border(1.dp, BorderColor, CardShape)
                    .padding(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BiIcon(name = "clock-fill", size = 20.dp, tint = PrimaryTeal)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Pickup: $pickupDay, $pickupTimeSlot (Skip-Queue Slot)",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = "Your order will be prepared right before pickup",
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Select Payment Method",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Secure instant payment for instant counter pickup",
                fontFamily = InterFontFamily,
                fontSize = 13.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Payment Cards List
            paymentMethods.forEach { method ->
                val isSelected = method.id == selectedPayment.id

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clip(CardShape)
                        .background(CardSurface)
                        .border(
                            if (isSelected) 2.dp else 1.dp,
                            if (isSelected) PrimaryTeal else BorderColor,
                            CardShape
                        )
                        .clickable { viewModel.selectPaymentMethod(method.id) }
                        .padding(16.dp)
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
                            // Sage circle with Teal icon
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(SageLight),
                                contentAlignment = Alignment.Center
                            ) {
                                BiIcon(name = method.iconName, size = 20.dp, tint = PrimaryTeal)
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = method.title,
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = method.subtitle,
                                    fontFamily = InterFontFamily,
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                        }

                        if (isSelected) {
                            BiIcon(name = "check-circle-fill", size = 20.dp, tint = PrimaryTeal)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun PaymentScreenPreview() {
    GoGrabTheme {
        PaymentScreen(
            viewModel = CartViewModel(),
            onNavigate = {},
            onBackClick = {}
        )
    }
}
