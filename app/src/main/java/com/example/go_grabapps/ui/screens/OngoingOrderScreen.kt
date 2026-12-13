package com.example.go_grabapps.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.go_grabapps.R
import com.example.go_grabapps.navigation.ScreenRoutes
import com.example.go_grabapps.ui.components.*
import com.example.go_grabapps.ui.theme.*
import com.example.go_grabapps.viewmodel.CartViewModel

@Composable
fun OngoingOrderScreen(
    viewModel: CartViewModel,
    onNavigate: (String) -> Unit,
    onBackClick: () -> Unit
) {
    val activeOrder by viewModel.activeOrder.collectAsState()
    val remainingMins by viewModel.remainingMins.collectAsState()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Ongoing Preparation",
                onBackClick = onBackClick,
                actionIcon = {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable { onNavigate(ScreenRoutes.OrderHistory.route) },
                        contentAlignment = Alignment.Center
                    ) {
                        BiIcon(name = "clock-history", size = 20.dp, tint = TextPrimary)
                    }
                }
            )
        },
        bottomBar = {
            BottomNavBar(
                currentRoute = ScreenRoutes.OrderHistory.route,
                onNavigate = onNavigate
            )
        },
        containerColor = CreamBackground
    ) { innerPadding ->
        if (activeOrder == null) {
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
                            .size(140.dp)
                            .clip(CircleShape)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_cafe_counter),
                            contentDescription = "Cafe Counter",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "No active orders",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "You don't have any drinks in preparation right now.",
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
                            text = "Order Now",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = CardSurface
                        )
                    }
                }
            }
        } else {
            val order = activeOrder!!

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Dimens.ScreenPaddingHorizontal, vertical = 12.dp)
            ) {
                // 1. Live Order Card (Dark)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CardShape)
                        .background(PrimaryDark)
                        .padding(20.dp)
                ) {
                    Column {
                        // Green Dot + LIVE ORDER IN PROGRESS
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(SuccessGreen)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "LIVE ORDER IN PROGRESS",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = Sage,
                                letterSpacing = 1.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Order ${order.orderId}",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            color = CardSurface
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Barista David is preparing your drinks",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp,
                            color = CardSurface.copy(alpha = 0.9f)
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = "Estimated pickup: ${order.estimatedPickup} ($remainingMins mins remaining)",
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            color = TextSecondary.copy(alpha = 0.8f)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Progress Bar (salmon fill ~65% on dark track)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape)
                                .background(CardSurface.copy(alpha = 0.2f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(0.65f)
                                    .clip(CircleShape)
                                    .background(AccentSalmon)
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Full-width Teal button
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(ButtonShape)
                                .background(PrimaryTeal)
                                .clickable { onNavigate(ScreenRoutes.OrderProgress.createRoute(order.orderId)) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "View Live Tracker & QR",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = CardSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 2. Wide Hero Image of Coffee Crema
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(CardShape)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_coffee_crema),
                        contentDescription = "Fresh Coffee Crema",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 3. Pickup Counter Details White Card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CardShape)
                        .background(CardSurface)
                        .border(1.dp, BorderColor, CardShape)
                        .padding(18.dp)
                ) {
                    Column {
                        Text(
                            text = "Pickup Counter Details",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = TextPrimary
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = order.outletName,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = PrimaryTeal
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = "Jl. Ki Hajar Dewantara, Jababeka, Cikarang",
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Store Hotline row
                        Row(
                            modifier = Modifier
                                .clickable {
                                    val intent = Intent(Intent.ACTION_DIAL).apply {
                                        data = Uri.parse("tel:02189109762")
                                    }
                                    context.startActivity(intent)
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BiIcon(name = "telephone-fill", size = 16.dp, tint = PrimaryTeal)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Store Hotline: (021) 8910-9762",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = PrimaryTeal
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun OngoingOrderScreenPreview() {
    GoGrabTheme {
        OngoingOrderScreen(
            viewModel = CartViewModel(),
            onNavigate = {},
            onBackClick = {}
        )
    }
}
