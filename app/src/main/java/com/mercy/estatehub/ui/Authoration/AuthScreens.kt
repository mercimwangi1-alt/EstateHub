package com.mercy.estatehub.ui.Authoration

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.mercy.estatehub.ui.components.EstateHubHeader
import com.mercy.estatehub.ui.components.PrimaryButton

@Composable
fun OnboardingScreen(
    onLogin: () -> Unit,
    onRegister: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "EstateHub",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(18.dp))

        Text(
            "Find a place to call home.",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(10.dp))

        Text(
            "Discover properties for rent or sale across Kenya. " +
                    "Compare your options, save favourites and connect with property agents."
        )

        Spacer(Modifier.height(35.dp))

        PrimaryButton(
            text = "Login",
            onClick = onLogin
        )

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = onRegister,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("Create account", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
fun LoginScreen(
    onLogin: (String, String) -> Unit,
    onForgotPassword: () -> Unit,
    onRegister: () -> Unit,
    loading: Boolean = false,
    errorMessage: String? = null
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        EstateHubHeader(
            title = "Welcome back",
            subtitle = "Login to continue to EstateHub."
        )

        Spacer(Modifier.height(25.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email address") },
            placeholder = { Text("e.g. admin@estatehub.com") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        TextButton(
            onClick = onForgotPassword,
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Forgot password?")
        }

        if (errorMessage != null) {
            Text(
                errorMessage,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        PrimaryButton(
            text = if (loading) "Signing in..." else "Login",
            onClick = { onLogin(email.trim(), password) },
            enabled = email.isNotBlank() && password.isNotBlank() && !loading
        )

        Spacer(Modifier.height(15.dp))

        TextButton(
            onClick = onRegister,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Don't have an account? Register")
        }

        Spacer(Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Role Login Tips:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                Text("• Admin: Email containing 'admin' (e.g. admin@estatehub.com)", style = MaterialTheme.typography.bodySmall)
                Text("• Agent: Email containing 'agent' (e.g. agent@estatehub.com)", style = MaterialTheme.typography.bodySmall)
                Text("• Seeker: Any other registered email", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun RegisterScreen(
    onRegister: (
        String,
        String,
        String,
        String,
        String
    ) -> Unit,
    onLogin: () -> Unit,
    loading: Boolean = false,
    errorMessage: String? = null
) {
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var role by remember { mutableStateOf("SEEKER") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        EstateHubHeader(
            title = "Create account",
            subtitle = "Join EstateHub today."
        )

        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = { Text("Full name") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email address") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone number") },
            modifier = Modifier.fillMaxWidth()
        )

        Text("Choose Account Type", fontWeight = FontWeight.SemiBold)

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = role == "SEEKER",
                    onClick = { role = "SEEKER" }
                )
                Text("Property Seeker")
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = role == "AGENT",
                    onClick = { role = "AGENT" }
                )
                Text("Agent / Property Owner")
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = role == "ADMIN",
                    onClick = { role = "ADMIN" }
                )
                Text("System Administrator (Admin)")
            }
        }

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password (minimum 6 characters)") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text("Confirm password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )

        if (password.isNotEmpty() &&
            confirmPassword.isNotEmpty() &&
            password != confirmPassword
        ) {
            Text(
                "Passwords do not match.",
                color = MaterialTheme.colorScheme.error
            )
        }

        if (errorMessage != null) {
            Text(
                errorMessage,
                color = MaterialTheme.colorScheme.error
            )
        }

        PrimaryButton(
            text = if (loading) "Creating account..." else "Register",
            onClick = {
                onRegister(
                    fullName.trim(),
                    email.trim(),
                    phone.trim(),
                    password,
                    role
                )
            },
            enabled = fullName.isNotBlank() &&
                    email.isNotBlank() &&
                    phone.isNotBlank() &&
                    password.length >= 6 &&
                    password == confirmPassword &&
                    !loading
        )

        TextButton(
            onClick = onLogin,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Already have an account? Login")
        }
    }
}

@Composable
fun ForgotPasswordScreen(
    onSendResetLink: (String) -> Unit,
    onBackToLogin: () -> Unit,
    loading: Boolean = false,
    message: String? = null
) {
    var email by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        EstateHubHeader(
            title = "Forgot password?",
            subtitle = "Enter your email address to receive a password reset link."
        )

        Spacer(Modifier.height(25.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email address") },
            modifier = Modifier.fillMaxWidth()
        )

        if (message != null) {
            Spacer(Modifier.height(12.dp))
            Text(message)
        }

        Spacer(Modifier.height(15.dp))

        PrimaryButton(
            text = if (loading) "Sending..." else "Send reset link",
            onClick = { onSendResetLink(email.trim()) },
            enabled = email.isNotBlank() && !loading
        )

        TextButton(
            onClick = onBackToLogin,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Back to login")
        }
    }
}
