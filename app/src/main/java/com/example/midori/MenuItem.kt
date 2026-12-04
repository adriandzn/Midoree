package com.example.midori

import java.io.Serializable

data class MenuItem(
    val id: String = "",
    val foodName: String = "",
    val description: String = "",
    val image: String = "",
    val category: String = "",
    val basePrice: Any = 0.0,
    val size: Any? = null,
    val sugarLevel: Any? = null,
    val iceLevel: Any? = null,
    val milkOption: Any? = null,
    val addOn: Any? = null
) : Serializable {
    val priceAsDouble: Double
        get() = when (basePrice) {
            is Number -> basePrice.toDouble()
            is String -> basePrice.toDoubleOrNull() ?: 0.0
            else -> 0.0
        }
}
