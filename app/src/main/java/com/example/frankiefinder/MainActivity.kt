package com.example.frankiefinder

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.frankiefinder.ui.theme.FrankieFinderTheme

/**
 * The main activity: hosts the timeline, detail,and profile screens
 *      through Compose Navigation.
 */
class MainActivity : ComponentActivity() {
    /**
     * Sets up the app's content when the activity is created.
     * @param savedInstanceState (Bundle?) saved state if the activity is being recreated.
     * @return (Unit) nothing; displays the app.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FrankieFinderTheme {
                FrankieApp()
            }
        }
    }
}

/**
 * The app's main structure: a bottom navigation bar and a NavHost holding every screen.
 * Creates ONE FrankieViewModel here (scoped to the activity) and passes it to every screen,
 *      so they all share the same data.
 * @return (Unit) nothing; draws the app.
 */
@Composable
fun FrankieApp() {
    val navController = rememberNavController()
    val frankieViewModel: FrankieViewModel = viewModel()

    // Which screen is showing right now, used to highlight the right tab
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // Opens CreatePostActivity and reloads the timeline if a post was made
    val context = LocalContext.current
    val createPostLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            frankieViewModel.loadPosts()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            // Hide the bottom bar on the detail screen
            if (currentRoute != Routes.DETAIL) {
                FrankieBottomBar(
                    navController = navController,
                    currentRoute = currentRoute,
                    onPostClick = {
                        // EXPLICIT intent: open the create-post activity
                        val intent = Intent(context, CreatePostActivity::class.java)
                        createPostLauncher.launch(intent)
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.TIMELINE,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.TIMELINE) {
                PostListScreen(
                    viewModel = frankieViewModel,
                    onPostClick = { postID -> navController.navigate(Routes.detail(postID)) }
                )
            }
            composable(Routes.PROFILE) {
                ProfileScreen()
            }
            composable(
                route = Routes.DETAIL,
                arguments = listOf(navArgument(Routes.POST_ID_ARG) { type = NavType.IntType })
            ) { entry ->
                // Read the post ID out of the route; -1 (the empty post) if it's missing
                val postID = entry.arguments?.getInt(Routes.POST_ID_ARG) ?: -1
                PostDetailScreen(viewModel = frankieViewModel, postID = postID)
            }
        }
    }
}

/**
 * The bottom navigation bar with the Timeline, Post, and Profile tabs.
 * Timeline and Profile switch screens with Navigation; Post opens CreatePostActivity.
 * @param navController (NavHostController) used to switch screens.
 * @param currentRoute (String?) the route showing now, so its tab is highlighted.
 * @param onPostClick (() -> Unit) called when the Post tab is tapped.
 * @return (Unit) nothing; draws the bottom bar.
 */
@Composable
fun FrankieBottomBar(
    navController: NavHostController,
    currentRoute: String?,
    onPostClick: () -> Unit
) {
    NavigationBar {
        bottomNavItems.forEach { item ->
            // The Post tab opens an activity, so it's never the "current" tab
            val isPostTab = item.route == Routes.POST

            NavigationBarItem(
                selected = !isPostTab && currentRoute == item.route,
                onClick = {
                    if (isPostTab) {
                        onPostClick()
                    } else {
                        navController.navigate(item.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = { Icon(item.icon, contentDescription = null) },
                label = { Text(stringResource(item.label)) }
            )
        }
    }
}