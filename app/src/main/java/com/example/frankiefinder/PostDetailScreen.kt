package com.example.frankiefinder

import android.text.format.DateUtils
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel


/**
 * Displays the full details of one Frankie post.
 * Gets PostDetailViewModel, asks it to load the post with the given ID,
 * and shows either the post or a "Post not found" message.
 * @param postID (Int) the ID of the post to show, passed in from the intent extra.
 * @param modifier (Modifier) layout modifier passed in from the parent.
 * @return (Unit) nothing; draws the post detail UI.
 */
@Composable
fun PostDetailScreen(postID: Int, modifier: Modifier = Modifier) {
    val postDetailViewModel: PostDetailViewModel = viewModel()

    // Ask the ViewModel to load the post with this ID
    postDetailViewModel.loadPost(postID)

    val post = postDetailViewModel.post

    if (post == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Post not found",
                style = MaterialTheme.typography.titleLarge
            )
        }
    } else {
        PostDetailContent(post = post, modifier = modifier)
    }
}


/**
 * Displays a post's photo, username, location, time posted, and full caption.
 * @param post (Post) the post to display.
 * @param modifier (Modifier) layout modifier passed in from the parent, such as padding.
 * @return (Unit) nothing; draws the post's details.
 */
@Composable
fun PostDetailContent(post: Post, modifier: Modifier = Modifier) {
    // Turns the timestamp into text
    val timeAgo = DateUtils.getRelativeTimeSpanString(post.timestamp).toString()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Image(
            painter = painterResource(post.photo),
            contentDescription = post.caption,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(350.dp)
        )
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = post.username,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = post.location,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = timeAgo,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Text(
                text = post.caption,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}
