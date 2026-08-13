package com.example.ui.models

data class TransactionItem(
    val id: String,
    val title: String,
    val category: String,
    val date: String,
    val amount: String,
    val isExpense: Boolean,
    val paymentMethod: String,
    val iconEmoji: String,
    val iconBgColorHex: Long
)

val sampleTransactions = listOf(
    TransactionItem(
        id = "1",
        title = "Al Baik Restaurant",
        category = "Food & Dining",
        date = "Today, 2:30 PM",
        amount = "-45.00 SAR",
        isExpense = true,
        paymentMethod = "Cash",
        iconEmoji = "🍔",
        iconBgColorHex = 0xFFFFD8E4
    ),
    TransactionItem(
        id = "2",
        title = "Salary Deposit",
        category = "Income",
        date = "Yesterday",
        amount = "+5,000.00 SAR",
        isExpense = false,
        paymentMethod = "Bank",
        iconEmoji = "💼",
        iconBgColorHex = 0xFFC8E6C9
    ),
    TransactionItem(
        id = "3",
        title = "Fuel - ENOC",
        category = "Transport",
        date = "22 Aug",
        amount = "-120.00 SAR",
        isExpense = true,
        paymentMethod = "Card",
        iconEmoji = "🚗",
        iconBgColorHex = 0xFFE1F5FE
    ),
    TransactionItem(
        id = "4",
        title = "Panda Grocery Store",
        category = "Grocery",
        date = "20 Aug",
        amount = "-230.50 SAR",
        isExpense = true,
        paymentMethod = "Mobile Payment",
        iconEmoji = "🛒",
        iconBgColorHex = 0xFFFFF9C4
    ),
    TransactionItem(
        id = "5",
        title = "Freelance Design",
        category = "Freelance",
        date = "18 Aug",
        amount = "+1,200.00 SAR",
        isExpense = false,
        paymentMethod = "Bank",
        iconEmoji = "💻",
        iconBgColorHex = 0xFFC8E6C9
    )
)
