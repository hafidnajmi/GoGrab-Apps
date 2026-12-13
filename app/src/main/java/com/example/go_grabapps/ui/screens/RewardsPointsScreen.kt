package com.example.go_grabapps.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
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
import kotlinx.coroutines.launch

@Composable
fun RewardsPointsScreen(
    viewModel: CartViewModel,
    onNavigate: (String) -> Unit,
    onBackClick: () -> Unit
) {
    val user by viewModel.user.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            AppTopBar(
                title = "My Rewards",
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenPaddingHorizontal, vertical = 16.dp)
        ) {
            // 1. Digital Loyalty Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CardShape)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                PrimaryDark,
                                Color(0xFF1B403C),
                                PrimaryDark
                            )
                        )
                    )
                    .border(1.5.dp, PrimaryTeal, CardShape)
                    .padding(20.dp)
            ) {
                // Subtle background accent circle
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 40.dp, y = (-40).dp)
                        .clip(CircleShape)
                        .background(PrimaryTeal.copy(alpha = 0.25f))
                )

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Points Balance",
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            color = CardSurface.copy(alpha = 0.85f)
                        )

                        // Silver Tier Pill
                        Box(
                            modifier = Modifier
                                .clip(PillShape)
                                .background(AccentSalmon)
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${user.tier} Tier",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = CardSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "${user.points} pts",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 38.sp,
                        color = CardSurface
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Card ID: ${user.studentId}-SILVER",
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            color = CardSurface.copy(alpha = 0.75f)
                        )

                        // Logo
                        Image(
                            painter = painterResource(id = R.drawable.ic_gograb_logo),
                            contentDescription = "Logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.height(24.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2. Progress Block
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CardShape)
                    .background(CardSurface)
                    .border(1.dp, BorderColor, CardShape)
                    .padding(16.dp)
            ) {
                Column {
                    val needed = (user.maxPointsForNextTier - user.points).coerceAtLeast(0)
                    val progress = (user.points.toFloat() / user.maxPointsForNextTier.toFloat()).coerceIn(0f, 1f)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Progress to Next Reward",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = "${user.points}/${user.maxPointsForNextTier} pts",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = PrimaryTeal
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(SageLight)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(progress)
                                .clip(CircleShape)
                                .background(PrimaryTeal)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "$needed points needed to unlock ${user.nextTierRewardTitle}",
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 3. Info Line
            Row(
                modifier = Modifier.padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BiIcon(name = "info-circle", size = 16.dp, tint = TextSecondary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Earn 1 pt per Rp1.000 spent · Digital card saved to phone",
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 4. Section: Premium Membership Tiers
            Text(
                text = "Membership Tiers",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Bronze Tier Card
            PremiumTierCard(
                tierTitle = "Bronze Tier",
                perksText = "1x base points earn rate on all purchases",
                iconName = "award-fill",
                accentColor = Color(0xFFC07038),
                badgeBgColor = Color(0xFFF9EFE6),
                isCurrent = false
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Silver Tier Card (Current Active Tier for Amira)
            PremiumTierCard(
                tierTitle = "Silver Tier",
                perksText = "1.2x points multiplier + Free Birthday Beverage",
                iconName = "patch-check-fill",
                accentColor = PrimaryTeal,
                badgeBgColor = TealLight,
                isCurrent = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Gold Tier Card
            PremiumTierCard(
                tierTitle = "Gold Tier",
                perksText = "1.5x points + Free weekly size upgrades & skip-queue priority",
                iconName = "trophy-fill",
                accentColor = Color(0xFFD49E00),
                badgeBgColor = Color(0xFFFFF9E5),
                isCurrent = false
            )

            Spacer(modifier = Modifier.height(28.dp))

            // 5. Action Buttons
            PrimaryButton(
                text = "Browse Rewards Catalog",
                onClick = { onNavigate(ScreenRoutes.RewardsCatalog.route) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            SecondaryButton(
                text = "Add Card to Wallet",
                onClick = {
                    scope.launch {
                        snackbarHostState.showSnackbar("Digital loyalty card saved to Apple Wallet / Google Pay!")
                    }
                }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PremiumTierCard(
    tierTitle: String,
    perksText: String,
    iconName: String,
    accentColor: Color,
    badgeBgColor: Color,
    isCurrent: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(CardSurface)
            .border(
                if (isCurrent) 2.dp else 1.dp,
                if (isCurrent) PrimaryTeal else BorderColor,
                CardShape
            )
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
                // Official Bootstrap Icon Badge Box
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(badgeBgColor)
                        .border(1.dp, accentColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    BiIcon(name = iconName, size = 22.dp, tint = accentColor)
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = tierTitle,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = TextPrimary
                        )

                        if (tierTitle.contains("Gold", ignoreCase = true)) {
                            Spacer(modifier = Modifier.width(6.dp))
                            BiIcon(name = "stars", size = 16.dp, tint = Color(0xFFD49E00))
                        }
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = perksText,
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = TextSecondary,
                        lineHeight = 17.sp
                    )
                }
            }

            if (isCurrent) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(PillShape)
                        .background(TealLight)
                        .border(1.dp, PrimaryTeal.copy(alpha = 0.4f), PillShape)
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "Current",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = PrimaryTeal
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun RewardsPointsScreenPreview() {
    GoGrabTheme {
        RewardsPointsScreen(
            viewModel = CartViewModel(),
            onNavigate = {},
            onBackClick = {}
        )
    }
}
