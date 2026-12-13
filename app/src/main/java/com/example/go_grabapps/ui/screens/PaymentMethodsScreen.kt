package com.example.go_grabapps.ui.screens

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.go_grabapps.model.PaymentOption
import com.example.go_grabapps.ui.components.*
import com.example.go_grabapps.ui.theme.*
import com.example.go_grabapps.viewmodel.CartViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentMethodsScreen(
    viewModel: CartViewModel,
    onBackClick: () -> Unit
) {
    val methods by viewModel.paymentMethods.collectAsState()
    var methodToRemove by remember { mutableStateOf<PaymentOption?>(null) }
    var showAddSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Payment Methods",
                onBackClick = onBackClick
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
            if (methods.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No payment methods added yet",
                        fontFamily = InterFontFamily,
                        fontSize = 15.sp,
                        color = TextSecondary
                    )
                }
            } else {
                methods.forEach { method ->
                    PaymentMethodCard(
                        method = method,
                        onRemoveClick = { methodToRemove = method }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Add Payment Method Outlined Button
            SecondaryButton(
                text = "+ Add Payment Method",
                onClick = { showAddSheet = true }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Remove Confirmation Dialog
        methodToRemove?.let { method ->
            AlertDialog(
                onDismissRequest = { methodToRemove = null },
                containerColor = PrimaryDark,
                title = {
                    Text(
                        text = "Remove Payment Method",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = CardSurface
                    )
                },
                text = {
                    Text(
                        text = "Are you sure you want to remove '${method.title}' from your saved payment methods?",
                        fontFamily = InterFontFamily,
                        fontSize = 14.sp,
                        color = CreamBackground
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.removePaymentMethod(method.id)
                            methodToRemove = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                    ) {
                        Text(
                            text = "Remove",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = CardSurface
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = { methodToRemove = null }) {
                        Text(
                            text = "Cancel",
                            fontFamily = InterFontFamily,
                            color = TanText
                        )
                    }
                }
            )
        }

        // Add Payment Method Bottom Sheet
        if (showAddSheet) {
            ModalBottomSheet(
                onDismissRequest = { showAddSheet = false },
                containerColor = PrimaryDark,
                shape = BottomSheetShape
            ) {
                AddPaymentSheetContent(
                    onAdd = { title, subtitle, icon ->
                        viewModel.addPaymentMethod(title, subtitle, icon)
                        showAddSheet = false
                    }
                )
            }
        }
    }
}

@Composable
private fun PaymentMethodCard(
    method: PaymentOption,
    onRemoveClick: () -> Unit
) {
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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SageLight),
                    contentAlignment = Alignment.Center
                ) {
                    BiIcon(name = method.iconName, size = 20.dp, tint = PrimaryTeal)
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = method.title,
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        )

                        if (method.title.equals("GoPay", ignoreCase = true)) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(PillShape)
                                    .background(TealLight)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Default",
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = PrimaryTeal
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = method.subtitle,
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }

            Text(
                text = "Remove",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = DangerRed,
                modifier = Modifier
                    .clickable(onClick = onRemoveClick)
                    .padding(4.dp)
            )
        }
    }
}

@Composable
private fun AddPaymentSheetContent(
    onAdd: (String, String, String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
    ) {
        Text(
            text = "Add Payment Method",
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = CardSurface
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Option 1: GoPay
        AddPaymentOptionRow("GoPay Account", "Connect via +62 mobile number", "wallet2") {
            onAdd("GoPay Wallet", "Connected as +62 812-9876-5432", "wallet2")
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Option 2: Bank Account
        AddPaymentOptionRow("Bank Virtual Account", "Mandiri, BCA, BRI or BNI", "bank") {
            onAdd("Bank Account", "Account ending in **** 4321", "bank")
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Option 3: Credit/Debit Card
        AddPaymentOptionRow("Credit or Debit Card", "Visa or Mastercard", "credit-card") {
            onAdd("Debit Card", "Card ending in **** 8812 · Exp 11/28", "credit-card")
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun AddPaymentOptionRow(
    title: String,
    subtitle: String,
    iconName: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .background(CreamBackground)
            .border(1.dp, BorderColor, CardShape)
            .clickable(onClick = onClick)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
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
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = TextPrimary
                    )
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
}
