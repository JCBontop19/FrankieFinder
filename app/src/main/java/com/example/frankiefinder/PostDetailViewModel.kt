package com.example.frankiefinder

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

/**
 * ViewModel for post screen (PostDetailActivity).
 * Loads a single post using the passed ID with intent extra.
 */
class PostDetailViewModel : ViewModel() {
    /** The app's data source, only accessible by the ViewModels. */
    private val database = Database()

    /** A post from the timeline as Post? to be displayed, null until loadPost runs. */
    var post by mutableStateOf<Post?>(null)
        private set

    /**
     * Gets a post from the Database and stores the result in post.
     * @param postID (Int) ID of the post to load.
     * @return (Unit) nothing, updates the post state.
     */
    fun loadPost(postID: Int) {
        post = database.getPostById(postID)
    }
}