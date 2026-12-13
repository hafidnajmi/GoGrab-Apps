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
import com.example.go_grabapps.model.Category
import com.example.go_grabapps.model.Outlet
import com.example.go_grabapps.navigation.ScreenRoutes
import com.example.go_grabapps.ui.components.*
import com.example.go_grabapps.ui.theme.*
import com.example.go_grabapps.viewmodel.CartViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: CartViewModel,
    onNavigate: (String) -> Unit
) {
    val user by viewModel.user.collectAsState()
    val outlets by viewModel.outlets.collectAsState()
    val selectedOutlet by viewModel.selectedOutlet.collectAsState()
    val activeOrder by viewModel.activeOrder.collectAsState()
    val cartCount = viewModel.itemCount

    var showOutletBottomSheet by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            BottomNavBar(
                currentRoute = ScreenRoutes.Home.route,
                onNavigate = onNavigate
            )
        },
        containerColor = CreamBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Dimens.ScreenPaddingHorizontal, vertical = 12.dp)
            ) {
                // 1. Header Row
                HomeHeader(
                    userAvatarRes = user.avatarResId,
                    cartCount = cartCount,
                    onCartClick = { onNavigate(ScreenRoutes.Cart.route) },
                    onNotificationClick = { onNavigate(ScreenRoutes.Notifications.route) }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 2. Greeting
                Text(
                    text = "Good morning, ${user.name.split(" ").first()}!",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = user.title,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 3. Pickup Selector Pill Card
                PickupSelectorPill(
                    outletName = selectedOutlet.name,
                    onClick = { showOutletBottomSheet = true }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // 4. Search Field Pill Card
                SearchPillCard(
                    onClick = { onNavigate(ScreenRoutes.Menu.route) }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 5. Promo Banner
                PromoBanner(
                    onOrderNowClick = { onNavigate(ScreenRoutes.Menu.route) }
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 6. Active Order Card (if present)
                activeOrder?.let { order ->
                    ActiveOrderCard(
                        orderId = order.orderId,
                        statusText = "Preparing — Est. pickup 10:15 AM (Counter 2)",
                        onTrackClick = { onNavigate(ScreenRoutes.OngoingOrder.route) }
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                }

                // 7. Explore Categories
                SectionHeader(
                    title = "Explore Categories",
                    actionText = "See All",
                    onActionClick = { onNavigate(ScreenRoutes.Menu.route) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                CategoryRow(
                    onCategoryClick = { _ ->
                        onNavigate(ScreenRoutes.Menu.route)
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // 8. Order Again (Amira's Favorite)
                SectionHeader(
                    title = "Order Again (${user.name.split(" ").first()}'s Favorite)",
                    actionText = "History",
                    onActionClick = { onNavigate(ScreenRoutes.OrderHistory.route) }
                )
                Spacer(modifier = Modifier.height(12.dp))
                OrderAgainCard(
                    onReorderClick = {
                        viewModel.reorderFavorite()
                        onNavigate(ScreenRoutes.Cart.route)
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // 9. Rewards Card
                RewardsCard(
                    points = user.points,
                    tier = user.tier,
                    maxPoints = user.maxPointsForNextTier,
                    nextRewardText = user.nextTierRewardTitle,
                    onClick = { onNavigate(ScreenRoutes.RewardsPoints.route) }
                )

                Spacer(modifier = Modifier.height(80.dp)) // Padding for bottom nav bar
            }
        }

        // Outlet Selection Bottom Sheet
        if (showOutletBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showOutletBottomSheet = false },
                containerColor = PrimaryDark,
                shape = BottomSheetShape
            ) {
                OutletSelectionSheetContent(
                    outlets = outlets,
                    selectedOutletId = selectedOutlet.id,
                    onSelectOutlet = { outletId ->
                        viewModel.selectOutlet(outletId)
                        showOutletBottomSheet = false
                    }
                )
            }
        }
    }
}

@Composable
private fun HomeHeader(
    userAvatarRes: Int,
    cartCount: Int,
    onCartClick: () -> Unit,
    onNotificationClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Official Logo Image
        Image(
            painter = painterResource(id = R.drawable.ic_gograb_logo),
            contentDescription = "Go-Grab Coffee Co. Logo",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .height(36.dp)
                .padding(vertical = 2.dp)
        )

        // Right side icons: Avatar, Bag badge, Bell
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Circular Avatar
            Box(
                modifier = Modifier
                    .size(Dimens.UserAvatarSize)
                    .clip(CircleShape)
                    .border(1.dp, BorderColor, CircleShape)
            ) {
                Image(
                    painter = painterResource(id = userAvatarRes),
                    contentDescription = "User Avatar",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Cart Badge Icon
            CartBadgeIcon(
                count = cartCount,
                onClick = onCartClick
            )

            // Bell icon
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onNotificationClick),
                contentAlignment = Alignment.Center
            ) {
                BiIcon(name = "bell", size = 20.dp, tint = TextPrimary)
            }
        }
    }
}

@Composable
private fun PickupSelectorPill(
    outletName: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(PillShape)
            .background(CardSurface)
            .border(1.dp, BorderColor, PillShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                BiIcon(name = "geo-alt-fill", size = 18.dp, tint = PrimaryTeal)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Pickup: $outletName",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BiIcon(name = "chevron-down", size = 16.dp, tint = TextSecondary)
        }
    }
}

@Composable
private fun SearchPillCard(
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(PillShape)
            .background(CardSurface)
            .border(1.dp, BorderColor, PillShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            BiIcon(name = "search", size = 18.dp, tint = TextSecondary)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Search iced latte, cold brew, matcha...",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 14.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun PromoBanner(
    onOrderNowClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(Dimens.PromoBannerHeight)
            .clip(PromoBannerShape)
    ) {
        // Real background photo
        Image(
            painter = painterResource(id = R.drawable.img_promo_banner),
            contentDescription = "Promo Banner Cafe",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Dark green overlay (~60% opacity)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PrimaryDark.copy(alpha = 0.75f))
        )

        // Content layout inside banner
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "STUDENT SPECIAL • 20% OFF",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = AccentSalmon,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Morning Study Brew",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = CardSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Fresh espresso crafted for busy class mornings. Grab fast without waiting in line.",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    color = CardSurface.copy(alpha = 0.9f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .clip(PillShape)
                    .background(AccentSalmon)
                    .clickable(onClick = onOrderNowClick)
                    .padding(horizontal = 18.dp, vertical = 7.dp)
            ) {
                Text(
                    text = "Order Now",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = PrimaryDark
                )
            }
        }
    }
}

@Composable
private fun ActiveOrderCard(
    orderId: String,
    statusText: String,
    onTrackClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(CardSurface)
            .border(2.dp, PrimaryTeal, CardShape)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Green status dot
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(SuccessGreen)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Order $orderId",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextPrimary
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = statusText,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Dark "Track" button
            Box(
                modifier = Modifier
                    .clip(ButtonShape)
                    .background(PrimaryDark)
                    .clickable(onClick = onTrackClick)
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "Track",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = CardSurface
                )
            }
        }
    }
}

