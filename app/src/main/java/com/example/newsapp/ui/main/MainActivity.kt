package com.example.newsapp.ui.main

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.newsapp.R
import com.example.newsapp.ui.auth.AuthViewModel
import com.example.newsapp.ui.screens.ArticleDetailScreen
import com.example.newsapp.ui.screens.BookmarksScreen
import com.example.newsapp.ui.screens.CategoryScreen
import com.example.newsapp.ui.screens.HomeScreen
import com.example.newsapp.ui.screens.LoginScreen
import com.example.newsapp.ui.screens.RegisterScreen
import com.example.newsapp.ui.screens.SearchScreen
import com.example.newsapp.ui.screens.WriteNewsScreen
import com.example.newsapp.ui.theme.NewsAppTheme
import dagger.hilt.android.AndroidEntryPoint

// ─── Type-Safe Routes ───────────────────────────────────────────

sealed class Screen(
    val route: String,
    val titleRes: Int,
    val icon: ImageVector,
    val showInBottomNav: Boolean = false,
    val showTopBar: Boolean = true,
    val showFab: Boolean = false
) {
    data object Home : Screen(
        route = "home",
        titleRes = R.string.title_home,
        icon = Icons.Default.Home,
        showInBottomNav = true
    )
    data object Category : Screen(
        route = "category",
        titleRes = R.string.title_categories,
        icon = Icons.Default.Category,
        showInBottomNav = true
    )
    data object Search : Screen(
        route = "search",
        titleRes = R.string.title_search,
        icon = Icons.Default.Search,
        showInBottomNav = true
    )
    data object Bookmarks : Screen(
        route = "bookmarks",
        titleRes = R.string.title_bookmarks,
        icon = Icons.Default.Bookmark,
        showInBottomNav = true
    )
    data object Login : Screen(
        route = "login",
        titleRes = R.string.title_login,
        icon = Icons.Default.Lock,
        showTopBar = false
    )
    data object Register : Screen(
        route = "register",
        titleRes = R.string.title_register,
        icon = Icons.Default.PersonAdd,
        showTopBar = false
    )
    data object WriteNews : Screen(
        route = "write_news?articleId={articleId}",
        titleRes = R.string.title_write_news,
        icon = Icons.Default.Add,
        showFab = false,
        showTopBar = false
    )
    data object Detail : Screen(
        route = "detail/{articleId}",
        titleRes = R.string.title_article_detail,
        icon = Icons.Default.Home,
        showFab = false,
        showTopBar = false
    )

    companion object {
        val bottomNavItems = listOf(Home, Category, Search, Bookmarks)
        val all = listOf(Home, Category, Search, Bookmarks, Login, Register, WriteNews, Detail)

        fun fromRoute(route: String?): Screen? = all.find {
            route?.startsWith(it.route.substringBefore("?")) == true
        }
    }
}

// ─── Activity ───────────────────────────────────────────────────

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    companion object {
        private const val TAG = "MainActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate")

        enableEdgeToEdge()

        setContent {
            NewsAppTheme {
                NewsApp()
            }
        }
    }
}

