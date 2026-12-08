package com.clothingstore.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.clothingstore.app.data.AppContainer
import com.clothingstore.app.ui.theme.Ink
import kotlinx.coroutines.launch

@Composable
fun AppNav(container: AppContainer) {
    val navController = rememberNavController()
    val session by container.authRepository.session.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var booting by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        container.authRepository.restore()
        booting = false
    }

    if (booting) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Ink)
        }
        return
    }

    NavHost(
        navController = navController,
        startDestination = if (session == null) "login" else "home"
    ) {
        composable("login") {
            LoginScreen(container) {
                navController.navigate("home") {
                    popUpTo("login") { inclusive = true }
                }
            }
        }
        composable("home") {
            HomeScreen(
                nickname = session?.nickname ?: "there",
                onScan = { navController.navigate("scan") },
                onProfile = { navController.navigate("profile") },
                onProduct = { id -> navController.navigate("detail/$id") },
                onCart = { navController.navigate("checkout") }
            )
        }
        composable("detail/{id}") { entry ->
            val product = findProduct(entry.arguments?.getString("id") ?: "")
            if (product == null) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "Product not found", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(16.dp))
                    OutlinePillButton("Back", { navController.popBackStack() })
                }
            } else {
                DetailScreen(product) { navController.popBackStack() }
            }
        }
        composable("checkout") {
            CheckoutScreen { navController.popBackStack() }
        }
        composable("profile") {
            ProfileScreen(
                nickname = session?.nickname ?: "",
                username = session?.username ?: "",
                onScan = { navController.navigate("scan") },
                onLogout = {
                    scope.launch {
                        container.authRepository.logout()
                        navController.navigate("login") {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }
                }
            )
        }
        composable("scan") {
            ScanScreen(
                container = container,
                nickname = session?.nickname ?: "",
                onBack = { navController.popBackStack() },
                onDone = { navController.popBackStack() }
            )
        }
    }
}
