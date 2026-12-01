package com.example.frankiefinder

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource

/**
 * Placeholder for the create-post screen (camera, caption, location).
 * @param modifier (Modifier) layout modifier passed in from the parent.
 * @param onPostCreated (() -> Unit) called after a post is successfully created.
 * @return (Unit) nothing; draws the placeholder.
 */
@Composable
fun CreatePostScreen(modifier: Modifier = Modifier, onPostCreated: () -> Unit = {}) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(R.string.post_screen_title),
            style = MaterialTheme.typography.headlineMedium
        )
    }
}

/**
 * Placeholder for the profile screen (username, log out).
 * @param modifier (Modifier) layout modifier passed in from the parent.
 * @return (Unit) nothing; draws the placeholder.
 */
@Composable
fun ProfileScreen(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(R.string.profile_screen_title),
            style = MaterialTheme.typography.headlineMedium
        )
    }
}