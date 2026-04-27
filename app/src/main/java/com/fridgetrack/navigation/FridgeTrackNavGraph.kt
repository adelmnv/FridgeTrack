package com.fridgetrack.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.fridgetrack.feature.profile.presentation.UserPreferencesScreen
import com.fridgetrack.feature.products.presentation.addproduct.AddProductScreen
import com.fridgetrack.feature.products.presentation.productlist.ProductFilter
import com.fridgetrack.feature.products.presentation.productlist.ProductListScreen
import com.fridgetrack.feature.products.presentation.scanner.ScannerScreen
import com.fridgetrack.feature.recipes.presentation.RecipeScreen
import com.fridgetrack.feature.grocery.presentation.GroceryScreen
import com.fridgetrack.feature.products.presentation.productdetail.ProductDetailScreen

@Composable
fun FridgeTrackNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.ProductList.route,
        modifier = modifier
    ) {
        composable(
            route = "${Screen.ProductList.route}?filter={filter}",
            arguments = listOf(
                navArgument("filter") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            ),
            deepLinks = listOf(
                navDeepLink { uriPattern = "fridgetrack://products?filter={filter}" }
            )
        ) { backStackEntry ->
            val filterArg = backStackEntry.arguments?.getString("filter")
            val initialFilter = when (filterArg?.lowercase()) {
                "expiring", "expiring_soon" -> ProductFilter.EXPIRING_SOON
                "expired" -> ProductFilter.EXPIRED
                else -> null
            }

            ProductListScreen(
                onNavigateToAddProduct = {
                    navController.navigate(Screen.AddProduct.createRoute())
                },
                onNavigateToScanner = {
                    navController.navigate(Screen.Scanner.route)
                },
                onNavigateToDetail = { productId ->
                    navController.navigate(Screen.ProductDetail.createRoute(productId))
                },
                initialFilter = initialFilter
            )
        }

        composable(Screen.Recipes.route) {
            RecipeScreen()
        }

        composable(Screen.GroceryList.route) {
            GroceryScreen()
        }

        composable(Screen.Profile.route) {
            UserPreferencesScreen()
        }

        // Single AddProduct destination — barcode is optional
        composable(
            route = Screen.AddProduct.route,
            arguments = listOf(
                navArgument("barcode") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val barcode = backStackEntry.arguments?.getString("barcode")
            AddProductScreen(
                scannedBarcode = barcode,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Scanner.route) {
            ScannerScreen(
                onBarcodeScanned = { barcode ->
                    // Go to Add Product with the barcode pre-filled
                    navController.navigate(Screen.AddProduct.createRoute(barcode)) {
                        // Remove scanner from back stack so back goes to product list
                        popUpTo(Screen.Scanner.route) { inclusive = true }
                    }
                },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.RecipeDetail.route,
            arguments = listOf(
                navArgument("recipeId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val recipeId = backStackEntry.arguments?.getLong("recipeId") ?: return@composable
            PlaceholderScreen("Recipe Detail $recipeId")
        }

        composable(
            route = Screen.ProductDetail.route,
            arguments = listOf(
                navArgument("productId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getLong("productId") ?: return@composable
            ProductDetailScreen(
                onNavigateBack = { navController.popBackStack() },
                onProductDeleted = { navController.popBackStack() }
            )
        }

    }
}