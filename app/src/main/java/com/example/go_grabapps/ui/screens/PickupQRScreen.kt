package com.example.go_grabapps.ui.screens

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.go_grabapps.R
import com.example.go_grabapps.ui.components.AppTopBar
import com.example.go_grabapps.ui.components.BiIcon
import com.example.go_grabapps.ui.theme.*
import com.example.go_grabapps.viewmodel.CartViewModel

@Composable
fun PickupQRScreen(
    viewModel: CartViewModel,
    onBackClick: () -> Unit
) {
    val user by viewModel.user.collectAsState()
    val activeOrder by viewModel.activeOrder.collectAsState()
    val outlet by viewModel.selectedOutlet.collectAsState()
    val pickupSlot by viewModel.pickupTimeSlot.collectAsState()

    val context = LocalContext.current

    // Boost screen brightness while on this screen
    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        val originalLayoutParams = window?.attributes
        val originalBrightness = originalLayoutParams?.screenBrightness ?: -1f

        window?.attributes = originalLayoutParams?.apply {
            screenBrightness = 1.0f // Max brightness
        }

        onDispose {
            window?.attributes = originalLayoutParams?.apply {
                screenBrightness = originalBrightness // Restore brightness
            }
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Pickup QR Code",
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
                .padding(horizontal = Dimens.ScreenPaddingHorizontal, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Brightness boosted hint row
            Box(
                modifier = Modifier
                    .clip(PillShape)
                    .background(TealLight)
                    .border(1.dp, PrimaryTeal.copy(alpha = 0.3f), PillShape)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BiIcon(name = "brightness-high-fill", size = 16.dp, tint = PrimaryTeal)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Screen brightness boosted for scanning",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = PrimaryTeal
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // White Card with QR Code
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
                    // QR Code Image inside white rounded square
                    Box(
                        modifier = Modifier
                            .size(200.dp)
                            .clip(CardShape)
                            .background(CardSurface)
                            .border(2.dp, PrimaryDark, CardShape)
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_qr_code),
                            contentDescription = "Pickup QR Code",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Show this code to the barista at the counter",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = BorderColor)
                    Spacer(modifier = Modifier.height(16.dp))

                    // Detail rows
                    QRDetailRow("Order Token", "GG-20241120-AMIRA")
                    QRDetailRow("Customer Name", user.name)
                    QRDetailRow("Pickup Outlet", "${outlet.name} Counter 2")
                    QRDetailRow("Designated Window", "09:45 – 10:15 AM")
                    QRDetailRow("Pickup Time", pickupSlot)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Outlined button "Back to Order"
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.ButtonHeight)
                    .clip(ButtonShape)
                    .background(CardSurface)
                    .border(1.dp, BorderColor, ButtonShape)
                    .clickable(onClick = onBackClick),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Back to Order",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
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
fun PickupQRScreenPreview() {
    GoGrabTheme {
        PickupQRScreen(
            viewModel = CartViewModel(),
            onBackClick = {}
        )
    }
}

@Composable
private fun QRDetailRow(label: String, value: String) {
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
