package com.example.sandstream

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.sandstream.ui.screens.*
import com.example.sandstream.ui.theme.SandStreamTheme
import com.example.sandstream.ui.viewmodel.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SandStreamTheme {
                val navController = rememberNavController()
                val catalogViewModel: CatalogViewModel = viewModel()
                val profileViewModel: ProfileViewModel = viewModel()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar {
                            val navBackStackEntry by navController.currentBackStackEntryAsState()
                            val currentRoute = navBackStackEntry?.destination?.route

                            NavigationBarItem(
                                icon = { Icon(Icons.Default.Home, contentDescription = "Catalog") },
                                label = { Text("Каталог") },
                                selected = currentRoute == "catalog",
                                onClick = {
                                    if (currentRoute != "catalog") {
                                        navController.navigate("catalog") {
                                            popUpTo("catalog") { inclusive = true }
                                        }
                                    }
                                }
                            )
                            NavigationBarItem(
                                icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                                label = { Text("Профиль") },
                                selected = currentRoute == "profile",
                                onClick = {
                                    if (currentRoute != "profile") {
                                        navController.navigate("profile")
                                    }
                                }
                            )
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "catalog",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("catalog") {
                            CatalogScreen(
                                viewModel = catalogViewModel,
                                onListingClick = { listingId ->
                                    navController.navigate("detail/$listingId")
                                },
                                onCreateClick = {
                                    navController.navigate("create")
                                }
                            )
                        }
                        composable(
                            route = "detail/{listingId}",
                            arguments = listOf(navArgument("listingId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val listingId = backStackEntry.arguments?.getString("listingId") ?: ""
                            val detailViewModel = remember(listingId) { ListingDetailViewModel(listingId) }
                            ListingDetailScreen(
                                viewModel = detailViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("create") {
                            val createViewModel: CreateListingViewModel = viewModel()
                            CreateListingScreen(
                                viewModel = createViewModel,
                                telegramId = profileViewModel.telegramIdInput.toLongOrNull() ?: 123456789L,
                                onBack = {
                                    catalogViewModel.fetchListings()
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable("profile") {
                            ProfileScreen(
                                viewModel = profileViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
