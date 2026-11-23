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
 * The timeline activity of Frankie Finder.
 * Only launches PostListScreen, which displays every Frankie post.
 */
class PostListActivity : ComponentActivity() {
    /**
     * Sets up the timeline screen when the activity is created.
     * @param savedInstanceState (Bundle?) saved state if the activity is being recreated, otherwise null.
     * @return (Unit) nothing; displays the timeline screen.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FrankieFinderTheme() {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    PostListScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}