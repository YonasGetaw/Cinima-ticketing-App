package com.example.cinetix.presentation.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.LaunchedEffect
import com.example.cinetix.core.components.CineTixIconButton
import com.example.cinetix.core.components.CineTixLogo
import com.example.cinetix.core.components.CineTixTextField
import com.example.cinetix.core.components.PrimaryButton
import com.example.cinetix.core.theme.extendedColors
import kotlinx.coroutines.delay

@Composable
fun SignUpScreen(
    onSignUpClick: (fullName: String, phoneNumber: String, password: String) -> Unit,
    uiState: AuthUiState,
    onSignUpSuccess: () -> Unit,
    onNavigateLogin: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = MaterialTheme.extendedColors

    var fullName by remember { mutableStateOf("") }
    var useEmailAuth by remember { mutableStateOf(true) }
    var emailInput by remember { mutableStateOf("") }
    var phoneInput by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var acceptTerms by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val isLoading = uiState is AuthUiState.Loading

    LaunchedEffect(uiState) {
        when (uiState) {
            is AuthUiState.Success -> {
                delay(300)
                onSignUpSuccess()
            }
            is AuthUiState.Error -> {
                errorMessage = uiState.message
            }
            else -> {}
        }
    }

    fun validateAndRegister() {
        errorMessage = null
        val identifier = (if (useEmailAuth) emailInput else phoneInput).trim()
        if (fullName.trim().isEmpty()) {
            errorMessage = "Please enter your full name."
            return
        }
        if (useEmailAuth) {
            if (identifier.isEmpty() || !identifier.contains("@")) {
                errorMessage = "Please enter a valid email address."
                return
            }
        } else {
            if (identifier.isEmpty()) {
                errorMessage = "Please enter your phone number."
                return
            }
        }
        if (password.length < 6) {
            errorMessage = "Password must be at least 6 characters."
            return
        }
        if (password != confirmPassword) {
            errorMessage = "Passwords do not match."
            return
        }
        if (!acceptTerms) {
            errorMessage = "You must accept the Terms of Service."
            return
        }

        onSignUpClick(fullName.trim(), identifier, password)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CineTixIconButton(
                icon = Icons.AutoMirrored.Filled.ArrowBack,
                onClick = onBackClick,
                contentDescription = "Back"
            )
            CineTixLogo(iconSize = 24.dp)
            Spacer(modifier = Modifier.size(40.dp))
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Create Account",
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Join CineTix to book tickets and snacks easily.",
                style = MaterialTheme.typography.bodyMedium,
                color = extendedColors.onSurfaceMuted
            )
        }

        if (errorMessage != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(extendedColors.error.copy(alpha = 0.15f))
                    .border(1.dp, extendedColors.error, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Error,
                    contentDescription = null,
                    tint = extendedColors.error,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = errorMessage!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = extendedColors.error
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, extendedColors.border, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CineTixTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = "Full Name",
                placeholder = "Abebe Bikila"
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(extendedColors.surfaceSecondary)
                    .border(1.dp, extendedColors.border, RoundedCornerShape(10.dp))
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(true to "Email", false to "Phone Number").forEach { (isEmailOption, title) ->
                    val selected = useEmailAuth == isEmailOption
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) extendedColors.goldPrimary else extendedColors.surfaceSecondary)
                            .clickable {
                                useEmailAuth = isEmailOption
                                errorMessage = null
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else extendedColors.onSurfaceMuted
                        )
                    }
                }
            }

            if (useEmailAuth) {
                CineTixTextField(
                    value = emailInput,
                    onValueChange = { emailInput = it },
                    label = "Email Address",
                    placeholder = "name@example.com",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )
            } else {
                CineTixTextField(
                    value = phoneInput,
                    onValueChange = { phoneInput = it },
                    label = "Phone Number",
                    placeholder = "0911 234 567",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
            }

            CineTixTextField(
                value = password,
                onValueChange = { password = it },
                label = "Password",
                placeholder = "Create a password",
                isPassword = true
            )

            CineTixTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = "Confirm Password",
                placeholder = "Re-enter your password",
                isPassword = true
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { acceptTerms = !acceptTerms }
            ) {
                Checkbox(
                    checked = acceptTerms,
                    onCheckedChange = { acceptTerms = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = extendedColors.goldPrimary,
                        checkmarkColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
                Text(
                    text = "I agree to CineTix Terms & Privacy Policy",
                    style = MaterialTheme.typography.bodySmall,
                    color = extendedColors.onSurfaceMuted
                )
            }

            PrimaryButton(
                text = "Sign Up",
                onClick = { validateAndRegister() },
                isLoading = isLoading
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Already have an account? ",
                style = MaterialTheme.typography.bodyMedium,
                color = extendedColors.onSurfaceMuted
            )
            Text(
                text = "Sign In",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = extendedColors.goldPrimary,
                modifier = Modifier.clickable(onClick = onNavigateLogin)
            )
        }
    }
}
