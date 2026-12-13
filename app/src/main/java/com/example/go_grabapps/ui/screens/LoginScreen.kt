package com.example.go_grabapps.ui.screens

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.go_grabapps.R
import com.example.go_grabapps.navigation.ScreenRoutes
import com.example.go_grabapps.ui.components.BiIcon
import com.example.go_grabapps.ui.theme.*
import com.example.go_grabapps.viewmodel.AuthViewModel
import com.example.go_grabapps.viewmodel.CartViewModel
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    cartViewModel: CartViewModel,
    onNavigate: (String) -> Unit
) {
    val email by authViewModel.email.collectAsState()
    val password by authViewModel.password.collectAsState()
    val isPasswordVisible by authViewModel.isPasswordVisible.collectAsState()
    val rememberMe by authViewModel.rememberMe.collectAsState()
    val isLoading by authViewModel.isLoading.collectAsState()
    val error by authViewModel.error.collectAsState()
    val emailError by authViewModel.emailError.collectAsState()
    val passwordError by authViewModel.passwordError.collectAsState()

    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Disable back button on Login (exit app instead of looping)
    BackHandler {
        (context as? Activity)?.finish()
    }

    // Entrance animation state
    var isVisible by remember { mutableStateOf(true) }

    Scaffold(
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
                .imePadding()
                .verticalScroll(rememberScrollState())
        ) {
            // 1. Hero Image Section (~36% of screen height)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            ) {
                // Real photo background
                Image(
                    painter = painterResource(id = R.drawable.img_promo_banner),
                    contentDescription = "Cozy Cafe Interior",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Dark green gradient overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    PrimaryDark.copy(alpha = 0.2f),
                                    PrimaryDark.copy(alpha = 0.85f)
                                )
                            )
                        )
                )

                // Official Logo at bottom-start
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 24.dp, bottom = 44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(CardSurface)
                        .border(1.dp, BorderColor, RoundedCornerShape(14.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_gograb_logo),
                        contentDescription = "Go-Grab Coffee Co. Logo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.height(38.dp)
                    )
                }
            }

            // 2. Overlapping White Form Card with Entrance Animation
            AnimatedVisibility(
                visible = isVisible,
                enter = slideInVertically(
                    initialOffsetY = { 40 },
                    animationSpec = tween(400)
                ) + fadeIn(animationSpec = tween(400))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = (-24).dp)
                        .padding(horizontal = Dimens.ScreenPaddingHorizontal)
                        .clip(RoundedCornerShape(24.dp))
                        .background(CardSurface)
                        .border(1.dp, BorderColor, RoundedCornerShape(24.dp))
                        .padding(20.dp)
                ) {
                    Column {
                        Text(
                            text = "Welcome back!",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            color = PrimaryDark
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Log in to pre-order your coffee before class.",
                            fontFamily = InterFontFamily,
                            fontSize = 14.sp,
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Student Email Field
                        Text(
                            text = "Username or Student Email",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        val isEmailInvalid = emailError != null || (error != null && email.isBlank())
                        OutlinedTextField(
                            value = email,
                            onValueChange = { authViewModel.setEmail(it) },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("admin or name@student.president.ac.id", fontFamily = InterFontFamily, fontSize = 14.sp, color = TextSecondary) },
                            leadingIcon = {
                                BiIcon(name = "envelope-fill", size = 18.dp, tint = if (isEmailInvalid) DangerRed else PrimaryTeal)
                            },
                            shape = ButtonShape,
                            isError = isEmailInvalid,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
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

                        Spacer(modifier = Modifier.height(14.dp))

                        // Password Field
                        Text(
                            text = "Password",
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        val isPasswordInvalid = passwordError != null || (error != null && password.isBlank())
                        OutlinedTextField(
                            value = password,
                            onValueChange = { authViewModel.setPassword(it) },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text("Enter your password", fontFamily = InterFontFamily, fontSize = 14.sp, color = TextSecondary) },
                            leadingIcon = {
                                BiIcon(name = "lock-fill", size = 18.dp, tint = if (isPasswordInvalid) DangerRed else PrimaryTeal)
                            },
                            trailingIcon = {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { authViewModel.togglePasswordVisibility() }
                                        .padding(8.dp)
                                ) {
                                    BiIcon(
                                        name = if (isPasswordVisible) "eye-slash" else "eye",
                                        size = 18.dp,
                                        tint = TextSecondary
                                    )
                                }
                            },
                            visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            shape = ButtonShape,
                            isError = isPasswordInvalid,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    keyboardController?.hide()
                                    authViewModel.login {
                                        onNavigate(ScreenRoutes.Home.route)
                                    }
                                }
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
                        if (passwordError != null) {
                            Text(
                                text = passwordError!!,
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp,
                                color = DangerRed,
                                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Checkbox Remember Me & Forgot Password Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable { authViewModel.toggleRememberMe() }
                            ) {
                                BiIcon(
                                    name = if (rememberMe) "check-square-fill" else "square",
                                    size = 18.dp,
                                    tint = if (rememberMe) PrimaryTeal else TextSecondary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Remember me",
                                    fontFamily = InterFontFamily,
                                    fontSize = 13.sp,
                                    color = TextPrimary
                                )
                            }

                            Text(
                                text = "Forgot password?",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = PrimaryTeal,
                                modifier = Modifier.clickable { onNavigate(ScreenRoutes.ForgotPassword.route) }
                            )
                        }

                        // General Error Text
                        if (error != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                BiIcon(name = "exclamation-circle-fill", size = 16.dp, tint = DangerRed)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = error!!,
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = DangerRed
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Spacer(modifier = Modifier.height(20.dp))

                        // Primary Button Log In
                        Button(
                            onClick = {
                                keyboardController?.hide()
                                authViewModel.login {
                                    onNavigate(ScreenRoutes.Home.route)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(Dimens.ButtonHeight),
                            enabled = !isLoading,
                            shape = ButtonShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryDark,
                                contentColor = CardSurface
                            )
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = CardSurface,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = "Log In",
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Divider Row "or continue with"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            HorizontalDivider(modifier = Modifier.weight(1f), color = BorderColor)
                            Text(
                                text = "  or continue with  ",
                                fontFamily = InterFontFamily,
                                fontSize = 12.sp,
                                color = TextSecondary
                            )
                            HorizontalDivider(modifier = Modifier.weight(1f), color = BorderColor)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Two Social Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(ButtonShape)
                                    .background(CardSurface)
                                    .border(1.dp, BorderColor, ButtonShape)
                                    .clickable {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Google sign-in coming soon!")
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    BiIcon(name = "google", size = 18.dp, tint = TextPrimary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Google",
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = TextPrimary
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(ButtonShape)
                                    .background(CardSurface)
                                    .border(1.dp, BorderColor, ButtonShape)
                                    .clickable {
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Apple sign-in coming soon!")
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    BiIcon(name = "apple", size = 18.dp, tint = TextPrimary)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Apple",
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Footer Text
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Don't have an account? ",
                    fontFamily = InterFontFamily,
                    fontSize = 14.sp,
                    color = TextSecondary
                )
                Text(
                    text = "Sign Up",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = PrimaryTeal,
                    modifier = Modifier.clickable { onNavigate(ScreenRoutes.Register.route) }
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun LoginScreenPreview() {
    GoGrabTheme {
        LoginScreen(
            authViewModel = viewModel(),
            cartViewModel = viewModel(),
            onNavigate = {}
        )
    }
}
