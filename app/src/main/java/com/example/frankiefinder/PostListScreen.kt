package com.example.frankiefinder

import android.content.Intent
import android.text.format.DateUtils
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import androidx.compose.foundation.lazy.items


/**
 * Displays the timeline: a scrolling list of every Frankie post.
 * Gets the posts from PostListViewModel. Tapping a post starts PostDetailActivity
 * with an explicit intent, passing only that post's ID.
 * @param modifier (Modifier) layout modifier passed in from the parent.
 * @return (Unit) nothing; draws the timeline UI.
 */
@Composable
fun PostListScreen(modifier: Modifier = Modifier) {
    // An intent needs a context: the activity that is launching it
    val context = LocalContext.current
    val postListViewModel: PostListViewModel = viewModel()
    val posts = postListViewModel.posts

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(posts, key = { post -> post.postID }) { post ->
            PostRow(
                post = post,
                modifier = Modifier.clickable {
                    // EXPLICIT intent
                    val intent = Intent(context, PostDetailActivity::class.java)
                    intent.putExtra(PostDetailActivity.EXTRA_POST_ID, post.postID)
                    context.startActivity(intent)
                }
            )
        }
    }
}

/**
 * Displays one post in the timeline: the photo, username, location,
 * how long ago it was posted, and a short preview of the caption.
 * @param post (Post) the post to display.
 * @param modifier (Modifier) layout modifier passed in from the parent, such as the click handler.
 * @return (Unit) nothing; draws a single post card.
 */
@Composable
fun PostRow(post: Post, modifier: Modifier = Modifier) {
    // Turns the timestamp into text
    val timeAgo = DateUtils.getRelativeTimeSpanString(post.timestamp).toString()

    // The empty post (ID -1) has blank text, so show the resource strings instead
    val isEmptyPost = post.postID == -1
    val username = if (isEmptyPost) stringResource(R.string.user_unknown) else post.username
    val caption = if (isEmptyPost) stringResource(R.string.caption_unavailable) else post.caption
    val location = if (isEmptyPost) stringResource(R.string.location_none) else post.location

    Card(modifier = modifier.fillMaxWidth()) {
        Column {
            AsyncImage(
                model = post.photo,
                contentDescription = caption,
                contentScale = ContentScale.Crop,
                placeholder = painterResource(R.drawable.missingphoto),
                error = painterResource(R.drawable.missingphoto),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = username,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = location,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = timeAgo,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}
