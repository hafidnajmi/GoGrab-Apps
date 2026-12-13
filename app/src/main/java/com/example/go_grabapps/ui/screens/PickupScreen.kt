package com.example.go_grabapps.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.go_grabapps.data.MockData
import com.example.go_grabapps.navigation.ScreenRoutes
import com.example.go_grabapps.ui.components.AppTopBar
import com.example.go_grabapps.ui.components.BiIcon
import com.example.go_grabapps.ui.components.PillChip
import com.example.go_grabapps.ui.theme.*
import com.example.go_grabapps.viewmodel.CartViewModel

@Composable
fun PickupScreen(
    viewModel: CartViewModel,
    onNavigate: (String) -> Unit,
    onBackClick: () -> Unit
) {
    val selectedOutlet by viewModel.selectedOutlet.collectAsState()
    val outlets by viewModel.outlets.collectAsState()
    val pickupDay by viewModel.pickupDay.collectAsState()
    val pickupTimeSlot by viewModel.pickupTimeSlot.collectAsState()

    val timeSlots = MockData.pickupTimeSlots

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Pickup Details",
                onBackClick = onBackClick
            )
        },
        bottomBar = {
            // Sticky Button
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
                        .background(PrimaryDark)
                        .clickable { onNavigate(ScreenRoutes.Payment.route) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Continue to Payment",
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
                .padding(horizontal = Dimens.ScreenPaddingHorizontal, vertical = 16.dp)
        ) {
            // Section 1: Pickup Outlet
            Text(
                text = "Pickup Outlet",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Select your preferred campus counter location",
                fontFamily = InterFontFamily,
                fontSize = 13.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            outlets.forEach { outlet ->
                val isSelected = outlet.id == selectedOutlet.id

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clip(CardShape)
                        .background(CardSurface)
                        .border(
                            if (isSelected) 2.dp else 1.dp,
                            if (isSelected) PrimaryTeal else BorderColor,
                            CardShape
                        )
                        .clickable { viewModel.selectOutlet(outlet.id) }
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
                            BiIcon(
                                name = "geo-alt-fill",
                                size = 20.dp,
                                tint = if (isSelected) PrimaryTeal else TextSecondary
                            )
                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = outlet.name,
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = TextPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = outlet.address,
                                    fontFamily = InterFontFamily,
                                    fontSize = 12.sp,
                                    color = TextSecondary
                                )
                            }
                        }

                        if (isSelected) {
                            BiIcon(name = "check-circle-fill", size = 20.dp, tint = PrimaryTeal)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section 2: Pickup Time
            Text(
                text = "Pickup Time",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Choose when you want to collect your order",
                fontFamily = InterFontFamily,
                fontSize = 13.sp,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Day toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf("Today", "Tomorrow Morning").forEach { day ->
                    PillChip(
                        text = day,
                        isSelected = pickupDay == day,
                        onClick = { viewModel.selectPickupDay(day) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Time Slots Grid/Row
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                timeSlots.chunked(2).forEach { chunk ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        chunk.forEach { slot ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                            ) {
                                PillChip(
                                    text = slot,
                                    isSelected = pickupTimeSlot == slot,
                                    onClick = { viewModel.selectPickupTimeSlot(slot) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                        if (chunk.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun PickupScreenPreview() {
    GoGrabTheme {
        PickupScreen(
            viewModel = CartViewModel(),
            onNavigate = {},
            onBackClick = {}
        )
    }
}
