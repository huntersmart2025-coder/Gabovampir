package com.example.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Agriculture
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

object AgroRoutes {
    const val DASHBOARD = "dashboard"
    const val CROPS = "crops"
    const val LIVESTOCK = "livestock"
    const val SUPPLIES = "supplies"
    const val FINANCE = "finance"
}

data class AgroDestination(
    val route: String,
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

val agroDestinations = listOf(
    AgroDestination(
        route = AgroRoutes.DASHBOARD,
        labelRes = R.string.nav_dashboard,
        selectedIcon = Icons.Filled.Agriculture,
        unselectedIcon = Icons.Outlined.Agriculture,
        testTag = "nav_dashboard"
    ),
    AgroDestination(
        route = AgroRoutes.CROPS,
        labelRes = R.string.nav_crops,
        selectedIcon = Icons.Filled.Eco,
        unselectedIcon = Icons.Outlined.Eco,
        testTag = "nav_crops"
    ),
    AgroDestination(
        route = AgroRoutes.LIVESTOCK,
        labelRes = R.string.nav_livestock,
        selectedIcon = Icons.Filled.Pets,
        unselectedIcon = Icons.Outlined.Pets,
        testTag = "nav_livestock"
    ),
    AgroDestination(
        route = AgroRoutes.SUPPLIES,
        labelRes = R.string.nav_supplies,
        selectedIcon = Icons.Filled.Inventory2,
        unselectedIcon = Icons.Outlined.Inventory2,
        testTag = "nav_supplies"
    ),
    AgroDestination(
        route = AgroRoutes.FINANCE,
        labelRes = R.string.nav_finance,
        selectedIcon = Icons.Filled.AccountBalanceWallet,
        unselectedIcon = Icons.Outlined.AccountBalanceWallet,
        testTag = "nav_finance"
    )
)
