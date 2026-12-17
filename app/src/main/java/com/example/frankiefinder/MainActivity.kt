// MainActivity.kt: The main activity, which shows the timeline, detail, and profile screens.
package com.example.frankiefinder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.frankiefinder.ui.theme.FrankieFinderTheme

/**
 * The main activity of Frankie Finder.
 * Only shows App(), which holds the timeline, detail, and profile screens using Navigation.
 */
class MainActivity : ComponentActivity() {
    private val viewModel: FrankieViewModel by viewModels()

    /**
     * Sets up the app's content when the activity is created.
     * @param savedInstanceState (Bundle?) saved state if the activity is being recreated.
     * @return (Unit) nothing; displays the app.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        // Get the username sent from StartActivity
        if (viewModel.currentUsername.isEmpty()) {
            viewModel.onUserChange(intent.getStringExtra("username") ?: "")
        }
        enableEdgeToEdge()
        setContent {
            FrankieFinderTheme {
                // A surface container using the background color from the theme
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    App(viewModel)
                }
            }
        }
    }

    /**
     * Reloads the timeline whenever the user returns, so a post they just made shows up.
     * @return (Unit) nothing; updates the ViewModel's posts.
     */
    override fun onResume() {
        super.onResume()
        viewModel.loadPosts()
    }
}
