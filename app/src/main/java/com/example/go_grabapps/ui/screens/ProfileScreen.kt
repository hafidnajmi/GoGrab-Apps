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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.go_grabapps.R
import com.example.go_grabapps.navigation.ScreenRoutes
import com.example.go_grabapps.ui.components.*
import com.example.go_grabapps.ui.theme.*
import com.example.go_grabapps.viewmodel.CartViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: CartViewModel,
    onNavigate: (String) -> Unit
) {
    val user by viewModel.user.collectAsState()
    val unreadCount = viewModel.unreadNotificationCount
    val completedOrderCount = viewModel.completedOrderCount

    var showEditBottomSheet by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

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
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Account Profile",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = TextPrimary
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
                currentRoute = ScreenRoutes.Profile.route,
                onNavigate = onNavigate
            )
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
            // 1. Profile Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CardShape)
                    .background(CardSurface)
                    .border(1.dp, BorderColor, CardShape)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    // Avatar Left (72dp)
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .border(1.dp, BorderColor, CircleShape)
                    ) {
                        Image(
                            painter = painterResource(id = user.avatarResId),
                            contentDescription = user.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = user.name,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = TextPrimary
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = user.email,
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = "${user.faculty} · ${user.tier} Tier",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = PrimaryTeal
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = user.phone,
                            fontFamily = InterFontFamily,
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }

                    // Edit button top-right
                    Text(
                        text = "Edit",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = PrimaryTeal,
                        modifier = Modifier
                            .clickable { showEditBottomSheet = true }
                            .padding(4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 2. Grouped Menu Card (5 rows with thin dividers)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CardShape)
                    .background(CardSurface)
                    .border(1.dp, BorderColor, CardShape)
            ) {
                Column {
                    ProfileMenuRow(
                        iconName = "gift",
                        title = "My Rewards & Digital Card",
                        subtitle = "${user.points} points (${user.tier})",
                        onClick = { onNavigate(ScreenRoutes.RewardsPoints.route) }
                    )
                    HorizontalDivider(color = BorderColor, modifier = Modifier.padding(horizontal = 16.dp))

                    ProfileMenuRow(
                        iconName = "receipt",
                        title = "Order History & Invoices",
                        subtitle = "$completedOrderCount orders completed",
                        onClick = { onNavigate(ScreenRoutes.OrderHistory.route) }
                    )
                    HorizontalDivider(color = BorderColor, modifier = Modifier.padding(horizontal = 16.dp))

                    ProfileMenuRow(
                        iconName = "credit-card-2-front",
                        title = "Payment Methods",
                        subtitle = "GoPay Connected",
                        onClick = { onNavigate(ScreenRoutes.PaymentMethods.route) }
                    )
                    HorizontalDivider(color = BorderColor, modifier = Modifier.padding(horizontal = 16.dp))

                    ProfileMenuRow(
                        iconName = "bell",
                        title = "Notification Center",
                        subtitle = if (unreadCount > 0) "$unreadCount unread updates" else "All caught up",
                        onClick = { onNavigate(ScreenRoutes.Notifications.route) }
                    )
                    HorizontalDivider(color = BorderColor, modifier = Modifier.padding(horizontal = 16.dp))

                    ProfileMenuRow(
                        iconName = "question-circle",
                        title = "Help & Student Support",
                        subtitle = "FAQ & Live Chat",
                        onClick = { onNavigate(ScreenRoutes.Help.route) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // 3. Log Out Button (2dp red border)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.ButtonHeight)
                    .clip(ButtonShape)
                    .background(CardSurface)
                    .border(2.dp, DangerRed, ButtonShape)
                    .clickable { showLogoutDialog = true },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Log Out",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = DangerRed
                )
            }

            Spacer(modifier = Modifier.height(80.dp))
        }

        // Edit Profile Bottom Sheet
        if (showEditBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showEditBottomSheet = false },
                containerColor = PrimaryDark,
                shape = BottomSheetShape
            ) {
                EditProfileSheetContent(
                    initialName = user.name,
                    initialEmail = user.email,
                    initialPhone = user.phone,
                    onSave = { name, email, phone ->
                        viewModel.updateUserProfile(name, email, phone)
                        showEditBottomSheet = false
                    }
                )
            }
        }

        // Log Out Confirmation Dialog
        if (showLogoutDialog) {
            AlertDialog(
                onDismissRequest = { showLogoutDialog = false },
                containerColor = PrimaryDark,
                title = {
                    Text(
                        text = "Log Out",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = CardSurface
                    )
                },
                text = {
                    Text(
                        text = "Are you sure you want to log out of Go-Grab Coffee Co.?",
                        fontFamily = InterFontFamily,
                        fontSize = 14.sp,
                        color = CreamBackground
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.logout()
                            showLogoutDialog = false
                            onNavigate(ScreenRoutes.Home.route)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                    ) {
                        Text(
                            text = "Log Out",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = CardSurface
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showLogoutDialog = false }) {
                        Text(
                            text = "Cancel",
                            fontFamily = InterFontFamily,
                            color = TanText
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun ProfileMenuRow(
    iconName: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(TealLight),
                contentAlignment = Alignment.Center
            ) {
                BiIcon(name = iconName, size = 18.dp, tint = PrimaryTeal)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = title,
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontFamily = InterFontFamily,
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }

        BiIcon(name = "chevron-right", size = 16.dp, tint = TextSecondary)
    }
}

@Composable
private fun EditProfileSheetContent(
    initialName: String,
    initialEmail: String,
    initialPhone: String,
    onSave: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var email by remember { mutableStateOf(initialEmail) }
    var phone by remember { mutableStateOf(initialPhone) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
    ) {
        Text(
            text = "Edit Profile",
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = CardSurface
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Name field
        Text(text = "Full Name", fontFamily = InterFontFamily, fontSize = 12.sp, color = CreamBackground)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryTeal,
                unfocusedBorderColor = BorderColor,
                focusedTextColor = CardSurface,
                unfocusedTextColor = CardSurface,
                focusedContainerColor = PrimaryDark,
                unfocusedContainerColor = PrimaryDark
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Email field
        Text(text = "Email Address", fontFamily = InterFontFamily, fontSize = 12.sp, color = CreamBackground)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryTeal,
                unfocusedBorderColor = BorderColor,
                focusedTextColor = CardSurface,
                unfocusedTextColor = CardSurface,
                focusedContainerColor = PrimaryDark,
                unfocusedContainerColor = PrimaryDark
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Phone field
        Text(text = "Phone Number", fontFamily = InterFontFamily, fontSize = 12.sp, color = CreamBackground)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryTeal,
                unfocusedBorderColor = BorderColor,
                focusedTextColor = CardSurface,
                unfocusedTextColor = CardSurface,
                focusedContainerColor = PrimaryDark,
                unfocusedContainerColor = PrimaryDark
            )
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { onSave(name, email, phone) },
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.ButtonHeight),
            shape = ButtonShape,
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
        ) {
            Text(
                text = "Save Changes",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = CardSurface
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun ProfileScreenPreview() {
    GoGrabTheme {
        ProfileScreen(
            viewModel = CartViewModel(),
            onNavigate = {}
        )
    }
}
