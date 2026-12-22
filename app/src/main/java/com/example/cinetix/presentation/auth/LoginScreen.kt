package com.example.cinetix.presentation.auth

import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.cinetix.BuildConfig
import com.example.cinetix.core.components.CineTixIconButton
import com.example.cinetix.core.components.CineTixLogo
import com.example.cinetix.core.components.CineTixTextField
import com.example.cinetix.core.components.PrimaryButton
import com.example.cinetix.core.components.SecondaryButton
import com.example.cinetix.core.theme.extendedColors
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import kotlinx.coroutines.delay

@Composable
fun LoginScreen(
    onLoginClick: (phoneOrEmail: String, password: String) -> Unit,
    onGoogleSignInClick: () -> Unit,
    onGoogleTokenReceived: (idToken: String, displayName: String?, email: String?) -> Unit,
    uiState: AuthUiState,
    onLoginSuccess: () -> Unit,
    onNavigateSignUp: () -> Unit,
    onNavigateForgotPassword: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extendedColors = MaterialTheme.extendedColors
    val context = LocalContext.current

    var useEmailAuth by remember { mutableStateOf(true) }
    var emailInput by remember { mutableStateOf("") }
    var phoneInput by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var rememberMe by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    val isLoading = uiState is AuthUiState.Loading

    val googleSignInOptions = remember {
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(BuildConfig.GOOGLE_WEB_CLIENT_ID)
            .requestEmail()
            .build()
    }
    val googleSignInClient = remember { GoogleSignIn.getClient(context, googleSignInOptions) }

    val googleLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            val idToken = account?.idToken
            if (idToken != null) {
                onGoogleTokenReceived(idToken, account.displayName, account.email)
            } else {
                errorMessage = "Could not retrieve Google ID Token."
            }
        } catch (e: ApiException) {
            Log.e("LoginScreen", "Google Sign-In ApiException status: ${e.statusCode}", e)
            if (e.statusCode == 12500 || e.statusCode == 10) {
                errorMessage = "Google Sign-In configuration error (Code ${e.statusCode}). Please verify SHA-1 in Google Cloud Console."
            } else {
                onGoogleSignInClick()
            }
        }
    }

    LaunchedEffect(uiState) {
        when (uiState) {
            is AuthUiState.Success -> {
                successMessage = "Signed in successfully! Welcome back."
                delay(300)
                onLoginSuccess()
            }
            is AuthUiState.Error -> {
                errorMessage = uiState.message
            }
            else -> {}
        }
    }

    fun validateAndSubmit() {
        errorMessage = null
        val trimmed = (if (useEmailAuth) emailInput else phoneInput).trim()
        if (trimmed.isEmpty() || password.isEmpty()) {
            errorMessage = if (useEmailAuth) {
                "Please enter both email and password."
            } else {
                "Please enter both phone number and password."
            }
            return
        }
        if (useEmailAuth && !trimmed.contains("@")) {
            errorMessage = "Please enter a valid email address."
            return
        }
        onLoginClick(trimmed, password)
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
                text = "Welcome Back!",
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Sign in to continue your cinema experience.",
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

        if (successMessage != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(extendedColors.success.copy(alpha = 0.15f))
                    .border(1.dp, extendedColors.success, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = extendedColors.success,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = successMessage!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = extendedColors.success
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
                placeholder = "Enter your password",
                isPassword = true
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { rememberMe = !rememberMe }
                ) {
                    Checkbox(
                        checked = rememberMe,
                        onCheckedChange = { rememberMe = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = extendedColors.goldPrimary,
                            checkmarkColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                    Text(
                        text = "Remember Me",
                        style = MaterialTheme.typography.bodySmall,
                        color = extendedColors.onSurfaceMuted
                    )
                }

                Text(
                    text = "Forgot Password?",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = extendedColors.goldPrimary,
                    modifier = Modifier.clickable(onClick = onNavigateForgotPassword)
                )
            }

            PrimaryButton(
                text = "Sign In",
                onClick = { validateAndSubmit() },
                isLoading = isLoading
            )
        }

        SecondaryButton(
            text = "Google Sign In",
            onClick = {
                googleLauncher.launch(googleSignInClient.signInIntent)
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Don't have an account? ",
                style = MaterialTheme.typography.bodyMedium,
                color = extendedColors.onSurfaceMuted
            )
            Text(
                text = "Create Account",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = extendedColors.goldPrimary,
                modifier = Modifier.clickable(onClick = onNavigateSignUp)
            )
        }
    }
}
