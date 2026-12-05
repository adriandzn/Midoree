package com.example.midori

import java.io.Serializable

// ============================================================================
// Easily editable option prices configuration
// ============================================================================
object OptionPrices {
    var SIZE_REGULAR_EXTRA: Double = 0.0
    var SIZE_LARGE_EXTRA: Double = 30.0

    var ADDON_EXTRA_MATCHA_PRICE: Double = 40.0
    var ADDON_CREAM_FOAM_PRICE: Double = 40.0

    var MILK_FRESH_EXTRA: Double = 0.0
    var MILK_OAT_EXTRA: Double = 0.0
}

// ============================================================================
// Cart Item Model
// ============================================================================
data class CartItem(
    val foodName: String,
    val basePrice: Double,
    val unitPrice: Double,
    val quantity: Int = 1,
    val size: String = "Regular",
    val sugarLevel: String = "100%",
    val iceLevel: String = "Regular",
    val milkOption: String = "Fresh Milk",
    val addOns: List<String> = emptyList(),
    val image: String = ""
) : Serializable {
    val totalPrice: Double
        get() = unitPrice * quantity

    fun getOptionsSummary(): String {
        val options = mutableListOf<String>()
        if (size.isNotEmpty()) options.add(size)
        if (sugarLevel.isNotEmpty()) options.add("$sugarLevel sugar")
        if (iceLevel.isNotEmpty()) {
            options.add(if (iceLevel.contains("Ice", ignoreCase = true)) iceLevel else "$iceLevel ice")
        }
        if (milkOption.isNotEmpty()) options.add(milkOption)
        if (addOns.isNotEmpty()) options.add(addOns.joinToString(", "))
        return options.joinToString(" • ")
    }
}

// ============================================================================
// Singleton Cart Manager
// ============================================================================
object CartManager {
    private val cartList = mutableListOf<CartItem>()

    fun addItem(item: CartItem) {
        cartList.add(item)
    }

    fun getItems(): List<CartItem> = cartList.toList()

    fun removeItemAt(index: Int) {
        if (index in cartList.indices) {
            cartList.removeAt(index)
        }
    }

    fun getTotalAmount(): Double = cartList.sumOf { it.totalPrice }

    fun getItemCount(): Int = cartList.sumOf { it.quantity }

    fun clearCart() {
        cartList.clear()
    }
}