// ─── Root Composable ────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewsApp(
    navController: NavHostController = rememberNavController()
) {
    val authViewModel: AuthViewModel = hiltViewModel()
    val mainViewModel: MainViewModel = hiltViewModel()

    val currentUser by authViewModel.sessionManager.currentUser.collectAsStateWithLifecycle()
    val isAdmin by mainViewModel.isAdmin.collectAsStateWithLifecycle()

    var showSplash by remember { mutableStateOf(true) }

    LaunchedEffect(currentUser) {
        if (showSplash) {
            // Give session manager a tiny bit of time if needed,
            // though collectAsStateWithLifecycle will get the initial value from DataStore flow.
            showSplash = false
        }
    }

    if (showSplash) {
        // Simple splash or loading indicator
        Box(modifier = Modifier.fillMaxSize()) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
        return
    }

    val snackbarHostState = remember { SnackbarHostState() }

    // Redirect to login if user becomes null (logged out)
    LaunchedEffect(currentUser) {
        if (currentUser == null) {
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    // Collect one-time UI events (errors, success messages)
    LaunchedEffect(Unit) {
        mainViewModel.uiEvent.collect { event ->
            when (event) {
                is UiEvent.ShowError -> snackbarHostState.showSnackbar(
                    message = event.message,
                    duration = SnackbarDuration.Long,
                    withDismissAction = true
                )
                is UiEvent.ShowMessage -> {
                    val result = snackbarHostState.showSnackbar(
                        message = event.message,
                        duration = SnackbarDuration.Short,
                        actionLabel = "Dismiss"
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        snackbarHostState.currentSnackbarData?.dismiss()
                    }
                }
            }
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentScreen = Screen.fromRoute(currentDestination?.route)

    val showBottomBar = currentScreen?.showInBottomNav == true
    val showTopBar = currentScreen?.showTopBar == true
    val showFab = currentScreen == Screen.Home && isAdmin

    var showExitDialog by rememberSaveable { mutableStateOf(false) }
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

    // Handle back press for exit confirmation on Home
    BackHandler(enabled = currentScreen == Screen.Home) {
        showExitDialog = true
    }

    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            AnimatedVisibility(
                visible = showTopBar,
                enter = fadeIn(tween(300)),
                exit = fadeOut(tween(300))
            ) {
                TopAppBar(
                    title = {
                        Text(
                            text = currentScreen?.let { stringResource(it.titleRes) } ?: "",
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    navigationIcon = {
                        if (currentScreen != Screen.Home && currentScreen != Screen.Login) {
                            IconButton(onClick = { navController.navigateUp() }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = "Navigate back"
                                )
                            }
                        }
                    },
                    actions = {
                        if (currentUser != null && currentScreen != Screen.Login) {
                            IconButton(
                                onClick = { showLogoutDialog = true }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = "Logout"
                                )
                            }
                        }
                    },
                    scrollBehavior = scrollBehavior,
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        scrolledContainerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        },
        bottomBar = {
            AnimatedVisibility(
                visible = showBottomBar,
                enter = fadeIn(tween(300)),
                exit = fadeOut(tween(300))
            ) {
                NavigationBar {
                    Screen.bottomNavItems.forEach { screen ->
                        val selected = currentDestination?.hierarchy?.any {
                            it.route?.startsWith(screen.route) == true
                        } == true

                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = screen.icon,
                                    contentDescription = stringResource(screen.titleRes)
                                )
                            },
                            label = { Text(stringResource(screen.titleRes)) },
                            selected = selected,
                            alwaysShowLabel = true,
                            onClick = {
                                if (!selected) {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = showFab,
                enter = fadeIn(tween(300)),
                exit = fadeOut(tween(300))
            ) {
                FloatingActionButton(
                    onClick = { navController.navigate("write_news") },
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Write new article"
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = if (currentUser != null) Screen.Home.route else Screen.Login.route,
                enterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { it },
                        animationSpec = tween(300)
                    ) + fadeIn(tween(300))
                },
                exitTransition = {
                    slideOutHorizontally(
                        targetOffsetX = { -it / 3 },
                        animationSpec = tween(300)
                    ) + fadeOut(tween(300))
                },
                popEnterTransition = {
                    slideInHorizontally(
                        initialOffsetX = { -it / 3 },
                        animationSpec = tween(300)
                    ) + fadeIn(tween(300))
                },
                popExitTransition = {
                    slideOutHorizontally(
                        targetOffsetX = { it },
                        animationSpec = tween(300)
                    ) + fadeOut(tween(300))
                }
            ) {
                composable(Screen.Login.route) {
                    LoginScreen(navController)
                }
                composable(Screen.Register.route) {
                    RegisterScreen(navController)
                }
                composable(Screen.Home.route) {
                    HomeScreen(navController)
                }
                composable(Screen.Category.route) {
                    CategoryScreen(navController)
                }
                composable(Screen.Search.route) {
                    SearchScreen(navController)
                }
                composable(Screen.Bookmarks.route) {
                    BookmarksScreen(navController)
                }
                composable(
                    route = Screen.WriteNews.route,
                    arguments = listOf(
                        navArgument("articleId") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        }
                    )
                ) { backStackEntry ->
                    val articleId = backStackEntry.arguments?.getString("articleId")
                    WriteNewsScreen(navController, articleId = articleId)
                }
                composable(
                    route = Screen.Detail.route,
                    arguments = listOf(
                        navArgument("articleId") {
                            type = NavType.StringType
                            nullable = false
                        }
                    )
                ) { backStackEntry ->
                    val articleId = backStackEntry.arguments?.getString("articleId")
                    ArticleDetailScreen(navController, articleId)
                }
            }
        }
    }

    // ─── Exit Confirmation Dialog ───────────────────────────────
    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Exit App") },
            text = { Text("Are you sure you want to exit the application?") },
            confirmButton = {
                TextButton(onClick = {
                    showExitDialog = false
                    navController.context.findActivity()?.finish()
                }) {
                    Text("Exit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // ─── Logout Confirmation Dialog ─────────────────────────────
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout") },
            text = { Text("Are you sure you want to sign out?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        authViewModel.logout()
                        navController.navigate(Screen.Login.route) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }
                ) {
                    Text("Logout", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// ─── Extensions ─────────────────────────────────────────────────

private fun Context.findActivity(): ComponentActivity? {
    var context = this
    while (context is android.content.ContextWrapper) {
        if (context is ComponentActivity) return context
        context = context.baseContext
    }
    return null
}