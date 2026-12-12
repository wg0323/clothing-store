package com.clothingstore.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.clothingstore.app.BuildConfig
import com.clothingstore.app.data.AppContainer
import com.clothingstore.app.data.ApiException
import com.clothingstore.app.ui.theme.Danger
import com.clothingstore.app.ui.theme.Muted
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(container: AppContainer, onLoggedIn: () -> Unit) {
    var username by rememberSaveable { mutableStateOf(if (BuildConfig.DEBUG) "alice" else "") }
    var password by rememberSaveable { mutableStateOf(if (BuildConfig.DEBUG) "Alice@123456" else "") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    fun submit() {
        if (loading) {
            return
        }
        if (username.isBlank() || password.isBlank()) {
            error = "Enter your username and password"
            return
        }
        focusManager.clearFocus()
        loading = true
        error = null
        scope.launch {
            try {
                container.authRepository.login(username, password)
                onLoggedIn()
            } catch (exception: ApiException) {
                error = when (exception.code) {
                    40104 -> "Incorrect username or password"
                    40105 -> "This account has been disabled"
                    40111 -> "Too many attempts. Try again later."
                    else -> exception.message
                }
            } catch (exception: Exception) {
                error = "Cannot reach the server. Check the backend address."
            } finally {
                loading = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(32.dp))
        Text(
            text = "SHOP.CO",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Black
        )
        Spacer(Modifier.height(56.dp))
        Text(text = "Login", style = MaterialTheme.typography.displayLarge)
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Sign in to the app with your account. After that you can scan a code on the website to sign in there.",
            style = MaterialTheme.typography.bodyMedium,
            color = Muted
        )
        Spacer(Modifier.height(32.dp))
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { submit() }),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )
        if (error != null) {
            Spacer(Modifier.height(12.dp))
            Text(text = error!!, color = Danger, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(24.dp))
        PillButton(
            text = "Login",
            onClick = { submit() },
            modifier = Modifier.fillMaxWidth(),
            loading = loading
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Demo account: alice / Alice@123456",
            style = MaterialTheme.typography.bodySmall,
            color = Muted,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        )
        Spacer(Modifier.height(32.dp))
    }
}
