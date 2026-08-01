package com.smartcaffe.smartcaffe.core.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Login : Screen("login")
    data object Dashboard : Screen("dashboard")
    data object Pos : Screen("pos")
    data object ProductList : Screen("products")
    data object ProductForm : Screen("products/form?id={id}") {
        fun createRoute(id: String? = null) =
            if (!id.isNullOrBlank()) "products/form?id=$id" else "products/form"
    }
    data object CategoryList : Screen("categories")
    data object Inventory : Screen("inventory")
    data object TransactionHistory : Screen("transactions")
    data object TransactionDetail : Screen("transactions/{id}") {
        fun createRoute(id: String) = "transactions/$id"
    }
    data object ReportDaily : Screen("reports/daily")
    data object ReportMonthly : Screen("reports/monthly")
    data object UserList : Screen("users")
    data object Profile : Screen("profile")
    data object Checkout : Screen("pos/checkout")
    data object PaymentSuccess : Screen("pos/success")
}