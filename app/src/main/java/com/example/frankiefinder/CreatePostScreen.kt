package com.example.frankiefinder

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

/**
 * Placeholder for the create-post screen (will hold the caption and location; camera removed).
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
    val errorLine = viewModel.locationText.isNotEmpty() && viewModel.selectedLocation == null
    val filteredOptions = CampusLocation.entries
        .map { it to stringResource(it.nameRes) }
        .filter { (_, text) -> text.contains(viewModel.locationText, ignoreCase = true) }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.post_screen_title),
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Posting as: " + viewModel.currentUsername,
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        )

        viewModel.newPostPhotoUri?.let { uri ->
            AsyncImage(
                model = uri,
                contentDescription = "Post photo preview",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .padding(vertical = 8.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        }

        OutlinedTextField(
            value = viewModel.newPostCaption,
            onValueChange = viewModel::onCaptionChange,
            label = { Text("Caption") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = viewModel.locationText,
            onValueChange = viewModel::onLocationChange,
            label = { Text("Location") },
            singleLine = true,
            isError = errorLine,
            supportingText = {
                if (errorLine) Text("Where is he?")
            },
            modifier = Modifier.fillMaxWidth()
        )

        LazyColumn(modifier = Modifier.heightIn(max = 250.dp)) {
            items (filteredOptions) { (location, text) ->
                Text(
                    text = text,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.onLocationSelected(location, text) }
                        .padding(12.dp)
                )
            }
        }

        Row {
            OutlinedButton(onClick = onCancel) { Text("Cancel") }
            Spacer(Modifier.width(8.dp))
            val context = LocalContext.current

            Button(onClick = {
                viewModel.submitPost(context, onPost) },
                enabled = viewModel.newPostPhotoUri != null &&
                        viewModel.newPostCaption.isNotBlank() &&
                        viewModel.selectedLocation != null &&
                        !viewModel.isPosting
            ) {
                Text(if (viewModel.isPosting) "Posting..." else "Post")
            }
        }
    }
}
