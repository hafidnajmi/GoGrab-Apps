package com.example.go_grabapps.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.go_grabapps.model.ClaimedVoucher
import com.example.go_grabapps.model.RewardItem
import com.example.go_grabapps.navigation.ScreenRoutes
import com.example.go_grabapps.ui.components.*
import com.example.go_grabapps.ui.theme.*
import com.example.go_grabapps.viewmodel.CartViewModel

@Composable
fun RewardsCatalogScreen(
    viewModel: CartViewModel,
    onNavigate: (String) -> Unit,
    onBackClick: () -> Unit
) {
    val user by viewModel.user.collectAsState()
    val rewardsList by viewModel.catalogRewards.collectAsState()
    val claimedVouchers by viewModel.claimedVouchers.collectAsState()
    val activeVoucherQR by viewModel.activeVoucherQR.collectAsState()

    var rewardToRedeem by remember { mutableStateOf<RewardItem?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Rewards Catalog",
                onBackClick = onBackClick
            )
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = PrimaryDark,
                    contentColor = CardSurface,
                    shape = CardShape
                )
            }
        },
        containerColor = CreamBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = Dimens.ScreenPaddingHorizontal)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Dark Summary Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CardShape)
                    .background(PrimaryDark)
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = "${user.name.split(" ").first()}'s Available Points",
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        color = CardSurface.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "${user.points} pts",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 38.sp,
                        color = CardSurface
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    val readyCount = rewardsList.count { it.pointsRequired <= user.points }
                    Text(
                        text = "${user.tier} Tier · $readyCount rewards ready to redeem right now",
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = AccentSalmon
                    )
                }
            }

            // Claimed Vouchers Row (if any)
            if (claimedVouchers.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "My Claimed Vouchers (${claimedVouchers.size})",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(claimedVouchers, key = { it.id }) { voucher ->
                        ClaimedVoucherCard(
                            voucher = voucher,
                            onClick = { viewModel.showVoucherQR(voucher) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Redeem Points",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 2-Column Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(rewardsList, key = { it.id }) { reward ->
                    val isAffordable = user.points >= reward.pointsRequired

                    RewardGridCard(
                        reward = reward,
                        isAffordable = isAffordable,
                        onCardClick = {
                            viewModel.selectRewardForDetail(reward.id)
                            onNavigate(ScreenRoutes.RewardDetail.createRoute(reward.id))
                        },
                        onRedeemClick = {
                            if (isAffordable) {
                                rewardToRedeem = reward
                            }
                        }
                    )
                }
            }
        }

        // Confirmation Dialog
        rewardToRedeem?.let { reward ->
            AlertDialog(
                onDismissRequest = { rewardToRedeem = null },
                containerColor = PrimaryDark,
                title = {
                    Text(
                        text = "Confirm Redemption",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = CardSurface
                    )
                },
                text = {
                    val remaining = user.points - reward.pointsRequired
                    Text(
                        text = "Redeem '${reward.name}' for ${reward.pointsRequired} pts?\n\nYour balance after redemption: $remaining pts.",
                        fontFamily = InterFontFamily,
                        fontSize = 14.sp,
                        color = CreamBackground
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.redeemReward(reward)
                            rewardToRedeem = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
                    ) {
                        Text(
                            text = "Redeem & Show QR",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = CardSurface
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = { rewardToRedeem = null }) {
                        Text(
                            text = "Cancel",
                            fontFamily = InterFontFamily,
                            color = TanText
                        )
                    }
                }
            )
        }

        // QR Code Voucher Dialog
        activeVoucherQR?.let { voucher ->
            VoucherQRDialog(
                voucher = voucher,
                onDismiss = { viewModel.closeVoucherQR() }
            )
        }
    }
}

@Composable
private fun ClaimedVoucherCard(
    voucher: ClaimedVoucher,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(220.dp)
            .clip(CardShape)
            .background(PrimaryDark)
            .border(1.dp, PrimaryTeal, CardShape)
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(PrimaryTeal),
                contentAlignment = Alignment.Center
            ) {
                BiIcon(name = "qr-code-scan", size = 20.dp, tint = CardSurface)
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column {
                Text(
                    text = voucher.reward.name,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = CardSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = voucher.voucherCode,
                    fontFamily = InterFontFamily,
                    fontSize = 11.sp,
                    color = AccentSalmon
                )
                Text(
                    text = "Tap to show QR",
                    fontFamily = InterFontFamily,
                    fontSize = 10.sp,
                    color = CreamBackground.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
private fun RewardGridCard(
    reward: RewardItem,
    isAffordable: Boolean,
    onCardClick: () -> Unit,
    onRedeemClick: () -> Unit
) {
    val bg = if (isAffordable) CardSurface else CardSurface.copy(alpha = 0.85f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(bg)
            .border(1.dp, BorderColor, CardShape)
            .clickable(onClick = onCardClick)
            .padding(10.dp)
    ) {
        Column {
            // Photo thumbnail
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(ProductImageShape)
                    .background(BorderColor.copy(alpha = 0.3f))
            ) {
                Image(
                    painter = painterResource(id = reward.imageResId),
                    contentDescription = reward.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(if (!isAffordable) Modifier.alpha(0.5f) else Modifier)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Name (wraps onto 2 lines)
            Text(
                text = reward.name,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = if (isAffordable) TextPrimary else TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 18.sp,
                modifier = Modifier.heightIn(min = 36.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Points required
            Text(
                text = "${reward.pointsRequired} pts",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = if (isAffordable) PriceBrown else TextSecondary
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Button
            if (isAffordable) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .clip(ButtonShape)
                        .background(PrimaryDark)
                        .clickable(onClick = onRedeemClick),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Redeem",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = CardSurface
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .clip(ButtonShape)
                        .background(Color(0xFFE8E3DC)),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BiIcon(name = "lock-fill", size = 12.dp, tint = TextSecondary)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Locked",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}
