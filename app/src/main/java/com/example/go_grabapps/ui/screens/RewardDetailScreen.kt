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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.go_grabapps.ui.components.AppTopBar
import com.example.go_grabapps.ui.components.BiIcon
import com.example.go_grabapps.ui.components.VoucherQRDialog
import com.example.go_grabapps.ui.theme.*
import com.example.go_grabapps.viewmodel.CartViewModel

@Composable
fun RewardDetailScreen(
    viewModel: CartViewModel,
    onBackClick: () -> Unit
) {
    val user by viewModel.user.collectAsState()
    val selectedReward by viewModel.selectedReward.collectAsState()
    val activeVoucherQR by viewModel.activeVoucherQR.collectAsState()

    var showSuccessDialog by remember { mutableStateOf(false) }

    if (selectedReward == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = PrimaryTeal)
        }
        return
    }

    val reward = selectedReward!!
    val isAffordable = user.points >= reward.pointsRequired
    val neededPts = (reward.pointsRequired - user.points).coerceAtLeast(0)

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Reward Details",
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            // Sticky Claim Button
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

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.ScreenPaddingHorizontal, vertical = 12.dp)
                        .height(Dimens.ButtonHeight)
                        .clip(ButtonShape)
                        .background(if (isAffordable) PrimaryDark else PrimaryDark.copy(alpha = 0.4f))
                        .clickable(enabled = isAffordable) {
                            val success = viewModel.redeemReward(reward)
                            if (success) {
                                showSuccessDialog = true
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isAffordable) "Claim Reward" else "Claim Reward (Locked)",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = CardSurface
                    )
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
                .padding(horizontal = Dimens.ScreenPaddingHorizontal, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Centered circular photo (~160dp)
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .clip(CircleShape)
                    .background(CardSurface)
                    .border(4.dp, CardSurface, CircleShape)
            ) {
                Image(
                    painter = painterResource(id = reward.imageResId),
                    contentDescription = reward.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = reward.name,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${reward.pointsRequired} points required",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
                color = PriceBrown
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = BorderColor)
            Spacer(modifier = Modifier.height(16.dp))

            // Balance Banner
            if (isAffordable) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CardShape)
                        .background(SageLight)
                        .border(1.dp, SuccessGreen, CardShape)
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BiIcon(name = "check-circle-fill", size = 20.dp, tint = SuccessGreen)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "You have enough points to claim this reward!",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = SuccessGreen
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CardShape)
                        .background(WarningBg)
                        .border(1.dp, WarningOrange, CardShape)
                        .padding(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BiIcon(name = "exclamation-circle-fill", size = 20.dp, tint = WarningOrange)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "${user.name.split(" ").first()}'s balance: ${user.points} pts ($neededPts more pts needed)",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = WarningOrange
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Description Section
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Reward Description",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = reward.description,
                    fontFamily = InterFontFamily,
                    fontSize = 14.sp,
                    color = TextSecondary,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Terms & Conditions
                Text(
                    text = "Terms & Conditions",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                listOf(
                    "Valid at all PresUniv campus outlets (Student Center, Building A, FAB Lab, Jababeka Residence)",
                    "Single-use digital redemption via Go-Grab app",
                    "Expires 30 days after voucher redemption",
                    "Cannot be combined with other ongoing promotions"
                ).forEach { term ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "• ",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = term,
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            color = TextSecondary,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }

        // Success Dialog
        if (showSuccessDialog) {
            AlertDialog(
                onDismissRequest = {
                    showSuccessDialog = false
                    onBackClick()
                },
                containerColor = PrimaryDark,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BiIcon(name = "check-circle-fill", size = 24.dp, tint = PrimaryTeal)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Voucher Claimed!",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = CardSurface
                        )
                    }
                },
                text = {
                    Text(
                        text = "Your '${reward.name}' voucher is now saved to your account. Your remaining balance is ${user.points} pts.",
                        fontFamily = InterFontFamily,
                        fontSize = 14.sp,
                        color = CreamBackground
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showSuccessDialog = false
                            onBackClick()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
                    ) {
                        Text(
                            text = "Done",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = CardSurface
                        )
                    }
                }
            )
        }
        // Voucher QR Dialog
        activeVoucherQR?.let { voucher ->
            VoucherQRDialog(
                voucher = voucher,
                onDismiss = {
                    viewModel.closeVoucherQR()
                    onBackClick()
                }
            )
        }
    }
}
