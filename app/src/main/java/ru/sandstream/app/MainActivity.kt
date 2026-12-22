package ru.sandstream.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.net.Uri
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.FirebaseApp
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import ru.sandstream.app.ui.screens.*
import ru.sandstream.app.ui.theme.SandStreamTheme
import ru.sandstream.app.ui.viewmodel.*

class MainActivity : ComponentActivity() {
    private var pendingPushConversationId by mutableStateOf<String?>(null)
    private var pendingPushListingTitle by mutableStateOf("")

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    companion object {
        const val EXTRA_CONVERSATION_ID = "conversation_id"
        const val EXTRA_LISTING_TITLE = "listing_title"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        readPushIntent(intent)
        if (
            FirebaseApp.getApps(this).isNotEmpty() &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        enableEdgeToEdge()
        hideNavigationBar()
        setContent {
            SandStreamTheme {
                val navController = rememberNavController()
                val catalogViewModel: CatalogViewModel = viewModel()
                val profileViewModel: ProfileViewModel = viewModel()
                val registrationViewModel: RegistrationViewModel = viewModel()
                val chatListViewModel: ChatListViewModel = viewModel()

                LaunchedEffect(
                    pendingPushConversationId,
                    pendingPushListingTitle,
                    profileViewModel.isSessionChecked,
                    profileViewModel.currentUser
                ) {
                    val conversationId = pendingPushConversationId
                    if (conversationId != null && profileViewModel.isSessionChecked) {
                        if (profileViewModel.currentUser != null) {
                            val title = Uri.encode(pendingPushListingTitle)
                            navController.navigate(
                                "chat/$conversationId?listingTitle=$title&otherUserName="
                            ) { launchSingleTop = true }
                            pendingPushConversationId = null
                            pendingPushListingTitle = ""
                        } else {
                            navController.navigate("profile") { launchSingleTop = true }
                        }
                    }
                }

                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                // Refresh the seller's listings whenever the Profile tab becomes active.
                LaunchedEffect(currentRoute) {
                    if (currentRoute == "profile") {
                        profileViewModel.refreshMyListings()
                    }
                    if (currentRoute == "messages") {
                        chatListViewModel.refresh()
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        if (currentRoute == "catalog" || currentRoute == "profile") {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .navigationBarsPadding(),
                                color = Color(0xFF17384D),
                                tonalElevation = 2.dp
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                                ) {
                                    Surface(
                                        modifier = Modifier.weight(1f).fillMaxHeight().clickable {
                                            if (currentRoute != "catalog") {
                                                navController.navigate("catalog") {
                                                    popUpTo("catalog") { inclusive = true }
                                                }
                                            }
                                        },
                                        color = if (currentRoute == "catalog") Color(0xFFE97828) else Color(0xFF29475B)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Default.Home,
                                                contentDescription = null,
                                                modifier = Modifier.size(20.dp),
                                                tint = if (currentRoute == "catalog") MaterialTheme.colorScheme.onPrimary else Color(0xFFE7EDF1)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                "Каталог",
                                                style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                                                color = if (currentRoute == "catalog") MaterialTheme.colorScheme.onPrimary else Color(0xFFE7EDF1),
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }

                                    Surface(
                                        modifier = Modifier.weight(1f).fillMaxHeight().clickable {
                                            if (currentRoute != "profile") {
                                                navController.navigate("profile")
                                            }
                                        },
                                        color = if (currentRoute == "profile") Color(0xFFE97828) else Color(0xFF29475B)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Default.Person,
                                                contentDescription = null,
                                                modifier = Modifier.size(20.dp),
                                                tint = if (currentRoute == "profile") MaterialTheme.colorScheme.onPrimary else Color(0xFFE7EDF1)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                "Профиль",
                                                style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                                                color = if (currentRoute == "profile") MaterialTheme.colorScheme.onPrimary else Color(0xFFE7EDF1),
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
                        modifier = Modifier.padding(innerPadding),
                        enterTransition = { slideInHorizontally(initialOffsetX = { it }) + fadeIn() },
                        exitTransition = { slideOutHorizontally(targetOffsetX = { -it / 3 }) + fadeOut() },
                        popEnterTransition = { slideInHorizontally(initialOffsetX = { -it / 3 }) + fadeIn() },
                        popExitTransition = { slideOutHorizontally(targetOffsetX = { it }) + fadeOut() }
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
                        ) {
                            val detailViewModel: ListingDetailViewModel = viewModel()
                            ListingDetailScreen(
                                viewModel = detailViewModel,
                                onBack = { navController.popBackStack() },
                                onWriteClick = { listingId ->
                                    if (!profileViewModel.isSessionChecked || profileViewModel.currentUser == null) {
                                        navController.navigate("profile")
                                    } else {
                                        chatListViewModel.openListingConversation(
                                            listingId = listingId,
                                            onOpened = { conversation ->
                                                val title = Uri.encode(conversation.listing_title)
                                                val name = Uri.encode(
                                                    listOf(conversation.other_user.first_name, conversation.other_user.last_name)
                                                        .filter { it.isNotBlank() }.joinToString(" ")
                                                )
                                                navController.navigate("chat/${conversation.id}?listingTitle=$title&otherUserName=$name")
                                            },
                                            onError = { message ->
                                                Toast.makeText(this@MainActivity, message, Toast.LENGTH_LONG).show()
                                            }
                                        )
                                    }
                                }
                            )
                        }
                        composable(
                            route = "create?listingId={listingId}",
                            arguments = listOf(navArgument("listingId") {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            })
                        ) {
                            val createViewModel: CreateListingViewModel = viewModel()
                            CreateListingScreen(
                                viewModel = createViewModel,
                                onBack = {
                                    catalogViewModel.fetchListings()
                                    profileViewModel.refreshMyListings()
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable("profile") {
                            ProfileScreen(
                                viewModel = profileViewModel,
                                onBack = { navController.popBackStack() },
                                onCreateClick = { navController.navigate("create") },
                                onRegistrationClick = { navController.navigate("register") },
                                onEditClick = { listingId -> navController.navigate("create?listingId=$listingId") },
                                onListingDeleted = { catalogViewModel.fetchListings() },
                                onMessagesClick = { navController.navigate("messages") }
                            )
                        }
                        composable("messages") {
                            ChatListScreen(
                                viewModel = chatListViewModel,
                                onBack = { navController.popBackStack() },
                                onConversationClick = { conversation ->
                                    val title = Uri.encode(conversation.listing_title)
                                    val name = Uri.encode(
                                        listOf(conversation.other_user.first_name, conversation.other_user.last_name)
                                            .filter { it.isNotBlank() }.joinToString(" ")
                                    )
                                    navController.navigate("chat/${conversation.id}?listingTitle=$title&otherUserName=$name")
                                }
                            )
                        }
                        composable(
                            route = "chat/{conversationId}?listingTitle={listingTitle}&otherUserName={otherUserName}",
                            arguments = listOf(
                                navArgument("conversationId") { type = NavType.IntType },
                                navArgument("listingTitle") { type = NavType.StringType; defaultValue = "" },
                                navArgument("otherUserName") { type = NavType.StringType; defaultValue = "" }
                            )
                        ) { entry ->
                            val chatViewModel: ChatViewModel = viewModel()
                            val currentUserId = profileViewModel.currentUser?.id
                            if (currentUserId == null) {
                                LaunchedEffect(Unit) { navController.navigate("profile") }
                            } else {
                                ChatScreen(
                                    conversationId = entry.arguments?.getInt("conversationId") ?: 0,
                                    listingTitle = entry.arguments?.getString("listingTitle").orEmpty(),
                                    otherUserName = entry.arguments?.getString("otherUserName").orEmpty(),
                                    currentUserId = currentUserId,
                                    viewModel = chatViewModel,
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                        composable("register") {
                            RegistrationScreen(
                                onBack = {
                                    registrationViewModel.clearMessages()
                                    navController.popBackStack()
                                },
                                onSubmit = { firstName, lastName, email, password ->
                                    registrationViewModel.register(firstName, lastName, email, password) { user ->
                                        profileViewModel.setAuthenticated(user)
                                        navController.navigate("profile") {
                                            popUpTo("register") { inclusive = true }
                                        }
                                    }
                                },
                                isLoading = registrationViewModel.isLoading,
                                errorMessage = registrationViewModel.errorMessage
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        readPushIntent(intent)
    }

    private fun readPushIntent(intent: Intent?) {
        pendingPushConversationId = intent?.getStringExtra(EXTRA_CONVERSATION_ID)
        pendingPushListingTitle = intent?.getStringExtra(EXTRA_LISTING_TITLE).orEmpty()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideNavigationBar()
    }


    private fun hideNavigationBar() {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            hide(WindowInsetsCompat.Type.navigationBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
}
