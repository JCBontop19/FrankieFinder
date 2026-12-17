package com.example.frankiefinder

import android.text.format.DateUtils
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.compose.foundation.lazy.items
import androidx.navigation.NavController

/**
 * Displays the timeline: a filter bar, then a scrolling list of Frankie posts.
 * The filter bar flips the sort order and limits the list to one location.
 * Tapping a post tells the ViewModel which post was picked, then calls onPostClick.
 * @param viewModel (FrankieViewModel) the app's shared ViewModel.
 * @param onPostClick (() -> Unit) called after a post is picked, to open the detail screen.
 * @param modifier (Modifier) layout modifier passed in from the parent.
 * @return (Unit) nothing; draws the timeline UI.
 */
@Composable
fun PostListScreen(
    //navController: NavController,
    viewModel: FrankieViewModel,
    onPostClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val posts = viewModel.timelinePosts
    val listState = rememberLazyListState()

    Column(modifier = modifier.fillMaxSize()) {
        TimelineFilterBar(
            newestFirst = viewModel.newestFirst,
            locationFilter = viewModel.locationFilter,
            locations = viewModel.postLocations,
            onSortToggle = {
                viewModel.onSortToggle()
                // Start at the top of the new order. requestScrollToItem waits for the
                // reordered list; otherwise LazyColumn follows the old top post to the bottom.
                listState.requestScrollToItem(0)
            },
            onLocationSelected = { location ->
                viewModel.onLocationFilterChange(location)
                listState.requestScrollToItem(0)
            }
        )

        // Only show the empty message once posts have loaded, so it doesn't flash on startup
        if (posts.isEmpty() && viewModel.posts.isNotEmpty()) {
            Text(
                text = stringResource(R.string.no_posts_at_location),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp)
            )
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(posts, key = { post -> post.postID }) { post ->
                PostCard(
                    post = post,
                    modifier = Modifier.clickable {
                        // Pick the post first, then show the detail screen
                        viewModel.loadPostCard(post.postID)
                        //navController.navigate("detail")
                        onPostClick()
                    }
                )
            }
        }
    }
}

/**
 * The bar above the timeline: a button that flips the sort order,
 * and a dropdown that filters posts to one location.
 * @param newestFirst (Boolean) true if the timeline is showing newest posts first.
 * @param locationFilter (String?) the location being shown, or null for every location.
 * @param locations (List<String>) every location that has posts, for the dropdown.
 * @param onSortToggle (() -> Unit) called when the sort button is tapped.
 * @param onLocationSelected ((String?) -> Unit) called with the picked location, or null for all.
 * @return (Unit) nothing; draws the filter bar.
 */
@Composable
fun TimelineFilterBar(
    newestFirst: Boolean,
    locationFilter: String?,
    locations: List<String>,
    onSortToggle: () -> Unit,
    onLocationSelected: (String?) -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(onClick = onSortToggle) {
            Text(stringResource(if (newestFirst) R.string.sort_newest else R.string.sort_oldest))
        }

        // Box anchors the dropdown menu under its button
        Box(modifier = Modifier.weight(1f)) {
            OutlinedButton(
                onClick = { menuOpen = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = locationFilter ?: stringResource(R.string.filter_all_locations),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            DropdownMenu(
                expanded = menuOpen,
                onDismissRequest = { menuOpen = false }
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.filter_all_locations)) },
                    onClick = {
                        onLocationSelected(null)
                        menuOpen = false
                    }
                )
                locations.forEach { location ->
                    DropdownMenuItem(
                        text = { Text(location) },
                        onClick = {
                            onLocationSelected(location)
                            menuOpen = false
                        }
                    )
                }
            }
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
fun PostCard(post: Post, modifier: Modifier = Modifier) {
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
