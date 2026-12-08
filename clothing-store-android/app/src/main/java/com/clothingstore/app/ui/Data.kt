package com.clothingstore.app.ui

import androidx.annotation.DrawableRes
import com.clothingstore.app.R

data class Product(
    val id: String,
    val name: String,
    val price: Int,
    val compareAt: Int?,
    val rating: Float,
    @DrawableRes val image: Int,
    val sizes: List<String>,
    val description: String
)

val products = listOf(
    Product(
        id = "gradient-graphic-tshirt",
        name = "Gradient Graphic T-shirt",
        price = 145,
        compareAt = null,
        rating = 4.5f,
        image = R.drawable.product_tshirt,
        sizes = listOf("S", "M", "L", "XL"),
        description = "A soft cotton tee with a faded gradient print, cut for an easy everyday fit."
    ),
    Product(
        id = "polo-tipping-details",
        name = "Polo with Tipping Details",
        price = 180,
        compareAt = null,
        rating = 4.5f,
        image = R.drawable.product_shirt,
        sizes = listOf("S", "M", "L", "XL"),
        description = "Piqué cotton polo with contrast tipping on the collar and cuffs."
    ),
    Product(
        id = "black-striped-tshirt",
        name = "Black Striped T-shirt",
        price = 120,
        compareAt = 160,
        rating = 5f,
        image = R.drawable.product_striped,
        sizes = listOf("S", "M", "L"),
        description = "A relaxed striped tee in heavyweight cotton with a straight hem."
    ),
    Product(
        id = "skinny-fit-jeans",
        name = "Skinny Fit Jeans",
        price = 240,
        compareAt = 260,
        rating = 3.5f,
        image = R.drawable.product_tshirt,
        sizes = listOf("30", "32", "34", "36"),
        description = "Stretch denim with a close fit through the leg and a mid-rise waist."
    ),
    Product(
        id = "tape-details-tshirt",
        name = "T-shirt with Tape Details",
        price = 120,
        compareAt = null,
        rating = 4.5f,
        image = R.drawable.product_striped,
        sizes = listOf("S", "M", "L"),
        description = "Tonal tape detailing along the shoulders, finished with a ribbed neck."
    ),
    Product(
        id = "vertical-striped-shirt",
        name = "Vertical Striped Shirt",
        price = 212,
        compareAt = 232,
        rating = 5f,
        image = R.drawable.product_shirt,
        sizes = listOf("S", "M", "L", "XL"),
        description = "A crisp poplin shirt with a fine vertical stripe and a regular collar."
    ),
    Product(
        id = "checkered-shirt",
        name = "Checkered Shirt",
        price = 180,
        compareAt = null,
        rating = 4.5f,
        image = R.drawable.product_tshirt,
        sizes = listOf("S", "M", "L"),
        description = "Brushed flannel check with a soft hand feel and a boxy silhouette."
    ),
    Product(
        id = "sleeve-striped-tshirt",
        name = "Sleeve Striped T-shirt",
        price = 130,
        compareAt = 160,
        rating = 4.5f,
        image = R.drawable.product_striped,
        sizes = listOf("S", "M", "L"),
        description = "Contrast sleeve stripes on a clean cotton body, made for layering."
    )
)

fun findProduct(id: String): Product? = products.firstOrNull { it.id == id }
