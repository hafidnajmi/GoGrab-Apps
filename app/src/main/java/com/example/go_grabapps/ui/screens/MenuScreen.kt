package com.example.go_grabapps.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.go_grabapps.model.BadgeType
import com.example.go_grabapps.model.DrinkItem
import com.example.go_grabapps.navigation.ScreenRoutes
import com.example.go_grabapps.ui.components.*
import com.example.go_grabapps.ui.theme.*
import com.example.go_grabapps.viewmodel.CartViewModel
import kotlinx.coroutines.launch

@Composable
fun MenuScreen(
    viewModel: CartViewModel,
    onNavigate: (String) -> Unit
) {
    val drinks by viewModel.drinks.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val cartCount = viewModel.itemCount

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val categories = listOf("All Drinks", "Coffee", "Tea", "Cold Brew")

    // Filter drinks
    val filteredDrinks = drinks.filter { drink ->
        val matchesCategory = when (selectedCategory) {
            "Coffee" -> drink.categoryId == "cat_coffee"
            "Tea" -> drink.categoryId == "cat_tea"
            "Cold Brew" -> drink.categoryId == "cat_cold_brew"
            else -> true
        }
        val matchesSearch = searchQuery.isBlank() || drink.name.contains(searchQuery, ignoreCase = true) ||
                drink.description.contains(searchQuery, ignoreCase = true)
        matchesCategory && matchesSearch
    }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardSurface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = Dimens.ScreenPaddingHorizontal),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Our Menu",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = TextPrimary
                    )

                    CartBadgeIcon(
                        count = cartCount,
                        onClick = { onNavigate(ScreenRoutes.Cart.route) }
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(BorderColor)
                )
            }
        },
        bottomBar = {
            BottomNavBar(
                currentRoute = ScreenRoutes.Menu.route,
                onNavigate = onNavigate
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

            // Search pill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(PillShape)
                    .background(CardSurface)
                    .border(1.dp, BorderColor, PillShape)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BiIcon(name = "search", size = 18.dp, tint = TextSecondary)
                    Spacer(modifier = Modifier.width(10.dp))
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.setSearchQuery(it) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        textStyle = TextStyle(
                            fontFamily = InterFontFamily,
                            fontSize = 14.sp,
                            color = TextPrimary
                        ),
                        decorationBox = { innerTextField ->
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "Search coffee, tea, cold brew...",
                                    fontFamily = InterFontFamily,
                                    fontSize = 14.sp,
                                    color = TextSecondary
                                )
                            }
                            innerTextField()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Scrollable PillChips Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    PillChip(
                        text = cat,
                        isSelected = cat == selectedCategory,
                        onClick = { viewModel.selectCategory(cat) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 2-column grid of products
            if (filteredDrinks.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No drinks found",
                        fontFamily = InterFontFamily,
                        fontSize = 15.sp,
                        color = TextSecondary
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredDrinks, key = { it.id }) { drink ->
                        ProductGridCard(
                            drink = drink,
                            onCardClick = {
                                viewModel.selectDrinkForDetail(drink.id)
                                onNavigate(ScreenRoutes.ProductDetail.createRoute(drink.id))
                            },
                            onQuickAddClick = {
                                viewModel.quickAddDrink(drink)
                                scope.launch {
                                    snackbarHostState.showSnackbar("Added ${drink.name} to cart!")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductGridCard(
    drink: DrinkItem,
    onCardClick: () -> Unit,
    onQuickAddClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(CardSurface)
            .border(1.dp, BorderColor, CardShape)
            .clickable(onClick = onCardClick)
            .padding(10.dp)
    ) {
        Column {
            // Photo with Badge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(115.dp)
                    .clip(ProductImageShape)
                    .background(BorderColor.copy(alpha = 0.3f))
            ) {
                Image(
                    painter = painterResource(id = drink.imageResId),
                    contentDescription = drink.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Optional badge top-left
                if (drink.badgeText != null) {
                    val (bgCol, textCol) = when (drink.badgeType) {
                        BadgeType.SALMON -> AccentSalmon to CardSurface
                        BadgeType.TEAL -> PrimaryDark to CardSurface
                        BadgeType.TAN -> TanText to CardSurface
                    }
                    Box(
                        modifier = Modifier
                            .padding(6.dp)
                            .align(Alignment.TopStart)
                            .clip(PillShape)
                            .background(bgCol)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = drink.badgeText,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = textCol
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Drink Title
            Text(
                text = drink.name,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Price & Quick Add Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PriceText(price = drink.basePrice, fontSize = 14)

                // Quick add "+" dark box
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(PrimaryDark)
                        .clickable(onClick = onQuickAddClick),
                    contentAlignment = Alignment.Center
                ) {
                    BiIcon(name = "plus-lg", size = 16.dp, tint = CardSurface)
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun MenuScreenPreview() {
    GoGrabTheme {
        MenuScreen(
            viewModel = CartViewModel(),
            onNavigate = {}
        )
    }
}
