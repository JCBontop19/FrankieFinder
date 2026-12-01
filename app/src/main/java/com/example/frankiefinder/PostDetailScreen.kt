package com.example.frankiefinder

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

/**
 * Displays the full details of one Frankie post.
 * Loads the post with the given ID from the shared FrankieViewModel.
 * @param viewModel (FrankieViewModel) the app's shared ViewModel.
 * @param postID (Int) the ID of the post to show, read from the navigation route.
 * @param modifier (Modifier) layout modifier passed in from the parent.
 * @return (Unit) nothing; draws the post detail UI.
 */
@Composable
fun PostDetailScreen(
    viewModel: FrankieViewModel,
    postID: Int,
    modifier: Modifier = Modifier
) {
    // Load the post only when the ID changes, not on every redraw
    LaunchedEffect(postID) {
        viewModel.loadPost(postID)
    }

    PostDetailContent(post = viewModel.post, modifier = modifier)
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

    // The empty post (ID -1) has blank text, so show the resource strings instead
    val isEmptyPost = post.postID == -1
    val username = if (isEmptyPost) stringResource(R.string.user_unknown) else post.username
    val caption = if (isEmptyPost) stringResource(R.string.caption_unavailable) else post.caption
    val location = if (isEmptyPost) stringResource(R.string.location_none) else post.location

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        AsyncImage(
            model = post.photo,
            contentDescription = caption,
            contentScale = ContentScale.Crop,
            placeholder = painterResource(R.drawable.missingphoto),
            error = painterResource(R.drawable.missingphoto),
            modifier = Modifier
                .fillMaxWidth()
                .height(350.dp)
        )
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = username,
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
                    text = location,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = timeAgo,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Text(
                text = caption,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}
