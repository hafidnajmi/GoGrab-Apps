package com.example.go_grabapps.ui.screens

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.go_grabapps.navigation.ScreenRoutes
import com.example.go_grabapps.ui.components.AppTopBar
import com.example.go_grabapps.ui.components.BiIcon
import com.example.go_grabapps.ui.theme.*
import com.example.go_grabapps.viewmodel.AuthViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ForgotPasswordScreen(
    authViewModel: AuthViewModel,
    onNavigate: (String) -> Unit,
    onBackClick: () -> Unit
) {
    var emailInput by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var isSubmitted by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Forgot Password",
                onBackClick = onBackClick
            )
        },
        containerColor = CreamBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = Dimens.ScreenPaddingHorizontal, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isSubmitted) {
                // Success State
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(TealLight),
                        contentAlignment = Alignment.Center
                    ) {
                        BiIcon(name = "check-circle-fill", size = 38.dp, tint = PrimaryTeal)
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Check your inbox",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "We've sent a password reset link to\n$emailInput",
                        fontFamily = InterFontFamily,
                        fontSize = 14.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    Button(
                        onClick = { onNavigate(ScreenRoutes.Login.route) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(Dimens.ButtonHeight),
                        shape = ButtonShape,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryDark)
                    ) {
                        Text(
                            text = "Back to Login",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = CardSurface
                        )
                    }
                }
            } else {
                // Form State
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Centered circle with envelope paper icon
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(TealLight),
                        contentAlignment = Alignment.Center
                    ) {
                        BiIcon(name = "envelope-paper-fill", size = 38.dp, tint = PrimaryTeal)
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "Reset your password",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = TextPrimary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Enter your student email and we'll send you a link to reset your password.",
                        fontFamily = InterFontFamily,
                        fontSize = 14.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    // Email Field
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Student Email",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = {
                                emailInput = it
                                emailError = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("name@student.president.ac.id", fontFamily = InterFontFamily, fontSize = 14.sp, color = TextSecondary) },
                            leadingIcon = {
                                BiIcon(name = "envelope-fill", size = 18.dp, tint = PrimaryTeal)
                            },
                            shape = ButtonShape,
                            isError = emailError != null,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Done
                            ),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PrimaryTeal,
                                unfocusedBorderColor = BorderColor,
                                errorBorderColor = DangerRed,
                                focusedContainerColor = CardSurface,
                                unfocusedContainerColor = CardSurface
                            )
                        )
                        if (emailError != null) {
                            Text(
                                text = emailError!!,
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp,
                                color = DangerRed,
                                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            val trimmed = emailInput.trim()
                            if (!Patterns.EMAIL_ADDRESS.matcher(trimmed).matches()) {
                                emailError = "Please enter a valid email address"
                            } else {
                                scope.launch {
                                    isLoading = true
                                    delay(1000)
                                    isLoading = false
                                    isSubmitted = true
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(Dimens.ButtonHeight),
                        enabled = !isLoading,
                        shape = ButtonShape,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryDark)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = CardSurface,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Send Reset Link",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = CardSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun ForgotPasswordScreenPreview() {
    GoGrabTheme {
        ForgotPasswordScreen(
            authViewModel = AuthViewModel(),
            onNavigate = {},
            onBackClick = {}
        )
    }
}
