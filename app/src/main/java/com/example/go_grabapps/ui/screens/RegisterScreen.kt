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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.go_grabapps.navigation.ScreenRoutes
import com.example.go_grabapps.ui.components.AppTopBar
import com.example.go_grabapps.ui.components.BiIcon
import com.example.go_grabapps.ui.theme.*
import com.example.go_grabapps.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    authViewModel: AuthViewModel,
    onNavigate: (String) -> Unit,
    onBackClick: () -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var faculty by remember { mutableStateOf("Faculty of Business") }
    var isFacultyExpanded by remember { mutableStateOf(false) }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isConfirmPasswordVisible by remember { mutableStateOf(false) }
    var isTermsAccepted by remember { mutableStateOf(false) }

    var showSuccessDialog by remember { mutableStateOf(false) }

    val faculties = listOf(
        "Faculty of Business",
        "Faculty of Computer Science",
        "Faculty of Engineering",
        "Faculty of Humanities & Relations",
        "School of Law",
        "School of Medicine"
    )

    // Password strength computation
    val passwordStrength = when {
        password.length < 6 -> "Weak"
        password.length >= 8 && password.any { it.isDigit() } && password.any { it.isLetter() } -> "Strong"
        else -> "Medium"
    }

    val isValidEmail = Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()
    val isValidPhone = phone.trim().length in 9..13
    val isPasswordMatching = password.isNotBlank() && password == confirmPassword
    val isFormValid = fullName.isNotBlank() && isValidEmail && isValidPhone && password.length >= 6 && isPasswordMatching && isTermsAccepted

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Create Account",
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
            // Full Name
            Text("Full Name", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("e.g. Amira Santi", fontFamily = InterFontFamily, fontSize = 14.sp, color = TextSecondary) },
                leadingIcon = { BiIcon(name = "person-fill", size = 18.dp, tint = PrimaryTeal) },
                shape = ButtonShape,
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryTeal, unfocusedBorderColor = BorderColor, focusedContainerColor = CardSurface, unfocusedContainerColor = CardSurface)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Student Email
            Text("Student Email", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("name@student.president.ac.id", fontFamily = InterFontFamily, fontSize = 14.sp, color = TextSecondary) },
                leadingIcon = { BiIcon(name = "envelope-fill", size = 18.dp, tint = PrimaryTeal) },
                shape = ButtonShape,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryTeal, unfocusedBorderColor = BorderColor, focusedContainerColor = CardSurface, unfocusedContainerColor = CardSurface)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Phone Number
            Text("Phone Number", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("81298765432", fontFamily = InterFontFamily, fontSize = 14.sp, color = TextSecondary) },
                prefix = { Text("+62 ", fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary) },
                leadingIcon = { BiIcon(name = "telephone-fill", size = 18.dp, tint = PrimaryTeal) },
                shape = ButtonShape,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryTeal, unfocusedBorderColor = BorderColor, focusedContainerColor = CardSurface, unfocusedContainerColor = CardSurface)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Faculty Dropdown
            Text("Faculty", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            ExposedDropdownMenuBox(
                expanded = isFacultyExpanded,
                onExpandedChange = { isFacultyExpanded = !isFacultyExpanded }
            ) {
                OutlinedTextField(
                    value = faculty,
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    leadingIcon = { BiIcon(name = "mortarboard-fill", size = 18.dp, tint = PrimaryTeal) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isFacultyExpanded) },
                    shape = ButtonShape,
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryTeal, unfocusedBorderColor = BorderColor, focusedContainerColor = CardSurface, unfocusedContainerColor = CardSurface)
                )

                ExposedDropdownMenu(
                    expanded = isFacultyExpanded,
                    onDismissRequest = { isFacultyExpanded = false },
                    modifier = Modifier.background(CardSurface)
                ) {
                    faculties.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(item, fontFamily = InterFontFamily, fontSize = 14.sp) },
                            onClick = {
                                faculty = item
                                isFacultyExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Password
            Text("Password", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("At least 6 characters", fontFamily = InterFontFamily, fontSize = 14.sp, color = TextSecondary) },
                leadingIcon = { BiIcon(name = "lock-fill", size = 18.dp, tint = PrimaryTeal) },
                trailingIcon = {
                    Box(modifier = Modifier.clip(CircleShape).clickable { isPasswordVisible = !isPasswordVisible }.padding(8.dp)) {
                        BiIcon(name = if (isPasswordVisible) "eye-slash" else "eye", size = 18.dp, tint = TextSecondary)
                    }
                },
                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                shape = ButtonShape,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryTeal, unfocusedBorderColor = BorderColor, focusedContainerColor = CardSurface, unfocusedContainerColor = CardSurface)
            )

            // Password Strength Bar
            if (password.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val segments = when (passwordStrength) {
                        "Weak" -> 1
                        "Medium" -> 2
                        else -> 3
                    }
                    val barColor = when (passwordStrength) {
                        "Weak" -> DangerRed
                        "Medium" -> WarningOrange
                        else -> SuccessGreen
                    }

                    for (i in 1..3) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(if (i <= segments) barColor else BorderColor)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = passwordStrength,
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = barColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Confirm Password
            Text("Confirm Password", fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Re-enter your password", fontFamily = InterFontFamily, fontSize = 14.sp, color = TextSecondary) },
                leadingIcon = { BiIcon(name = "lock-fill", size = 18.dp, tint = PrimaryTeal) },
                trailingIcon = {
                    Box(modifier = Modifier.clip(CircleShape).clickable { isConfirmPasswordVisible = !isConfirmPasswordVisible }.padding(8.dp)) {
                        BiIcon(name = if (isConfirmPasswordVisible) "eye-slash" else "eye", size = 18.dp, tint = TextSecondary)
                    }
                },
                visualTransformation = if (isConfirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                shape = ButtonShape,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryTeal, unfocusedBorderColor = BorderColor, focusedContainerColor = CardSurface, unfocusedContainerColor = CardSurface)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Terms Checkbox Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isTermsAccepted = !isTermsAccepted },
                verticalAlignment = Alignment.CenterVertically
            ) {
                BiIcon(
                    name = if (isTermsAccepted) "check-square-fill" else "square",
                    size = 18.dp,
                    tint = if (isTermsAccepted) PrimaryTeal else TextSecondary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "I agree to the ",
                    fontFamily = InterFontFamily,
                    fontSize = 13.sp,
                    color = TextPrimary
                )
                Text(
                    text = "Terms & Privacy Policy",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = PrimaryTeal
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Create Account Button
            Button(
                onClick = { showSuccessDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(Dimens.ButtonHeight),
                enabled = isFormValid,
                shape = ButtonShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryDark,
                    contentColor = CardSurface,
                    disabledContainerColor = PrimaryDark.copy(alpha = 0.4f),
                    disabledContentColor = CardSurface.copy(alpha = 0.6f)
                )
            ) {
                Text(
                    text = "Create Account",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Footer Link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Already have an account? ", fontFamily = InterFontFamily, fontSize = 14.sp, color = TextSecondary)
                Text(
                    text = "Log In",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = PrimaryTeal,
                    modifier = Modifier.clickable { onNavigate(ScreenRoutes.Login.route) }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Success Dialog
        if (showSuccessDialog) {
            AlertDialog(
                onDismissRequest = { showSuccessDialog = false },
                containerColor = PrimaryDark,
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        BiIcon(name = "check-circle-fill", size = 24.dp, tint = PrimaryTeal)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Account Created!", fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = CardSurface)
                    }
                },
                text = {
                    Text("Your Go-Grab student account has been registered successfully. Please log in to continue.", fontFamily = InterFontFamily, fontSize = 14.sp, color = CreamBackground)
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showSuccessDialog = false
                            authViewModel.setEmail(email)
                            onNavigate(ScreenRoutes.Login.route)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryTeal)
                    ) {
                        Text("Go to Login", fontFamily = InterFontFamily, fontWeight = FontWeight.Bold, color = CardSurface)
                    }
                }
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
fun RegisterScreenPreview() {
    GoGrabTheme {
        RegisterScreen(
            authViewModel = AuthViewModel(),
            onNavigate = {},
            onBackClick = {}
        )
    }
}
