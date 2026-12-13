package com.example.go_grabapps.navigation

sealed class ScreenRoutes(val route: String) {
    object Login : ScreenRoutes("login")
    object Register : ScreenRoutes("register")
    object ForgotPassword : ScreenRoutes("forgot_password")
    object Home : ScreenRoutes("home")
    object Menu : ScreenRoutes("menu")
    object ProductDetail : ScreenRoutes("product_detail/{drinkId}") {
        fun createRoute(drinkId: String) = "product_detail/$drinkId"
    }
    object Toppings : ScreenRoutes("toppings/{drinkId}") {
        fun createRoute(drinkId: String) = "toppings/$drinkId"
    }
    object Cart : ScreenRoutes("cart")
    object Pickup : ScreenRoutes("pickup")
    object Payment : ScreenRoutes("payment")
    object OrderSuccess : ScreenRoutes("order_success/{orderId}") {
        fun createRoute(orderId: String) = "order_success/$orderId"
    }
    object OngoingOrder : ScreenRoutes("ongoing_order")
    object OrderProgress : ScreenRoutes("order_progress/{orderId}") {
        fun createRoute(orderId: String) = "order_progress/$orderId"
    }
    object PickupQR : ScreenRoutes("pickup_qr/{orderId}") {
        fun createRoute(orderId: String) = "pickup_qr/$orderId"
    }
    object OrderHistory : ScreenRoutes("order_history")
    object RewardsPoints : ScreenRoutes("rewards_points")
    object RewardsCatalog : ScreenRoutes("rewards_catalog")
    object RewardDetail : ScreenRoutes("reward_detail/{rewardId}") {
        fun createRoute(rewardId: String) = "reward_detail/$rewardId"
    }
    object Profile : ScreenRoutes("profile")
    object PaymentMethods : ScreenRoutes("payment_methods")
    object Notifications : ScreenRoutes("notifications")
    object Help : ScreenRoutes("help")
}
