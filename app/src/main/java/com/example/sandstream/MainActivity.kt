package com.example.sandstream

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    bottomBar = {
                        if (currentRoute == "catalog" || currentRoute == "profile") {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .navigationBarsPadding()
                                    .padding(horizontal = 20.dp, vertical = 2.dp),
                                shape = RoundedCornerShape(
                                    topStart = 0.dp,
                                    topEnd = 0.dp,
                                    bottomStart = 20.dp,
                                    bottomEnd = 20.dp
                                ),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                tonalElevation = 2.dp
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                                ) {
                                    Surface(
                                        modifier = Modifier.weight(1f).height(44.dp).clickable {
                                            if (currentRoute != "catalog") {
                                                navController.navigate("catalog") {
                                                    popUpTo("catalog") { inclusive = true }
                                                }
                                            }
                                        },
                                        shape = RoundedCornerShape(topStart = 0.dp, bottomStart = 20.dp, topEnd = 0.dp, bottomEnd = 0.dp),
                                        color = if (currentRoute == "catalog") MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Default.Home,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp),
                                                tint = if (currentRoute == "catalog") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                "Каталог",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (currentRoute == "catalog") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }

                                    Surface(
                                        modifier = Modifier.weight(1f).height(44.dp).clickable {
                                            if (currentRoute != "profile") {
                                                navController.navigate("profile")
                                            }
                                        },
                                        shape = RoundedCornerShape(topStart = 0.dp, bottomStart = 0.dp, topEnd = 0.dp, bottomEnd = 20.dp),
                                        color = if (currentRoute == "profile") MaterialTheme.colorScheme.primary else androidx.compose.ui.graphics.Color.Transparent
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Default.Person,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp),
                                                tint = if (currentRoute == "profile") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                "Профиль",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (currentRoute == "profile") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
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
                                onBack = { navController.popBackStack() },
                                onCreateClick = { navController.navigate("create") }
                            )
                        }
                    }
                }
            }
        }
    }
}
