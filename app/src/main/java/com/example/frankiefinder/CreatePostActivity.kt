package com.example.frankiefinder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.frankiefinder.ui.theme.FrankieFinderTheme

/**
 * The create-post activity of Frankie Finder.
 * Started from the bottom bar's Post tab with an explicit intent.
 * When a post is created, it returns RESULT_OK so the timeline knows to reload, then closes.
 */
class CreatePostActivity : ComponentActivity() {
    /**
     * Sets up the create-post screen when the activity is created.
     * @param savedInstanceState (Bundle?) saved state if the activity is being recreated.
     * @return (Unit) nothing; displays the create-post screen.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FrankieFinderTheme {
                val frankieViewModel: FrankieViewModel = viewModel()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CreatePostScreen(
                        viewModel = frankieViewModel,
                        modifier = Modifier.padding(innerPadding),
                        onPostCreated = {
                            // Tell MainActivity a post was made, then close this screen
                            this@CreatePostActivity.setResult(RESULT_OK)
                            this@CreatePostActivity.finish()
                        },
                        onCancel = {
                            // No photo was taken: close without posting
                            this@CreatePostActivity.finish()
                        }
                    )
                }
            }
        }
    }
}

