package com.example.onlineshop.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun LoginScreen(
    user: String, onUser: (String) -> Unit, password: String,
    onPassword: (String) -> Unit, busy: Boolean, onLogin: () -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(Modifier.height(20.dp))
        Text(
            "Online Shop",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Browse, choose, and order",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(14.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Sign in to shop", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                user,
                onUser,
                label = { Text("Username") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                password,
                onPassword,
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = onLogin,
                enabled = !busy,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Sign in") }
        }
    }
}

@Composable
fun MfaScreen(
    code: String, onCode: (String) -> Unit, busy: Boolean,
    onVerify: () -> Unit, onBack: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Verify your login", style = MaterialTheme.typography.titleLarge)
        Text("Enter the one-time code sent to your account.")
        OutlinedTextField(code, onCode, label = { Text("Verification code") }, singleLine = true)
        Button(onClick = onVerify, enabled = !busy && code.isNotBlank()) { Text("Verify") }
        TextButton(onClick = onBack) { Text("Back to sign in") }
    }
}

@Preview(name = "Sign in", showBackground = true)
@Composable
fun LoginScreenPreview() {
    PreviewScreen {
        LoginScreen("", {}, "", {}, false, {})
    }
}

@Preview(name = "Verification", showBackground = true)
@Composable
fun MfaScreenPreview() {
    PreviewScreen {
        MfaScreen("", {}, false, {}, {})
    }
}
