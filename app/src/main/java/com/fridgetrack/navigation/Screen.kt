package com.fridgetrack.navigation


sealed class Screen(val route: String) {

    // Bottom nav screens
    data object ProductList : Screen("product_list")
    data object Recipes : Screen("recipes")
    data object GroceryList : Screen("grocery_list")
    data object Profile : Screen("profile")

    // Sub-screens
    data object AddProduct : Screen("add_product?barcode={barcode}") {
        fun createRoute(barcode: String? = null) =
            if (barcode != null) "add_product?barcode=$barcode"
            else "add_product"
    }
    data object Scanner : Screen("scanner")
    data object RecipeDetail : Screen("recipe_detail/{recipeId}") {
        fun createRoute(recipeId: Long) = "recipe_detail/$recipeId"
    }
    data object ProductDetail : Screen("product_detail/{productId}") {
        fun createRoute(productId: Long) = "product_detail/$productId"
    }
}