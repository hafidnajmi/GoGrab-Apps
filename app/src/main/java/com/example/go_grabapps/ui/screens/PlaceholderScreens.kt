package com.example.go_grabapps.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.go_grabapps.ui.components.AppTopBar
import com.example.go_grabapps.ui.components.BiIcon
import com.example.go_grabapps.ui.theme.CreamBackground
import com.example.go_grabapps.ui.theme.InterFontFamily
import com.example.go_grabapps.ui.theme.PrimaryTeal
import com.example.go_grabapps.ui.theme.TextSecondary

@Composable
fun GenericPlaceholderScreen(
    title: String,
    iconName: String = "cup-hot",
    onBackClick: (() -> Unit)? = null,
    cartCount: Int = 0,
    onCartClick: (() -> Unit)? = null
) {
    Scaffold(
        topBar = {
            AppTopBar(
                title = title,
                onBackClick = onBackClick,
                cartBadgeCount = cartCount,
                onCartClick = onCartClick
            )
        },
        containerColor = CreamBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                BiIcon(name = iconName, size = 48.dp, tint = PrimaryTeal)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = title,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Screen content arriving in next prompt",
                    fontFamily = InterFontFamily,
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            }
        }
    }
}