@Composable
private fun CategoryRow(
    onCategoryClick: (Category) -> Unit
) {
    val categories = listOf(
        Category("cat_coffee", "Coffee", R.drawable.img_cat_coffee),
        Category("cat_tea", "Tea", R.drawable.img_cat_tea),
        Category("cat_non_coffee", "Non-Coffee", R.drawable.img_cat_non_coffee),
        Category("cat_seasonal", "Seasonal", R.drawable.img_cat_seasonal)
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        categories.forEach { cat ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(Dimens.CategoryImageSize)
                    .clickable { onCategoryClick(cat) }
            ) {
                ProductImage(
                    imageResId = cat.imageResId,
                    contentDescription = cat.name,
                    size = Dimens.CategoryImageSize,
                    shape = CategoryCardShape
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = cat.name,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun OrderAgainCard(
    onReorderClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(CardSurface)
            .border(1.dp, BorderColor, CardShape)
            .padding(Dimens.CardInnerPadding)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Product photo
            ProductImage(
                imageResId = R.drawable.img_iced_vanilla_latte,
                contentDescription = "Iced Vanilla Latte",
                size = 64.dp,
                shape = ProductImageShape
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Iced Vanilla Latte",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Large · Less Sugar · +Espresso Shot",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                PriceText(price = 38000L, fontSize = 15)
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Sage "Reorder" button
            SageButton(
                text = "Reorder",
                onClick = onReorderClick,
                paddingValues = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun RewardsCard(
    points: Int,
    tier: String,
    maxPoints: Int,
    nextRewardText: String,
    onClick: () -> Unit
) {
    val neededPoints = (maxPoints - points).coerceAtLeast(0)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(CardSurface)
            .border(1.dp, BorderColor, CardShape)
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BiIcon(name = "gift", size = 20.dp, tint = AccentSalmon)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Go-Grab Rewards ($tier)",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextPrimary
                    )
                }

                Text(
                    text = "$points pts",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = PriceBrown
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Progress bar
            val progress = (points.toFloat() / maxPoints.toFloat()).coerceIn(0f, 1f)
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
                text = "$neededPoints pts to $nextRewardText",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun OutletSelectionSheetContent(
    outlets: List<Outlet>,
    selectedOutletId: String,
    onSelectOutlet: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
    ) {
        Text(
            text = "Select Pickup Outlet",
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = CardSurface
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Choose your nearest campus coffee counter",
            fontFamily = InterFontFamily,
            fontSize = 13.sp,
            color = CreamBackground
        )

        Spacer(modifier = Modifier.height(16.dp))

        outlets.forEach { outlet ->
            val isSelected = outlet.id == selectedOutletId

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clip(CardShape)
                    .background(if (isSelected) PrimaryTeal else PrimaryDark)
                    .border(
                        1.dp,
                        if (isSelected) AccentSalmon else BorderColor.copy(alpha = 0.3f),
                        CardShape
                    )
                    .clickable { onSelectOutlet(outlet.id) }
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = outlet.name,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = CardSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${outlet.address} • ${outlet.distance}",
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            color = CreamBackground.copy(alpha = 0.8f)
                        )
                    }

                    if (isSelected) {
                        BiIcon(name = "check-circle-fill", size = 20.dp, tint = CardSurface)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun HomeScreenPreview() {
    GoGrabTheme {
        HomeScreen(
            viewModel = CartViewModel(),
            onNavigate = {}
        )
    }
}
