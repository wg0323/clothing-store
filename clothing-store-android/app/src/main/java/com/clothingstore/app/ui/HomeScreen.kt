package com.clothingstore.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.clothingstore.app.ui.theme.Ink
import com.clothingstore.app.ui.theme.Muted
import com.clothingstore.app.ui.theme.Paper
import com.clothingstore.app.ui.theme.SurfaceSoftAlt

@Composable
fun HomeScreen(
    nickname: String,
    onScan: () -> Unit,
    onProfile: () -> Unit,
    onProduct: (String) -> Unit,
    onCart: () -> Unit
) {
    var category by remember { mutableStateOf("Casual") }
    val categories = listOf("Casual", "Formal", "Party", "Gym")

    Scaffold(
        containerColor = Paper,
        bottomBar = {
            BottomBar(current = Tab.Home, onSelect = { tab ->
                when (tab) {
                    Tab.Cart -> onCart()
                    Tab.Profile -> onProfile()
                    Tab.Home -> Unit
                }
            })
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            item { ShopTopBar(onScan = onScan, onProfile = onProfile) }
            item {
                Column(Modifier.padding(horizontal = 20.dp)) {
                    Text(
                        text = "Hello, $nickname",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Find something that matches your style today.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Muted
                    )
                    Spacer(Modifier.height(18.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(SurfaceSoftAlt, RoundedCornerShape(62.dp))
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = Muted,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(text = "Search for clothes", color = Muted, style = MaterialTheme.typography.bodyMedium)
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { item ->
                            val selected = item == category
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(62.dp))
                                    .background(if (selected) Ink else SurfaceSoftAlt)
                                    .clickable { category = item }
                                    .padding(horizontal = 18.dp, vertical = 9.dp)
                            ) {
                                Text(
                                    text = item,
                                    color = if (selected) Paper else Ink,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(28.dp))
                }
            }
            item { SectionHeader("New Arrivals") }
            item { ProductGrid(products.take(4), onProduct) }
            item { SectionHeader("Top Selling") }
            item { ProductGrid(products.drop(4), onProduct) }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Black,
        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 16.dp)
    )
}

@Composable
private fun ProductGrid(items: List<Product>, onProduct: (String) -> Unit) {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        items.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                row.forEach { product ->
                    ProductCard(
                        product = product,
                        onClick = { onProduct(product.id) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (row.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
