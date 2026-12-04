package com.example.midori

import java.io.Serializable

data class MenuItem(
    val id: String = "",
    val foodName: String = "",
    val description: String = "",
    val image: String = "",
    val category: String = "",
    val basePrice: Double = 0.0,
    val size: List<String>? = null,
    val sugarLevel: List<String>? = null,
    val iceLevel: List<String>? = null,
    val milkOption: List<String>? = null,
    val addOn: List<String>? = null
) : Serializable
// Serializable allows a MenuItem object to pass between activities using Intent