package com.example.frankiefinder

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.core.content.FileProvider
import com.example.frankiefinder.ui.theme.FrankieFinderTheme
import java.io.File
import kotlin.toString

/**
 * The create-post activity of Frankie Finder.
 * Started from the bottom bar's Post button with an explicit intent.
 * Shows a placeholder screen until making a post is built; Back returns to the timeline.
 */
class CreatePostActivity : ComponentActivity() {
    private val viewModel: FrankieViewModel by viewModels()
    private val takePicture = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = viewModel.pendingUri
        if (success && uri != null) {
            viewModel.setNewPostPhoto(uri)
        } else if (viewModel.newPostPhotoUri == null) {
            finish()
        }
    }

    /**
     * Sets up the create-post screen when the activity is created.
     * @param savedInstanceState (Bundle?) saved state if the activity is being recreated.
     * @return (Unit) nothing; displays the create-post screen.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        intent.getStringExtra("username")?.let {viewModel.onUserChange(it) }

        if (savedInstanceState == null) launchCamera()

        enableEdgeToEdge()
        setContent {
            FrankieFinderTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CreatePostScreen(
                        viewModel = viewModel,
                        onCancel = ::finish,
                        onPost = {
                            viewModel.submitPost(this@CreatePostActivity) { success ->
                                if (success) {
                                    setResult(RESULT_OK)
                                    finish()
                                } else {
                                    Toast.makeText(this@CreatePostActivity, "Couldn't reach the Frankie server.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }

    fun createImageUri(context: Context): Uri {
        val dir = File(cacheDir, "images").apply { mkdirs() }
        val file = File.createTempFile("frankie_${System.currentTimeMillis()}", ".jpg", dir)
        return FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
    }

    private fun launchCamera() {
        val uri = createImageUri(this)
        viewModel.pendingUri = uri
        takePicture.launch(uri)
    }

}

