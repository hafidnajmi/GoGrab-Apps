package com.example.go_grabapps.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.go_grabapps.model.OrderHistoryEntry
import com.example.go_grabapps.navigation.ScreenRoutes
import com.example.go_grabapps.ui.components.*
import com.example.go_grabapps.ui.theme.*
import com.example.go_grabapps.viewmodel.CartViewModel

@Composable
fun OrderHistoryScreen(
    viewModel: CartViewModel,
    onNavigate: (String) -> Unit,
    onBackClick: () -> Unit
) {
    val historyList by viewModel.orderHistory.collectAsState()

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Order History",
                onBackClick = onBackClick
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = Dimens.ScreenPaddingHorizontal),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            items(historyList, key = { it.id }) { entry ->
                OrderHistoryCard(
                    entry = entry,
                    onReorderClick = {
                        viewModel.reorderHistoryItem(entry)
                        onNavigate(ScreenRoutes.Cart.route)
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(60.dp))
            }
        }
    }
}

@Composable
private fun OrderHistoryCard(
    entry: OrderHistoryEntry,
    onReorderClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(CardSurface)
            .border(1.dp, BorderColor, CardShape)
            .padding(14.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Real thumbnail left
                ProductImage(
                    imageResId = entry.imageResId,
                    contentDescription = entry.itemsSummary,
                    size = 60.dp,
                    shape = ProductImageShape
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = entry.dateText,
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = entry.itemsSummary,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    PriceText(price = entry.totalPrice, fontSize = 15)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Row: Sage StatusChip left, Dark Reorder button right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusChip(
                    text = "Completed",
                    backgroundColor = SageLight,
                    contentColor = PrimaryDark,
                    hasDot = true,
                    dotColor = SuccessGreen
                )

                SageButton(
                    text = "Reorder",
                    onClick = onReorderClick,
                    paddingValues = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun OrderHistoryScreenPreview() {
    GoGrabTheme {
        OrderHistoryScreen(
            viewModel = CartViewModel(),
            onNavigate = {},
            onBackClick = {}
        )
    }
}
