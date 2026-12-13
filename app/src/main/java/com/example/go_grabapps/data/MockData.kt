package com.example.go_grabapps.data

import com.example.go_grabapps.R
import com.example.go_grabapps.model.*

object MockData {
    val currentUser = UserProfile(
        name = "Amira Santi",
        email = "amira.santi@student.president.ac.id",
        phone = "+62 812-9876-5432",
        faculty = "Faculty of Business",
        title = "Quick coffee before your Business lecture at PresUniv?",
        studentId = "PU-2022-84920",
        points = 250,
        maxPointsForNextTier = 400,
        nextTierRewardTitle = "Free Regular Coffee (400 pts)",
        tier = "Silver",
        avatarResId = R.drawable.img_user_avatar
    )

    val outlets = listOf(
        Outlet("o1", "Go-Grab PresUniv (Student Center)", "President University Student Center", "0.2 km away", isSelected = true),
        Outlet("o2", "Go-Grab PresUniv (Building A Lobby)", "President University Bldg A", "0.5 km away"),
        Outlet("o3", "Go-Grab PresUniv (FAB Lab)", "Faculty of Engineering & Computing", "0.8 km away"),
        Outlet("o4", "Go-Grab Jababeka Residence", "Jl. H. Usmar Ismail, Cikarang", "1.5 km away")
    )

    val categories = listOf(
        Category("cat_all", "All Drinks", R.drawable.img_cat_coffee),
        Category("cat_coffee", "Coffee", R.drawable.img_cat_coffee),
        Category("cat_tea", "Tea", R.drawable.img_cat_tea),
        Category("cat_cold_brew", "Cold Brew", R.drawable.img_cold_brew)
    )

    val toppings = listOf(
        Topping("t1", "Extra Espresso Shot", 6000L),
        Topping("t2", "Whipped Cream", 4000L),
        Topping("t3", "Madagascar Vanilla Syrup", 4000L),
        Topping("t4", "Salted Caramel Drizzle", 5000L)
    )

    val drinks = listOf(
        DrinkItem(
            id = "d1",
            name = "Iced Americano",
            categoryId = "cat_coffee",
            description = "Double shot of rich espresso poured over cold filtered water and ice. Crisp, clean, and bold.",
            basePrice = 22000L,
            imageResId = R.drawable.img_iced_americano,
            badgeText = "Best Seller",
            badgeType = BadgeType.SALMON,
            isPopular = true,
            tags = listOf("BEST SELLER", "COFFEE")
        ),
        DrinkItem(
            id = "d2",
            name = "Iced Vanilla Latte",
            categoryId = "cat_coffee",
            description = "Smooth double-shot espresso poured over Madagascar vanilla and fresh creamy milk, served chilled over crushed ice.",
            basePrice = 28000L,
            imageResId = R.drawable.img_iced_vanilla_latte,
            badgeText = "Amira's Pick",
            badgeType = BadgeType.SALMON,
            isPopular = true,
            tags = listOf("AMIRA'S FAVORITE", "LATTE")
        ),
        DrinkItem(
            id = "d3",
            name = "Caramel Latte",
            categoryId = "cat_coffee",
            description = "Rich espresso blended with silky steamed milk and sweet buttery caramel sauce drizzle.",
            basePrice = 30000L,
            imageResId = R.drawable.img_caramel_latte,
            badgeText = "New",
            badgeType = BadgeType.TEAL,
            isPopular = false,
            tags = listOf("NEW", "LATTE")
        ),
        DrinkItem(
            id = "d4",
            name = "Iced Matcha Latte",
            categoryId = "cat_non_coffee",
            description = "Premium ceremonial grade Uji matcha whisked with fresh milk and served over ice.",
            basePrice = 29000L,
            imageResId = R.drawable.img_matcha_latte,
            badgeText = null,
            isPopular = true,
            tags = listOf("MATCHA", "NON-COFFEE")
        ),
        DrinkItem(
            id = "d5",
            name = "Cold Brew",
            categoryId = "cat_cold_brew",
            description = "Slow steeped for 20 hours for ultra-smooth, low acidity coffee with natural chocolate notes.",
            basePrice = 27000L,
            imageResId = R.drawable.img_cold_brew,
            badgeText = null,
            isPopular = false,
            tags = listOf("COLD BREW")
        ),
        DrinkItem(
            id = "d6",
            name = "Seasonal Mocktail Trio",
            categoryId = "cat_seasonal",
            description = "Refreshing tropical sparkling brew infused with mint, lime, and passionfruit citrus.",
            basePrice = 32000L,
            imageResId = R.drawable.img_seasonal_mocktail,
            badgeText = "Seasonal",
            badgeType = BadgeType.TAN,
            isPopular = true,
            tags = listOf("SEASONAL", "REFRESHER")
        )
    )

    // Seed Cart Item 1: Iced Vanilla Latte x1 (Large +4k, Less 50%, Regular Ice, Toppings: Shot +6k, Vanilla +4k = Rp38.000)
    val seedCartItem1 = CartItem(
        cartItemId = "seed_1",
        drink = drinks[1], // Iced Vanilla Latte
        selectedSize = "Large",
        sizePriceDelta = 4000L,
        selectedIce = "Regular Ice",
        selectedSugar = "Less (50%)",
        selectedToppings = listOf(toppings[0], toppings[2]), // Extra Espresso Shot (6k) + Vanilla Syrup (4k)
        quantity = 1
    )

    // Seed Cart Item 2: Iced Americano x2 (Regular +0, Normal 100%, Regular Ice, No Toppings = 22.000 x 2 = Rp44.000)
    val seedCartItem2 = CartItem(
        cartItemId = "seed_2",
        drink = drinks[0], // Iced Americano
        selectedSize = "Regular",
        sizePriceDelta = 0L,
        selectedIce = "Regular Ice",
        selectedSugar = "Normal (100%)",
        selectedToppings = emptyList(),
        quantity = 2
    )

