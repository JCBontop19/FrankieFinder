// CreatePostActivity.kt: The activity that opens after a photo is taken, for finishing a new post.
package com.example.frankiefinder

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.frankiefinder.ui.theme.FrankieFinderTheme

/**
 * The create-post activity of Frankie Finder.
 * Started from the bottom bar's Post button with an explicit intent after taking a photo.
 * Shows the preview of the photo, caption, and location selectors.
 */
class CreatePostActivity : ComponentActivity() {
    private val viewModel: FrankieViewModel by viewModels()

    /**
     * Sets up the create-post screen when the activity is created.
     * @param savedInstanceState (Bundle?) saved state if the activity is being recreated.
     * @return (Unit) nothing; displays the create-post screen.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Get the username and photo sent from the main screen
        intent.getStringExtra("username")?.let { viewModel.onUserChange(it) }
        intent.getStringExtra("photoUri")?.let { uriString ->
            viewModel.onPhotoChange(Uri.parse(uriString))
        }

        enableEdgeToEdge()
        setContent {
            FrankieFinderTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CreatePostScreen(
                        viewModel = viewModel,
                        onCancel = ::finish,
                        onPost = ::finish,
                        modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }

}

