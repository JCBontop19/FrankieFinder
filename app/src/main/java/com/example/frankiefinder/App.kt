package com.example.frankiefinder

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat.startActivity
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import java.io.File
import androidx.compose.runtime.saveable.rememberSaveable

/**
 * The app's main structure: a bottom bar of buttons and a NavHost holding every screen.
 * Passes MainActivity's FrankieViewModel to every screen so they share the same data.
 * @param frankieViewModel (FrankieViewModel) the ViewModel created by MainActivity.
 * @return (Unit) nothing; draws the app.
 */
@Composable
fun App(frankieViewModel: FrankieViewModel) {
    //NavController
    val navController = rememberNavController()

    // Needed to start CreatePostActivity from the Post button
    val context = LocalContext.current

    // Where the camera saves the photo. rememberSaveable keeps it if the phone rotates
    // while the camera is open
    var tempPhotoUri by rememberSaveable { mutableStateOf<Uri?>(null) }

    // Opens the camera app, then CreatePostActivity if a photo was taken
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempPhotoUri != null) {
            val intent = Intent(context, CreatePostActivity::class.java).apply {
                putExtra("username", frankieViewModel.currentUsername)
                putExtra("photoUri", tempPhotoUri.toString())
            }
            context.startActivity(intent)
        }
    }

    // Clears the user's data and returns to the start screen
    val onLogout: () -> Unit = {
        frankieViewModel.logout()
        val intent = Intent(context, StartActivity::class.java).apply {}
        context.startActivity(intent)
    }

    Scaffold(
        bottomBar = {
            BottomButtonBar(
                navController = navController,
                onPostClick = {
                    // The camera needs a file to save to before it opens
                    val uri = createTempImageUri(context)
                    tempPhotoUri = uri
                    cameraLauncher.launch(uri)
                }
            )
        }
    ) { innerPadding ->
        //NavHost
        NavHost(
            navController = navController,
            startDestination = "timeline",
            modifier = Modifier.padding(innerPadding)
        ) {
            navigationGraph(
                navController = navController,
                viewModel = frankieViewModel,
                onLogout = onLogout
            )
        }
    }
}

/**
 * Creates a Uri for a new photo file in the app's cache folder.
 * Uses FileProvider because other apps, like the camera, can't access the app's files directly.
 * @param context (Context) used to find the cache folder and the app's package name.
 * @return (Uri) the content Uri the camera should save the photo to.
 */
fun createTempImageUri(context: Context): Uri {
    val imageDir = File(context.cacheDir, "images").apply { mkdirs() }
    val imageFile = File(imageDir, "post_photo_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        imageFile
    )
}

//NavGraph
/**
 * Every screen the NavHost can show, by route.
 * @param navController (NavController) passed to each screen so it can navigate.
 * @param viewModel (FrankieViewModel) the app's shared ViewModel.
 * @param onLogout (() -> Unit) called when Log out is tapped on the profile screen.
 * @return (Unit) nothing; adds the destinations to the graph.
 */
fun NavGraphBuilder.navigationGraph(
    navController: NavController,
    viewModel: FrankieViewModel,
    onLogout: () -> Unit,
    //finish: () -> Unit
) {
    composable("timeline") {
        PostListScreen(viewModel, onPostClick = { navController.navigate("detail") })
    }
    composable("detail") {
        PostDetailScreen(navController, viewModel)
    }
    composable("profile") {
        ProfileScreen(viewModel = viewModel, onLogout = onLogout)
    }
}

/**
 * The bottom bar: three text buttons for Timeline, Post, and Profile.
 * Timeline and Profile switch screens with Navigation; Post opens CreatePostActivity.
 * @param navController (NavController) used to switch screens.
 * @param onPostClick (() -> Unit) called when the Post button is tapped.
 * @return (Unit) nothing; draws the bottom bar.
 */
@Composable
fun BottomButtonBar(
    navController: NavController,
    onPostClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        Button(onClick = { switchTab(navController, "timeline") }) {
            Text(text = stringResource(R.string.nav_timeline))
        }
        Button(onClick = onPostClick) {
            Text(text = stringResource(R.string.nav_post))
        }
        Button(onClick = { switchTab(navController, "profile") }) {
            Text(text = stringResource(R.string.nav_profile))
        }
    }
}


/**
 * Switches to a bottom-bar screen without piling up copies on the back stack.
 * @param navController (NavController) used to navigate.
 * @param route (String) the screen to switch to.
 * @return (Unit) nothing; navigates.
 */
fun switchTab(navController: NavController, route: String) {
    navController.navigate(route) {
        // Go back to the timeline first so screens don't pile up
        popUpTo("timeline") { saveState = true }
        // Don't open a second copy of a screen that's already showing
        launchSingleTop = true
        // Bring back the screen's previous state (e.g. scroll position)
        restoreState = true
    }
}