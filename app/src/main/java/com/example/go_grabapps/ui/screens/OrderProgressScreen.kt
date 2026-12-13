package com.example.go_grabapps.ui.screens

import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.go_grabapps.R
import com.example.go_grabapps.navigation.ScreenRoutes
import com.example.go_grabapps.ui.components.*
import com.example.go_grabapps.ui.theme.*
import com.example.go_grabapps.viewmodel.CartViewModel

@Composable
fun OrderProgressScreen(
    viewModel: CartViewModel,
    onNavigate: (String) -> Unit,
    onBackClick: () -> Unit
) {
    val activeOrder by viewModel.activeOrder.collectAsState()
    val orderId = activeOrder?.orderId ?: "#GG-20241120"
    val outletName = activeOrder?.outletName ?: "Go-Grab PresUniv (Student Center)"
    val totalAmount = activeOrder?.totalAmount ?: 65600L

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Order Progress",
                onBackClick = onBackClick
            )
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
            // Heading
            Text(
                text = "Order $orderId",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Pickup: 10:00 AM · $outletName",
                fontFamily = InterFontFamily,
                fontSize = 13.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Vertical Timeline White Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CardShape)
                    .background(CardSurface)
                    .border(1.dp, BorderColor, CardShape)
                    .padding(20.dp)
            ) {
                Column {
                    TimelineItem(
                        title = "Order Placed",
                        subtitle = "09:45 AM · Paid via GoPay",
                        isCompleted = true,
                        isCurrent = false,
                        showBottomLine = true
                    )
                    TimelineItem(
                        title = "Order Confirmed",
                        subtitle = "09:46 AM · Ticket routed to Counter 2",
                        isCompleted = true,
                        isCurrent = false,
                        showBottomLine = true
                    )
                    TimelineItem(
                        title = "Preparing Drinks",
                        subtitle = "In progress · Barista David pouring espresso",
                        isCompleted = false,
                        isCurrent = true,
                        showBottomLine = true
                    )
                    TimelineItem(
                        title = "Ready for Pickup",
                        subtitle = "Est. 10:00 AM · Will be placed on shelf",
                        isCompleted = false,
                        isCurrent = false,
                        showBottomLine = true
                    )
                    TimelineItem(
                        title = "Completed",
                        subtitle = "Pending customer pickup",
                        isCompleted = false,
                        isCurrent = false,
                        showBottomLine = false
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Summary Card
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
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProductImage(
                        imageResId = R.drawable.img_iced_vanilla_latte,
                        contentDescription = "Vanilla Latte",
                        size = 56.dp,
                        shape = ProductImageShape
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "3 Items: 1x Vanilla Latte, 2x Americano",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Pickup Counter 2 · PresUniv Student Center",
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        PriceText(price = totalAmount, fontSize = 14)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Show Pickup QR Code Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.ButtonHeight)
                    .clip(ButtonShape)
                    .background(PrimaryDark)
                    .clickable { onNavigate(ScreenRoutes.PickupQR.createRoute(orderId)) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Show Pickup QR Code",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = CardSurface
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun OrderProgressScreenPreview() {
    GoGrabTheme {
        OrderProgressScreen(
            viewModel = CartViewModel(),
            onNavigate = {},
            onBackClick = {}
        )
    }
}

@Composable
private fun TimelineItem(
    title: String,
    subtitle: String,
    isCompleted: Boolean,
    isCurrent: Boolean,
    showBottomLine: Boolean
) {
    // Pulsing animation for current step
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        // Left Column: Circle + Line
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(28.dp)
        ) {
            if (isCompleted) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(PrimaryTeal),
                    contentAlignment = Alignment.Center
                ) {
                    BiIcon(name = "check2", size = 14.dp, tint = CardSurface)
                }
            } else if (isCurrent) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(PrimaryTeal)
                        .border(3.dp, Sage, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(CardSurface)
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE5DFD6))
                )
            }

            if (showBottomLine) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(36.dp)
                        .background(if (isCompleted) PrimaryTeal else Color(0xFFE5DFD6))
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Right Column: Title + Subtitle
        Column(
            modifier = Modifier.padding(bottom = if (showBottomLine) 16.dp else 0.dp)
        ) {
            Text(
                text = title,
                fontFamily = InterFontFamily,
                fontWeight = if (isCurrent || isCompleted) FontWeight.Bold else FontWeight.Medium,
                fontSize = 15.sp,
                color = if (isCurrent || isCompleted) TextPrimary else TextSecondary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontFamily = InterFontFamily,
                fontSize = 13.sp,
                color = if (isCurrent) PrimaryTeal else TextSecondary
            )
        }
    }
}
