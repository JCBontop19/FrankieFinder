// FrankieViewModel.kt: Holds the state for every screen and connects the UI to the data classes.
package com.example.frankiefinder

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import android.net.Uri
import android.content.Context
/**
 * The single ViewModel class for Frankie Finder. Each activity gets its own instance,
 * so the username and photo are passed between activities with intent extras.
 * Holds the timeline's posts, the post open on the detail screen, and the new post's details.
 * Only the ViewModel talks to the Database and PhotoUploader.
 */
class FrankieViewModel : ViewModel() {
    private val database = Database()

    /** All posts shown on the timeline, newest first. Only changed by the ViewModel. */
    var posts by mutableStateOf(emptyList<Post>())
        private set

    /** The selected post from the timeline. */
    var post by mutableStateOf(EMPTY_POST)
        private set

    /** The caption made by the user for their new post. */
    var newPostCaption by mutableStateOf("")
        private set

    /** The text in the location field, used to search the list of campus locations. */
    var locationText by mutableStateOf("")
        private set

    /** The location picked from the list, or null if the typed text isn't a picked location. */
    var selectedLocation by mutableStateOf<CampusLocation?>(null)
        private set

    /** The photo the user took for their new post. */
    var newPostPhotoUri by mutableStateOf<Uri?>(null)
        private set

    /** True while a post is being sent, so the Post button can't be tapped twice. */
    var isPosting by mutableStateOf(false)
        private set

    /**
     * Updates the photo for the post being created.
     * @param uri (Uri?) the photo that was taken, or null for no photo.
     * @return (Unit) nothing; updates the newPostPhotoUri state.
     */
    fun onPhotoChange(uri: Uri?) { newPostPhotoUri = uri }

    /** The username that the user logged in with. */
    var currentUsername by mutableStateOf("")
        private set

    /** Only the posts made by the current user, shown on the profile screen. */
    val userPosts: List<Post>
        get() = posts.filter { it.username.equals(currentUsername, ignoreCase = true) }

    /** True to show the newest posts first on the timeline, false for oldest first. */
    var newestFirst by mutableStateOf(true)
        private set

    /** The location the timeline is filtered to, or null to show every location. */
    var locationFilter by mutableStateOf<String?>(null)
        private set

    /** The posts shown on the timeline, after the location filter and sort order are applied. */
    val timelinePosts: List<Post>
        get() {
            val filtered = locationFilter?.let { location ->
                posts.filter { it.location == location }
            } ?: posts
            // posts is already newest first, so reversing gives oldest first
            return if (newestFirst) filtered else filtered.reversed()
        }

    /** Every location that has at least one post, alphabetically, for the filter menu. */
    val postLocations: List<String>
        get() = posts.map { it.location }.filter { it.isNotBlank() }.distinct().sorted()

    /**
     * Switches the timeline between newest first and oldest first.
     * @return (Unit) nothing; flips the newestFirst state.
     */
    fun onSortToggle() { newestFirst = !newestFirst }

    /**
     * Filters the timeline to one location.
     * @param location (String?) the location to show, or null to show every location.
     * @return (Unit) nothing; updates the locationFilter state.
     */
    fun onLocationFilterChange(location: String?) { locationFilter = location }

    /** Sends new posts to the server. */
    private val uploader = PhotoUploader()

    /** The progress or error message for the post being sent, or null if nothing was sent yet. */
    var lastUploadedFileStatus by mutableStateOf<String?>(null)
        private set

    /** The filename the server gave the last uploaded photo. */
    var lastUploadedFileName by mutableStateOf<String?>(null)
        private set

    /**
     * Updates the username of the person using the app.
     * Set from the login screen, and from the intent extra in MainActivity and CreatePostActivity.
     * @param text (String) the username to post as.
     * @return (Unit) nothing; updates the currentUsername state.
     */
    fun onUserChange(text: String) { currentUsername = text }

    /**
     * Updates the caption for the post being created.
     * @param text (String) the caption the user typed.
     * @return (Unit) nothing; updates the newPostCaption state.
     */
    fun onCaptionChange(text: String) { newPostCaption = text }

    /**
     * Updates the location search text as the user types.
     * Clears the selected location, so the user has to pick one from the list again.
     * @param text (String) the text the user typed.
     * @return (Unit) nothing; updates the locationText and selectedLocation states.
     */
    fun onLocationChange(text: String) {
        locationText = text
        selectedLocation = null
    }

    /**
     * Sets the new post's location when the user taps one in the list.
     * @param location (CampusLocation) the location that was tapped.
     * @param locationLabel (String) the location's display name, shown in the text field.
     * @return (Unit) nothing; updates the locationText and selectedLocation states.
     */
    fun onLocationSelected(location: CampusLocation, locationLabel: String) {
        locationText = locationLabel
        selectedLocation = location
    }

    /**
     * Clears the current user's data when they log out.
     * @return (Unit) nothing; resets the currentUsername and posts states.
     */
    fun logout() {
        currentUsername = ""
        posts = emptyList()
    }

    /** Loads the timeline as soon as the ViewModel is created. */
    init {
        loadPosts()
    }

    /**
     * Gets every post from the Database and stores them in posts, newest first.
     * @return (Unit) nothing; updates the posts state.
     */
    fun loadPosts() {
        viewModelScope.launch {
            posts = database.loadPosts().sortedByDescending { it.timestamp }
        }
    }

    /**
     * Gets one post from the Database and stores it in post.
     * Stores EMPTY_POST if no post has that ID.
     * @param postID (Int) the ID of the post to load.
     * @return (Unit) nothing; updates the post state.
     */
    fun loadPostCard(postID: Int) {
        post = database.getPostById(postID)
    }

    /**
     * Sends the new post to the server: uploads the photo, then creates the post with it.
     * Does nothing if the photo or location is missing, or if a post is already being sent.
     * @param context (Context) used to read the photo and the status messages.
     * @param onPosted (() -> Unit) called only after the post is created successfully.
     * @return (Unit) nothing; updates the isPosting and lastUploadedFile states.
     */
    fun submitPost(context: Context, onPosted: () -> Unit) {
        val uri = newPostPhotoUri ?: return
        val location = selectedLocation ?: return
        if (isPosting) return

        viewModelScope.launch {
            isPosting = true
            lastUploadedFileStatus = context.getString(R.string.status_uploading)

            // Step 1: upload the photo
            val filename = uploader.upload(context.applicationContext, uri).getOrElse { e ->
                lastUploadedFileStatus =
                    context.getString(R.string.status_upload_failed, e.message.orEmpty())
                isPosting = false
                return@launch
            }
            lastUploadedFileName = filename

            // Step 2: create the post using that filename
            lastUploadedFileStatus = context.getString(R.string.status_creating)
            uploader.insertPost(currentUsername, filename, newPostCaption, locationText)
                .onSuccess {
                    lastUploadedFileStatus = context.getString(R.string.status_posted)
                    onPosted()
                }
                .onFailure { e ->
                    lastUploadedFileStatus =
                        context.getString(R.string.status_post_failed, e.message.orEmpty())
                }

            isPosting = false
        }
    }
}
