package com.example.frankiefinder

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
 * Started from the bottom bar's Post button with an explicit intent.
 * Shows a placeholder screen until making a post is built; Back returns to the timeline.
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
        intent.getStringExtra("username")?.let {viewModel.onUserChange(it) }

        enableEdgeToEdge()
        setContent {
            FrankieFinderTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CreatePostScreen(
                        viewModel = viewModel,
                        onCancel = ::finish,
                        /*onPost = { }
                        },*/
                        modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }

}

