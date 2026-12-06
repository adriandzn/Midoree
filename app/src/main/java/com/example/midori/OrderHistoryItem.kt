package com.example.midori

import java.io.Serializable

data class OrderHistoryItem(
    val orderId: String = "",
    val orderDate: String = "",
    val orderType: String = "regular",
    val totalAmount: Double = 0.0,
    val pointsUsed: String = "",
    val items: List<Map<String, Any>> = emptyList()
) : Serializable
