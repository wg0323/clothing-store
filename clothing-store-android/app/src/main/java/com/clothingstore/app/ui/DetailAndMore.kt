package com.clothingstore.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.clothingstore.app.ui.theme.Danger
import com.clothingstore.app.ui.theme.DiscountSurface
import com.clothingstore.app.ui.theme.Ink
import com.clothingstore.app.ui.theme.Muted
import com.clothingstore.app.ui.theme.Paper
import com.clothingstore.app.ui.theme.SurfaceSoftAlt
import kotlinx.coroutines.launch

@Composable
fun DetailScreen(product: Product, onBack: () -> Unit) {
    var size by remember { mutableStateOf(product.sizes.getOrNull(1) ?: product.sizes.firstOrNull() ?: "M") }
    var quantity by remember { mutableIntStateOf(1) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = Paper,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Box {
                Image(
                    painter = painterResource(product.image),
                    contentDescription = product.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                )
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .padding(12.dp)
                        .size(40.dp)
                        .background(Paper, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Ink
                    )
                }
            }

            Column(Modifier.padding(20.dp)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.headlineLarge
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RatingStars(product.rating, size = 16)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${product.rating}/5",
                        style = MaterialTheme.typography.bodySmall,
                        color = Muted
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$${product.price}",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    if (product.compareAt != null) {
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "$${product.compareAt}",
                            style = MaterialTheme.typography.titleLarge,
                            color = Muted,
                            textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .background(DiscountSurface, RoundedCornerShape(62.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "-${((1 - product.price.toFloat() / product.compareAt) * 100).toInt()}%",
                                color = Danger,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = product.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Muted
                )
                Spacer(Modifier.height(22.dp))
                Divider()
                Spacer(Modifier.height(18.dp))
                Text(
                    text = "CHOOSE SIZE",
                    style = MaterialTheme.typography.bodySmall,
                    color = Muted
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    product.sizes.forEach { item ->
                        val selected = item == size
                        Box(
                            modifier = Modifier
                                .background(
                                    if (selected) Ink else SurfaceSoftAlt,
                                    RoundedCornerShape(62.dp)
                                )
                                .clickable { size = item }
                                .padding(horizontal = 18.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = item,
                                color = if (selected) Paper else Ink,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuantityStepper(quantity = quantity, onChange = { quantity = it })
                    PillButton(
                        text = "Add to Cart",
                        onClick = {
                            scope.launch {
                                snackbarHostState.showSnackbar("Added to cart (static demo)")
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun CheckoutScreen(onBack: () -> Unit) {
    val items = listOf(products[0] to 1, products[2] to 2)
    val subtotal = items.sumOf { it.first.price * it.second }
    val discount = (subtotal * 0.1).toInt()
    val delivery = 15
    val total = subtotal - discount + delivery
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = Paper,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
                Text(
                    text = "Your cart",
                    style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }
            Spacer(Modifier.height(12.dp))

            items.forEach { (product, count) ->
                Row(Modifier.padding(vertical = 10.dp)) {
                    Image(
                        painter = painterResource(product.image),
                        contentDescription = product.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(88.dp)
                            .background(SurfaceSoftAlt, RoundedCornerShape(16.dp))
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = product.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Size: ${product.sizes.getOrNull(1) ?: "M"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Muted
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "$${product.price}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.weight(1f))
                            Text(
                                text = "x$count",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Muted
                            )
                        }
                    }
                }
                Divider()
            }

            Spacer(Modifier.height(20.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceSoftAlt, RoundedCornerShape(20.dp))
                    .padding(20.dp)
            ) {
                SummaryRow("Subtotal", "$$subtotal")
                Spacer(Modifier.height(10.dp))
                SummaryRow("Discount (-10%)", "-$$discount", valueColor = Danger)
                Spacer(Modifier.height(10.dp))
                SummaryRow("Delivery Fee", "$$delivery")
                Spacer(Modifier.height(14.dp))
                Divider()
                Spacer(Modifier.height(14.dp))
                SummaryRow("Total", "$$total", emphasized = true)
            }
            Spacer(Modifier.height(20.dp))
            PillButton(
                text = "Place Order",
                onClick = {
                    scope.launch { snackbarHostState.showSnackbar("Static demo: no payment flow") }
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = Ink,
    emphasized: Boolean = false
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            text = label,
            style = if (emphasized) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = if (emphasized) Ink else Muted
        )
        Text(
            text = value,
            style = if (emphasized) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyMedium,
            color = valueColor,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ProfileScreen(
    nickname: String,
    username: String,
    onScan: () -> Unit,
    onLogout: () -> Unit
) {
    Scaffold(containerColor = Paper) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(24.dp))
            Text(text = "Profile", style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(24.dp))
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(Ink, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = nickname.take(1).uppercase(),
                    color = Paper,
                    style = MaterialTheme.typography.headlineMedium
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(text = nickname, style = MaterialTheme.typography.titleLarge)
            Text(text = "@$username", style = MaterialTheme.typography.bodyMedium, color = Muted)
            Spacer(Modifier.height(32.dp))
            Divider()
            Spacer(Modifier.height(20.dp))
            Text(
                text = "Sign in on the web",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Open the scanner and point it at the QR code on the sign-in page.",
                style = MaterialTheme.typography.bodyMedium,
                color = Muted
            )
            Spacer(Modifier.height(14.dp))
            PillButton(text = "Scan a QR code", onClick = onScan, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(28.dp))
            OutlinePillButton(text = "Sign out", onClick = onLogout, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(24.dp))
        }
    }
}
