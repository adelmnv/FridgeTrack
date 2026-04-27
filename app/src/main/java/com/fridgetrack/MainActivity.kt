package com.fridgetrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.core.view.WindowCompat
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.fridgetrack.navigation.BottomNavItem
import com.fridgetrack.navigation.FridgeTrackNavGraph
import com.fridgetrack.ui.theme.FridgeTrackTheme
import dagger.hilt.android.AndroidEntryPoint
import android.Manifest
import android.os.Build

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        WindowCompat.setDecorFitsSystemWindows(window, false)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            FridgeTrackTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                val bottomNavItems = listOf(
                    BottomNavItem.Products,
                    BottomNavItem.Recipes,
                    BottomNavItem.Grocery,
                    BottomNavItem.Profile
                )

                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            bottomNavItems.forEach { item ->
                                NavigationBarItem(
                                    selected = currentRoute?.startsWith(item.screen.route) == true,
                                    onClick = {
                                        navController.navigate(item.screen.route) {
                                            popUpTo(navController.graph.startDestinationId) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        val itemLabel = stringResource(item.labelRes)
                                        Icon(
                                            imageVector = item.icon,
                                            contentDescription = itemLabel
                                        )
                                    },
                                    label = { Text(stringResource(item.labelRes)) }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    FridgeTrackNavGraph(
                        navController = navController,
                        modifier = Modifier.padding(innerPadding).imePadding()
                    )
                }
            }
        }
    }
}