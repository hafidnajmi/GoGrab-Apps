package com.example.go_grabapps.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.go_grabapps.navigation.ScreenRoutes
import com.example.go_grabapps.ui.theme.*

data class BottomNavItem(
    val route: String,
    val label: String,
    val iconName: String,
    val activeIconName: String
)

val bottomNavItems = listOf(
    BottomNavItem(ScreenRoutes.Home.route, "Home", "house-door", "house-door-fill"),
    BottomNavItem(ScreenRoutes.Menu.route, "Menu", "cup-hot", "cup-hot-fill"),
    BottomNavItem(ScreenRoutes.OrderHistory.route, "Orders", "receipt", "receipt"),
    BottomNavItem(ScreenRoutes.Profile.route, "Profile", "person", "person-fill")
)

@Composable
fun BottomNavBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(CardSurface)
    ) {
        // Subtle top shadow border
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(BorderColor)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            bottomNavItems.forEach { item ->
                val isSelected = currentRoute == item.route || (item.route == ScreenRoutes.Home.route && currentRoute == null)

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(PillShape)
                        .background(if (isSelected) TealLight else CardSurface)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onNavigate(item.route) },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        BiIcon(
                            name = if (isSelected) item.activeIconName else item.iconName,
                            size = 20.dp,
                            tint = if (isSelected) PrimaryTeal else TextSecondary
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = item.label,
                            fontFamily = InterFontFamily,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) PrimaryTeal else TextSecondary
                        )
                    }
                }
            }
        }
    }
}
