package com.example.frankiefinder

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

/**
 * Placeholder for the create-post screen (will hold the camera, caption, and location).
 * @param modifier (Modifier) layout modifier passed in from the parent.
 * @return (Unit) nothing; draws the placeholder.
 */
@Composable
fun CreatePostScreen(
    viewModel: FrankieViewModel,
    onCancel: () -> Unit,
    onPost: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.post_screen_title),
            style = MaterialTheme.typography.headlineMedium
        )
        AsyncImage(
            model = viewModel.newPostPhotoUri,
            contentDescription = "Your Frankie photo",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxWidth().weight(1f)
        )
        Text(
            text = "Posting as: " + viewModel.currentUsername,
            modifier = Modifier.fillMaxWidth().padding(16.dp)
            )
        OutlinedTextField(
            value = viewModel.newPostCaption,
            onValueChange = viewModel::onCaptionChange,
            label = { Text("Caption") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = viewModel.newPostLocation,
            onValueChange = viewModel::onLocationChange,
            label = { Text("Location") },
            modifier = Modifier.fillMaxWidth()
        )
        Row {
            OutlinedButton(onClick = onCancel) { Text("Cancel") }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onPost,
                enabled = viewModel.newPostPhotoUri != null && viewModel.newPostCaption.isNotBlank() && viewModel.newPostLocation.isNotBlank()
            ) { Text("Post") }
        }
    }
}
