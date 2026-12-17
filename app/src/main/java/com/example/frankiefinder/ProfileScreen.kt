// ProfileScreen.kt: The profile UI: the username, the user's own posts, and Log out.
package com.example.frankiefinder

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * The profile screen: the current user's username, how many posts they've made,
 * a list of only their posts, and a Log out button in the top bar.
 * @param viewModel (FrankieViewModel) the app's shared ViewModel.
 * @param onLogout (() -> Unit) called when Log out is tapped.
 * @param modifier (Modifier) layout modifier passed in from the parent.
 * @return (Unit) nothing; draws the profile screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: FrankieViewModel,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Load posts once if the timeline hasn't already
    LaunchedEffect(Unit) {
        if (viewModel.posts.isEmpty()) viewModel.loadPosts()
    }

    val userPosts = viewModel.userPosts

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.profile_screen_title)) },
                actions = {
                    // Anything in "actions" is placed on the right side of the bar
                    OutlinedButton(onClick = onLogout) {
                        Text(stringResource(R.string.logout_button))
                    }
                }
            )
        }
    ) { innerPadding ->
        // ONE scrolling list: header first, then the posts
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),   // keeps content from sliding under the top bar
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)  // same spacing as the timeline
        ) {
            // Header: username and post count
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = viewModel.currentUsername,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.sighting_count, userPosts.size),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Empty state
            if (userPosts.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.no_user_posts),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Only this user's posts, using the same card as the timeline
            items(userPosts, key = { post -> post.postID }) { post ->
                PostCard(post = post)
            }
        }
    }
}