    val initialCartItems = listOf(seedCartItem1, seedCartItem2)

    val favoriteOrderItem = seedCartItem1

    val activeOrder = Order(
        orderId = "#GG-20241120",
        dateText = "Today, 10:05 AM",
        outletName = "Go-Grab PresUniv (Student Center)",
        items = listOf(favoriteOrderItem),
        status = OrderStatus.PREPARING,
        estimatedPickup = "10:15 AM (Counter 2)",
        counterText = "Counter 2",
        totalAmount = 38000L
    )

    val paymentOptions = listOf(
        PaymentOption("p1", "GoPay", "Connected (+62 812-9876-5432 · Saldo Rp145.000)", "wallet2", isSelected = true),
        PaymentOption("p2", "Bank Account", "Account ending in **** 7890", "bank"),
        PaymentOption("p3", "QRIS", "Instant digital wallet QRIS", "qr-code"),
        PaymentOption("p4", "Pay at Counter", "Pay upon physical pickup", "shop")
    )

    val pickupTimeSlots = listOf(
        "09:45 (Immediate)",
        "10:15 AM",
        "10:30 AM",
        "11:00 AM",
        "11:30 AM"
    )

    val rewards = listOf(
        RewardItem("rw1", "Free Regular Coffee", 400, "Enjoy any handcrafted regular coffee of your choice (Iced Americano, Vanilla Latte, or Cold Brew), for dine-in or takeaway.", "Coffee", R.drawable.img_cat_coffee),
        RewardItem("rw2", "Fresh Butter Croissant", 200, "Freshly baked golden flaky croissant from our campus bakery kitchen.", "Pastry", R.drawable.img_croissant),
        RewardItem("rw3", "Free Large Drink Upgrade", 150, "Upgrade any regular size handcrafted drink to large size for free.", "Upgrade", R.drawable.img_iced_vanilla_latte),
        RewardItem("rw4", "Cold Brew Reserve Voucher", 300, "Claim one 20-hour steeped smooth cold brew coffee.", "Cold Brew", R.drawable.img_cold_brew)
    )

    val orderHistory = listOf(
        OrderHistoryEntry(
            id = "h1",
            dateText = "Nov 18, 2024 · 09:15 AM",
            itemsSummary = "1x Iced Vanilla Latte (Large), 1x Cold Brew",
            totalPrice = 54000L,
            imageResId = R.drawable.img_iced_vanilla_latte,
            items = listOf(seedCartItem1)
        ),
        OrderHistoryEntry(
            id = "h2",
            dateText = "Nov 15, 2024 · 14:30 PM",
            itemsSummary = "1x Caramel Latte (Large)",
            totalPrice = 30000L,
            imageResId = R.drawable.img_caramel_latte,
            items = listOf(CartItem("c_hist2", drinks[2], "Large", 0L, "Regular Ice", "Normal (100%)", emptyList(), 1))
        ),
        OrderHistoryEntry(
            id = "h3",
            dateText = "Nov 10, 2024 · 08:45 AM",
            itemsSummary = "2x Iced Americano (Regular)",
            totalPrice = 44000L,
            imageResId = R.drawable.img_iced_americano,
            items = listOf(seedCartItem2)
        )
    )

    val notifications = listOf(
        NotificationItem("n1", "cup-hot", "David is preparing your Iced Vanilla Latte.", "2 min ago", isUnread = true),
        NotificationItem("n2", "wallet2", "Payment received via GoPay. Skip-queue token ready.", "10 min ago", isUnread = true),
        NotificationItem("n3", "stars", "Earned 66 rewards points from your order.", "11 min ago", isUnread = true),
        NotificationItem("n4", "lightning-charge", "Earn double points on iced drinks this week!", "2 hours ago", isUnread = false),
        NotificationItem("n5", "megaphone", "Try the new Mango Sunrise refresher today.", "1 day ago", isUnread = false, imageResId = R.drawable.img_seasonal_mocktail),
        NotificationItem("n6", "gift", "Claim your Free Butter Croissant (200 pts) now.", "3 days ago", isUnread = false, imageResId = R.drawable.img_croissant)
    )

    val faqs = listOf(
        FAQItem("faq1", "How does campus pickup work?", "Place your order in the app, select your campus outlet (e.g. FEB Library Counter 2) and pickup time window. When you arrive, scan your digital QR code at the skip-queue counter or give your token number to the barista."),
        FAQItem("faq2", "How do I earn rewards points?", "You earn 1 point for every Rp1.000 spent on any Go-Grab Coffee Co. purchase. Silver Tier members receive a 1.2x points multiplier automatically!"),
        FAQItem("faq3", "How do I redeem my rewards vouchers?", "Go to My Rewards → Rewards Catalog. Select an unlocked reward you wish to redeem and tap 'Redeem'. Your voucher will be saved under My Rewards and applied automatically at checkout."),
        FAQItem("faq4", "Can I modify or cancel my order after placing?", "Because campus orders are routed directly to the barista espresso machine within 1 minute, orders cannot be cancelled once preparation has started. Contact hotline (021) 786-3534 for urgent assistance."),
        FAQItem("faq5", "How does the student 20% discount work?", "Enter promo code 'AMIRA20' or 'STUDENT20' at cart checkout to receive an automatic 20% discount on all drink items!")
    )

    val initialChatMessages = listOf(
        ChatMessage("m1", "Hi Amira! 👋 Welcome to Go-Grab Student Support. How can we help you with your coffee order or rewards points today?", isFromUser = false, timeText = "Just now")
    )
}
