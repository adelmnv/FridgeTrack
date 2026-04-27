package com.fridgetrack.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.annotation.StringRes
import com.fridgetrack.R
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val screen: Screen,
    @StringRes val labelRes: Int,
    val icon: ImageVector
) {
    data object Products : BottomNavItem(
        screen = Screen.ProductList,
        labelRes = R.string.bottom_nav_fridge,
        icon = Icons.Default.Kitchen
    )

    data object Recipes : BottomNavItem(
        screen = Screen.Recipes,
        labelRes = R.string.bottom_nav_recipes,
        icon = Icons.Default.MenuBook
    )

    data object Grocery : BottomNavItem(
        screen = Screen.GroceryList,
        labelRes = R.string.bottom_nav_shopping,
        icon = Icons.Default.ShoppingCart
    )

    data object Profile : BottomNavItem(
        screen = Screen.Profile,
        labelRes = R.string.bottom_nav_profile,
        icon = Icons.Default.Person
    )
}