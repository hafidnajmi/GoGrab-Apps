package com.example.go_grabapps.model

import androidx.annotation.DrawableRes
import com.example.go_grabapps.R

data class Category(
    val id: String,
    val name: String,
    @param:DrawableRes val imageResId: Int,
    val isSeasonal: Boolean = false
)

data class Topping(
    val id: String,
    val name: String,
    val price: Long,
    val isSelected: Boolean = false
)

enum class BadgeType {
    SALMON, TEAL, TAN
}

data class DrinkItem(
    val id: String,
    val name: String,
    val categoryId: String,
    val description: String,
    val basePrice: Long,
    @param:DrawableRes val imageResId: Int,
    val badgeText: String? = null,
    val badgeType: BadgeType = BadgeType.SALMON,
    val isPopular: Boolean = false,
    val tags: List<String> = emptyList(),
    val availableSizes: List<String> = listOf("Regular", "Large"),
    val availableIce: List<String> = listOf("Less Ice", "Regular Ice", "No Ice"),
    val availableSugar: List<String> = listOf("Less (50%)", "Normal (100%)", "Extra")
)

data class CartItem(
    val cartItemId: String,
    val drink: DrinkItem,
    val selectedSize: String = "Regular",
    val sizePriceDelta: Long = 0L,
    val selectedIce: String = "Regular Ice",
    val selectedSugar: String = "Normal (100%)",
    val selectedToppings: List<Topping> = emptyList(),
    val quantity: Int = 1,
    val specialNotes: String = ""
) {
    val unitPrice: Long
        get() = drink.basePrice + sizePriceDelta + selectedToppings.sumOf { it.price }

    val totalPrice: Long
        get() = unitPrice * quantity

    val optionsDescription: String
        get() = "$selectedSize · $selectedSugar · $selectedIce"

    val toppingsDescription: String
        get() {
            return if (selectedToppings.isNotEmpty()) {
                "+" + selectedToppings.joinToString(", ") { it.name }
            } else if (drink.name.contains("Americano", ignoreCase = true)) {
                "Pure double espresso on ice"
            } else {
                "No extra toppings"
            }
        }
}

data class Outlet(
    val id: String,
    val name: String,
    val address: String,
    val distance: String,
    val isOpen: Boolean = true,
    val isSelected: Boolean = false
)

data class UserProfile(
    val name: String,
    val email: String = "amira.santi@student.president.ac.id",
    val phone: String = "+62 812-9876-5432",
    val faculty: String = "Faculty of Business",
    val title: String,
    val studentId: String,
    val points: Int,
    val maxPointsForNextTier: Int,
    val nextTierRewardTitle: String,
    val tier: String,
    @param:DrawableRes val avatarResId: Int
)

enum class OrderStatus(val label: String) {
    PREPARING("Preparing"),
    READY_FOR_PICKUP("Ready for Pickup"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled")
}

data class Order(
    val orderId: String,
    val dateText: String,
    val outletName: String,
    val items: List<CartItem>,
    val status: OrderStatus,
    val estimatedPickup: String,
    val counterText: String,
    val totalAmount: Long
)

data class OrderHistoryEntry(
    val id: String,
    val dateText: String,
    val itemsSummary: String,
    val totalPrice: Long,
    @param:DrawableRes val imageResId: Int,
    val items: List<CartItem>
)

data class RewardItem(
    val id: String,
    val name: String,
    val pointsRequired: Int,
    val description: String,
    val category: String,
    @param:DrawableRes val imageResId: Int
)

data class ClaimedVoucher(
    val id: String,
    val reward: RewardItem,
    val voucherCode: String,
    val claimedDate: String,
    val expiryDate: String,
    val isUsed: Boolean = false,
    @param:DrawableRes val qrImageResId: Int = R.drawable.img_qr_code
)

data class PaymentOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val iconName: String,
    val isConnected: Boolean = true,
    val isSelected: Boolean = false
)

data class NotificationItem(
    val id: String,
    val iconName: String,
    val message: String,
    val timeText: String,
    val isUnread: Boolean = true,
    @param:DrawableRes val imageResId: Int? = null
)

data class FAQItem(
    val id: String,
    val question: String,
    val answer: String,
    val isExpanded: Boolean = false
)

data class ChatMessage(
    val id: String,
    val text: String,
    val isFromUser: Boolean,
    val timeText: String
)
