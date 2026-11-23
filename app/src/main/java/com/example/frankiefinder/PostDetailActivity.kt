package com.example.frankiefinder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.frankiefinder.ui.theme.FrankieFinderTheme


/**
 * The post detail activity of Frankie Finder.
 * Started from the timeline with an explicit intent that carries the clicked post's ID,
 * then launches PostDetailScreen to show that post.
 */
class PostDetailActivity : ComponentActivity() {
    companion object {
        /** The intent extra key for the post ID */
        const val EXTRA_POST_ID = "POST_ID"
    }

    /**
     * Reads the post ID from the intent that started this activity and shows that post.
     * @param savedInstanceState (Bundle?) saved state if the activity is being recreated, otherwise null.
     * @return (Unit) nothing; displays the detail screen.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Get the post ID stored in the intent that started this activity.
            // If no ID is found, use -1, which matches no post.
            val postID = intent.getIntExtra(EXTRA_POST_ID, -1)

            FrankieFinderTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    PostDetailScreen(
                        postID = postID,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}