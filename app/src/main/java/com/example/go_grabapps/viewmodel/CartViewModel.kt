package com.example.go_grabapps.viewmodel

import androidx.lifecycle.ViewModel
import com.example.go_grabapps.data.MockData
import com.example.go_grabapps.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CartViewModel : ViewModel() {

    private val _user = MutableStateFlow(MockData.currentUser)
    val user: StateFlow<UserProfile> = _user.asStateFlow()

    private val _outlets = MutableStateFlow(MockData.outlets)
    val outlets: StateFlow<List<Outlet>> = _outlets.asStateFlow()

    private val _selectedOutlet = MutableStateFlow(MockData.outlets.first { it.isSelected })
    val selectedOutlet: StateFlow<Outlet> = _selectedOutlet.asStateFlow()

    private val _drinks = MutableStateFlow(MockData.drinks)
    val drinks: StateFlow<List<DrinkItem>> = _drinks.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All Drinks")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _cartItems = MutableStateFlow<List<CartItem>>(MockData.initialCartItems)
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _activeOrder = MutableStateFlow<Order?>(MockData.activeOrder)
    val activeOrder: StateFlow<Order?> = _activeOrder.asStateFlow()

    private val _promoCode = MutableStateFlow<String?>("AMIRA20")
    val promoCode: StateFlow<String?> = _promoCode.asStateFlow()

    // Detail & Customization state
    private val _selectedDrink = MutableStateFlow<DrinkItem?>(MockData.drinks[1]) // Default Vanilla Latte
    val selectedDrink: StateFlow<DrinkItem?> = _selectedDrink.asStateFlow()

    private val _selectedSize = MutableStateFlow("Large") // Default Large as per design
    val selectedSize: StateFlow<String> = _selectedSize.asStateFlow()

    private val _selectedSugar = MutableStateFlow("Less (50%)") // Default Less as per design
    val selectedSugar: StateFlow<String> = _selectedSugar.asStateFlow()

    private val _selectedIce = MutableStateFlow("Regular Ice")
    val selectedIce: StateFlow<String> = _selectedIce.asStateFlow()

    private val _selectedToppings = MutableStateFlow<List<Topping>>(
        listOf(MockData.toppings[0], MockData.toppings[2]) // Extra Shot + Vanilla Syrup default
    )
    val selectedToppings: StateFlow<List<Topping>> = _selectedToppings.asStateFlow()

    private val _detailQuantity = MutableStateFlow(1)
    val detailQuantity: StateFlow<Int> = _detailQuantity.asStateFlow()

    // Pickup & Payment state
    private val _pickupDay = MutableStateFlow("Today")
    val pickupDay: StateFlow<String> = _pickupDay.asStateFlow()

    private val _pickupTimeSlot = MutableStateFlow("10:15 AM")
    val pickupTimeSlot: StateFlow<String> = _pickupTimeSlot.asStateFlow()

    private val _paymentMethods = MutableStateFlow(MockData.paymentOptions)
    val paymentMethods: StateFlow<List<PaymentOption>> = _paymentMethods.asStateFlow()

    private val _selectedPayment = MutableStateFlow(MockData.paymentOptions.first { it.isSelected })
    val selectedPayment: StateFlow<PaymentOption> = _selectedPayment.asStateFlow()

    private val _isProcessingPayment = MutableStateFlow(false)
    val isProcessingPayment: StateFlow<Boolean> = _isProcessingPayment.asStateFlow()

    private val _lastCompletedOrder = MutableStateFlow<Order?>(null)
    val lastCompletedOrder: StateFlow<Order?> = _lastCompletedOrder.asStateFlow()

    // Orders & Live Tracking State
    private val _orderHistory = MutableStateFlow(MockData.orderHistory)
    val orderHistory: StateFlow<List<OrderHistoryEntry>> = _orderHistory.asStateFlow()

    private val _remainingMins = MutableStateFlow(10)
    val remainingMins: StateFlow<Int> = _remainingMins.asStateFlow()

    // Rewards State
    private val _catalogRewards = MutableStateFlow(MockData.rewards)
    val catalogRewards: StateFlow<List<RewardItem>> = _catalogRewards.asStateFlow()

    private val _selectedReward = MutableStateFlow<RewardItem?>(MockData.rewards.first())
    val selectedReward: StateFlow<RewardItem?> = _selectedReward.asStateFlow()

    private val _claimedVouchers = MutableStateFlow<List<ClaimedVoucher>>(emptyList())
    val claimedVouchers: StateFlow<List<ClaimedVoucher>> = _claimedVouchers.asStateFlow()

    private val _activeVoucherQR = MutableStateFlow<ClaimedVoucher?>(null)
    val activeVoucherQR: StateFlow<ClaimedVoucher?> = _activeVoucherQR.asStateFlow()

    // Prompt 5 State: Notifications, FAQs, Live Chat
    private val _notifications = MutableStateFlow(MockData.notifications)
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    private val _faqs = MutableStateFlow(MockData.faqs)
    val faqs: StateFlow<List<FAQItem>> = _faqs.asStateFlow()

    private val _chatMessages = MutableStateFlow(MockData.initialChatMessages)
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    // Computations
    val subtotal: Long
        get() = _cartItems.value.sumOf { it.totalPrice }

    val discountAmount: Long
        get() = if (_promoCode.value != null && subtotal > 0) (subtotal * 0.20).toLong() else 0L

    val grandTotal: Long
        get() = (subtotal - discountAmount).coerceAtLeast(0L)

    val itemCount: Int
        get() = _cartItems.value.sumOf { it.quantity }

    val unreadNotificationCount: Int
        get() = _notifications.value.count { it.isUnread }

    val completedOrderCount: Int
        get() = _orderHistory.value.size

    val pointsEarned: Int
        get() = (grandTotal / 1000L).toInt()

    val calculatedDetailUnitPrice: Long
        get() {
            val drink = _selectedDrink.value ?: return 0L
            val sizeExtra = if (_selectedSize.value == "Large") 4000L else 0L
            val toppingsExtra = _selectedToppings.value.sumOf { it.price }
            return drink.basePrice + sizeExtra + toppingsExtra
        }

    val calculatedDetailTotalPrice: Long
        get() = calculatedDetailUnitPrice * _detailQuantity.value

    fun selectCategory(categoryName: String) {
        _selectedCategory.value = categoryName
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectDrinkForDetail(drinkId: String) {
        val drink = _drinks.value.find { it.id == drinkId } ?: _drinks.value.first()
        _selectedDrink.value = drink
        _selectedSize.value = "Large"
        _selectedSugar.value = "Less (50%)"
        _selectedIce.value = "Regular Ice"
        _selectedToppings.value = listOf(MockData.toppings[0], MockData.toppings[2])
        _detailQuantity.value = 1
    }

    fun setDetailSize(size: String) {
        _selectedSize.value = size
    }

    fun setDetailSugar(sugar: String) {
        _selectedSugar.value = sugar
    }

    fun setDetailIce(ice: String) {
        _selectedIce.value = ice
    }

    fun setDetailQuantity(qty: Int) {
        _detailQuantity.value = qty.coerceAtLeast(1)
    }

    fun applyToppingsSelection(toppingsList: List<Topping>) {
        _selectedToppings.value = toppingsList
    }

    fun addCurrentDetailToCart() {
        val drink = _selectedDrink.value ?: return
        val sizePriceDelta = if (_selectedSize.value == "Large") 4000L else 0L

        val cartItem = CartItem(
            cartItemId = "cart_${System.currentTimeMillis()}",
            drink = drink,
            selectedSize = _selectedSize.value,
            sizePriceDelta = sizePriceDelta,
            selectedIce = _selectedIce.value,
            selectedSugar = _selectedSugar.value,
            selectedToppings = _selectedToppings.value,
            quantity = _detailQuantity.value
        )
        addToCart(cartItem)
    }

    fun quickAddDrink(drink: DrinkItem) {
        val cartItem = CartItem(
            cartItemId = "quick_${System.currentTimeMillis()}",
            drink = drink,
            selectedSize = "Regular",
            sizePriceDelta = 0L,
            selectedIce = "Regular Ice",
            selectedSugar = "Normal (100%)",
            selectedToppings = emptyList(),
            quantity = 1
        )
        addToCart(cartItem)
    }

    fun addToCart(item: CartItem) {
        val existingIndex = _cartItems.value.indexOfFirst {
            it.drink.id == item.drink.id &&
                    it.selectedSize == item.selectedSize &&
                    it.selectedIce == item.selectedIce &&
                    it.selectedSugar == item.selectedSugar &&
                    it.selectedToppings == item.selectedToppings
        }
        if (existingIndex >= 0) {
            val existing = _cartItems.value[existingIndex]
            val updated = _cartItems.value.toMutableList()
            updated[existingIndex] = existing.copy(quantity = existing.quantity + item.quantity)
            _cartItems.value = updated
        } else {
            _cartItems.value = _cartItems.value + item
        }
    }

    fun updateQuantity(cartItemId: String, newQuantity: Int) {
        if (newQuantity <= 0) {
            _cartItems.value = _cartItems.value.filter { it.cartItemId != cartItemId }
        } else {
            _cartItems.value = _cartItems.value.map {
                if (it.cartItemId == cartItemId) it.copy(quantity = newQuantity) else it
            }
        }
    }

    fun removeCartItem(cartItemId: String) {
        _cartItems.value = _cartItems.value.filter { it.cartItemId != cartItemId }
    }

    fun selectOutlet(outletId: String) {
        val updated = _outlets.value.map { it.copy(isSelected = (it.id == outletId)) }
        _outlets.value = updated
        _selectedOutlet.value = updated.first { it.isSelected }
    }

    fun selectPickupDay(day: String) {
        _pickupDay.value = day
    }

    fun selectPickupTimeSlot(slot: String) {
        _pickupTimeSlot.value = slot
    }

    fun selectPaymentMethod(paymentId: String) {
        val updated = _paymentMethods.value.map { it.copy(isSelected = (it.id == paymentId)) }
        _paymentMethods.value = updated
        _selectedPayment.value = updated.first { it.isSelected }
    }

    fun removePaymentMethod(id: String) {
        _paymentMethods.value = _paymentMethods.value.filter { it.id != id }
        if (_selectedPayment.value.id == id && _paymentMethods.value.isNotEmpty()) {
            _selectedPayment.value = _paymentMethods.value.first()
        }
    }

    fun addPaymentMethod(title: String, subtitle: String, iconName: String) {
        val newMethod = PaymentOption(
            id = "pay_${System.currentTimeMillis()}",
            title = title,
            subtitle = subtitle,
            iconName = iconName,
            isSelected = false
        )
        _paymentMethods.value = _paymentMethods.value + newMethod
    }

    fun markNotificationAsRead(id: String) {
        _notifications.value = _notifications.value.map {
            if (it.id == id) it.copy(isUnread = false) else it
        }
    }

    fun markAllNotificationsAsRead() {
        _notifications.value = _notifications.value.map { it.copy(isUnread = false) }
    }

    fun toggleFAQ(id: String) {
        _faqs.value = _faqs.value.map {
            if (it.id == id) it.copy(isExpanded = !it.isExpanded) else it
        }
    }

    fun sendChatMessage(text: String) {
        if (text.isBlank()) return
        val userMsg = ChatMessage(
            id = "msg_${System.currentTimeMillis()}",
            text = text.trim(),
            isFromUser = true,
            timeText = "Just now"
        )
        _chatMessages.value = _chatMessages.value + userMsg

        // Mock automated response
        val botMsgText = when {
            text.contains("hours", ignoreCase = true) || text.contains("open", ignoreCase = true) ->
                "Our PresUniv Student Center counter is open Mon-Fri 07:00 AM - 08:00 PM!"
            text.contains("points", ignoreCase = true) || text.contains("reward", ignoreCase = true) ->
                "You currently have ${_user.value.points} pts in your Silver tier account!"
            else ->
                "Thank you for contacting Go-Grab Student Support! Our barista manager will assist you shortly."
        }

        val botMsg = ChatMessage(
            id = "bot_${System.currentTimeMillis() + 100}",
            text = botMsgText,
            isFromUser = false,
            timeText = "Just now"
        )
        _chatMessages.value = _chatMessages.value + botMsg
    }

    fun updateUserProfile(name: String, email: String, phone: String) {
        _user.value = _user.value.copy(
            name = name.ifBlank { _user.value.name },
            email = email.ifBlank { _user.value.email },
            phone = phone.ifBlank { _user.value.phone }
        )
    }

    fun reorderFavorite() {
        addToCart(MockData.favoriteOrderItem.copy(cartItemId = "reorder_${System.currentTimeMillis()}"))
    }

    fun reorderHistoryItem(entry: OrderHistoryEntry) {
        entry.items.forEach { item ->
            addToCart(item.copy(cartItemId = "hist_${System.currentTimeMillis()}_${item.drink.id}"))
        }
    }

    fun selectRewardForDetail(rewardId: String) {
        _selectedReward.value = _catalogRewards.value.find { it.id == rewardId } ?: _catalogRewards.value.first()
    }

    fun redeemReward(reward: RewardItem): Boolean {
        if (_user.value.points >= reward.pointsRequired) {
            val newPts = _user.value.points - reward.pointsRequired
            _user.value = _user.value.copy(points = newPts)

            val randomNum = (1000..9999).random()
            val categoryTag = reward.category.take(4).uppercase()
            val voucher = ClaimedVoucher(
                id = "vch_${System.currentTimeMillis()}",
                reward = reward,
                voucherCode = "VCH-2024-$randomNum-$categoryTag",
                claimedDate = "Today",
                expiryDate = "Valid for 30 days"
            )
            _claimedVouchers.value = _claimedVouchers.value + voucher
            _activeVoucherQR.value = voucher
            return true
        }
        return false
    }

    fun showVoucherQR(voucher: ClaimedVoucher) {
        _activeVoucherQR.value = voucher
    }

    fun closeVoucherQR() {
        _activeVoucherQR.value = null
    }

    fun processPayment(onSuccess: () -> Unit) {
        _isProcessingPayment.value = true
        val order = Order(
            orderId = "#GG-20241120",
            dateText = "Today, ${_pickupTimeSlot.value}",
            outletName = _selectedOutlet.value.name,
            items = _cartItems.value,
            status = OrderStatus.PREPARING,
            estimatedPickup = _pickupTimeSlot.value,
            counterText = "Counter 2",
            totalAmount = grandTotal
        )
        _lastCompletedOrder.value = order
        _activeOrder.value = order

        // Add points
        val currentPts = _user.value.points
        _user.value = _user.value.copy(points = currentPts + pointsEarned)

        clearCart()
        _isProcessingPayment.value = false
        onSuccess()
    }

    fun logout() {
        _activeOrder.value = null
        clearCart()
    }

    fun clearCart() {
        _cartItems.value = emptyList()
    }
}
