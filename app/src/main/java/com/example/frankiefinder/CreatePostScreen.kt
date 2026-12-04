package com.example.frankiefinder

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import java.io.File
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Clear
import androidx.compose.foundation.lazy.items

/**
 * The create-post screen. Opens the camera as soon as it appears,
 *      then shows the photo and a searchable list of campus locations.
 * If the user backs out of the camera without taking a photo, onCancel is called.
 * @param viewModel (FrankieViewModel) holds the location search text and the picked location.
 * @param modifier (Modifier) layout modifier passed in from the parent.
 * @param onPostCreated (() -> Unit) called after a post is successfully created.
 * @param onCancel (() -> Unit) called if no photo was taken, so the activity can close.
 * @return (Unit) nothing; draws the create-post screen.
 */
@Composable
fun CreatePostScreen(
    viewModel: FrankieViewModel,
    modifier: Modifier = Modifier,
    onPostCreated: () -> Unit = {},
    onCancel: () -> Unit = {}
) {
    val context = LocalContext.current
    // Read the message here so it's ready if the camera is missing
    val noCameraMessage = stringResource(R.string.no_camera_app)

    // Every location's display name, read from strings.xml once per redraw
    val locationNames = CampusLocation.entries.associateWith { stringResource(it.nameRes) }

    // The photo that was taken (null until one is taken).
    var photoUri by rememberSaveable { mutableStateOf<Uri?>(null) }

    // The file the camera is writing to right now. Only becomes photoUri if the photo is taken,
    // so backing out of a retake keeps the old photo.
    var pendingUri by rememberSaveable { mutableStateOf<Uri?>(null) }

    // Receives the camera app's answer
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            // Photo taken: show the new one
            photoUri = pendingUri
        } else if (photoUri == null) {
            // Backed out before ever taking a photo: nothing to post, so close
            onCancel()
        }
    }

    /** Creates a new empty file and opens the camera app to fill it. */
    fun takePhoto() {
        val uri = createPhotoUri(context)
        pendingUri = uri

        // IMPLICIT intent: ask Android for any app that can take a picture
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE).apply {
            // Tell the camera app where to save the full-size photo
            putExtra(MediaStore.EXTRA_OUTPUT, uri)
            // Let the camera app write to (and read) our file
            addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        try {
            cameraLauncher.launch(intent)
        } catch (e: ActivityNotFoundException) {
            // No camera app on this device
            Toast.makeText(context, noCameraMessage, Toast.LENGTH_LONG).show()
            if (photoUri == null) onCancel()
        }
    }

    // Open the camera as soon as the screen first appears.
    // Skipped if a photo was already taken or the camera is already open (e.g. after rotation).
    LaunchedEffect(Unit) {
        if (photoUri == null && pendingUri == null) {
            takePhoto()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.post_screen_title),
            style = MaterialTheme.typography.headlineMedium
        )

        if (photoUri != null) {
            AsyncImage(
                model = photoUri,
                contentDescription = stringResource(R.string.photo_preview),
                contentScale = ContentScale.Crop,
                placeholder = painterResource(R.drawable.missingphoto),
                error = painterResource(R.drawable.missingphoto),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp)
            )
        }

        OutlinedTextField(
            value = viewModel.locationSearch,
            onValueChange = viewModel::onSearchChanged,
            label = { Text(stringResource(R.string.location_label)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null ) },
            trailingIcon = {
                if (viewModel.locationSearch.isNotEmpty()) {
                    IconButton(onClick = { viewModel.onSearchChanged("") }) {
                        Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.clear_search))
                    }
                }
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        if (viewModel.selected == null) {
            val locations = viewModel.filterLocations(locationNames)
            LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                items(locations, key = { it.name }) { location ->
                    val name = locationNames.getValue(location)
                    Text(
                        text = name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.onLocationPicked(location, name) }
                            .padding(16.dp)
                    )
                }
                if (locations.isEmpty()) {
                    item { Text(stringResource(R.string.no_matching_locations), Modifier.padding(16.dp)) }
                }
            }
        }
    }
}

/**
 * Creates an empty .jpg file in the app's cache folder and returns a content address for it
 *      that the camera app is allowed to write to (through the FileProvider).
 * @param context (Context) used to find the cache folder and the app's package name.
 * @return (Uri) the shareable address of the new file.
 */
fun createPhotoUri(context: Context): Uri {
    val photoFile = File.createTempFile("frankie_", ".jpg", context.cacheDir)
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        photoFile
    )
}
