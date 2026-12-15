package com.example.onlineshop.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.onlineshop.domain.model.*
import com.example.onlineshop.ui.theme.OnlineShopTheme
import java.math.BigDecimal
@Composable
fun LoginScreen(
    user: String, onUser: (String) -> Unit, password: String,
    onPassword: (String) -> Unit, busy: Boolean, onLogin: () -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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

