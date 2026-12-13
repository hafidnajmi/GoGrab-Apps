package com.example.go_grabapps.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.go_grabapps.ui.theme.CardSurface
import com.example.go_grabapps.ui.theme.InterFontFamily
import com.example.go_grabapps.ui.theme.TextPrimary

@Composable
fun AppTopBar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    cartBadgeCount: Int = 0,
    onCartClick: (() -> Unit)? = null,
    actionIcon: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(CardSurface)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            if (onBackClick != null) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable { onBackClick() },
                    contentAlignment = Alignment.Center
                ) {
                    BiIcon(name = "arrow-left", size = 20.dp, tint = TextPrimary)
                }
                Spacer(modifier = Modifier.width(12.dp))
            }

            Text(
                text = title,
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = TextPrimary
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (actionIcon != null) {
                actionIcon()
            } else if (onCartClick != null) {
                CartBadgeIcon(count = cartBadgeCount, onClick = onCartClick)
            }
        }
    }
}
