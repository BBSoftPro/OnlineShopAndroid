package com.example.onlineshop.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun MoreScreen(
    onCartOrders: () -> Unit,
    onProfile: () -> Unit,
    onSettings: () -> Unit,
    onLogout: () -> Unit
) {
    Column {
        Text("More", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        ListItem(
            headlineContent = { Text("Cart & Orders") },
            modifier = Modifier.clickable(onClick = onCartOrders)
        )
        HorizontalDivider()
        ListItem(
            headlineContent = { Text("Profile") },
            modifier = Modifier.clickable(onClick = onProfile)
        )
        HorizontalDivider()
        ListItem(
            headlineContent = { Text("Settings") },
            modifier = Modifier.clickable(onClick = onSettings)
        )
        HorizontalDivider()
        ListItem(
            headlineContent = { Text("Log out") },
            modifier = Modifier.clickable(onClick = onLogout)
        )
    }
}

@Composable
fun ProfileScreen(username: String, onBack: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onBack) { Text("‹ More") }
        Text("Profile", style = MaterialTheme.typography.titleLarge)
        Text("Username", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(username, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun SettingsScreen(
    darkTheme: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    mfaEnabled: Boolean?,
    busy: Boolean,
    onMfaChange: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onBack) { Text("‹ More") }
        Text("Settings", style = MaterialTheme.typography.titleLarge)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Dark mode")
            Switch(checked = darkTheme, onCheckedChange = onDarkThemeChange)
        }
        HorizontalDivider()
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Two-factor authentication")
                Text(
                    "Require a verification code at sign in",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = mfaEnabled == true,
                onCheckedChange = onMfaChange,
                enabled = mfaEnabled != null && !busy
            )
        }
    }
}

@Composable
fun MfaSettingsScreen(
    enable: Boolean,
    code: String,
    onCodeChange: (String) -> Unit,
    busy: Boolean,
    onVerify: () -> Unit,
    onBack: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onBack) { Text("‹ Settings") }
        Text(
            if (enable) "Enable two-factor authentication" else "Disable two-factor authentication",
            style = MaterialTheme.typography.titleLarge
        )
        Text("Enter the verification code to confirm this change.")
        OutlinedTextField(
            code,
            onCodeChange,
            label = { Text("Verification code") },
            singleLine = true
        )
        Button(onClick = onVerify, enabled = !busy && code.isNotBlank()) { Text("Confirm") }
    }
}

@Preview(name = "More", showBackground = true)
@Composable
fun MoreScreenPreview() {
    PreviewScreen {
        MoreScreen({}, {}, {}, {})
    }
}

@Preview(name = "Profile", showBackground = true)
@Composable
fun ProfileScreenPreview() {
    PreviewScreen {
        ProfileScreen("shop-user", {})
    }
}

@Preview(name = "Settings", showBackground = true)
@Composable
fun SettingsScreenPreview() {
    PreviewScreen {
        SettingsScreen(false, {}, false, false, {}, {})
    }
}

@Preview(name = "MFA settings", showBackground = true)
@Composable
fun MfaSettingsScreenPreview() {
    PreviewScreen {
        MfaSettingsScreen(true, "", {}, false, {}, {})
    }
}
