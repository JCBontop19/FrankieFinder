package com.example.frankiefinder

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch


/**
 * The single ViewModel for Frankie Finder, shared by every screen.
 * Holds the timeline's posts and the post currently open on the detail screen.
 * Only the ViewModel talks to the Database.
 */
class FrankieViewModel : ViewModel() {
    private val database = Database()

    /** All posts shown on the timeline, newest first. Only changed by the ViewModel. */
    var posts by mutableStateOf(emptyList<Post>())
        private set

    /** A post from the timeline. */
    var post by mutableStateOf(EMPTY_POST)
        private set

    /** The text typed into the location search box. */
    var locationSearch by mutableStateOf("")
        private set

    /** The location picked from the list, or null until one is picked. */
    var selected by mutableStateOf<CampusLocation?>(null)
        private set

    /**
     * Filters the campus locations by the text typed in the search box.
     * Names that start with the typed text are listed first.
     * The names come from the screen, because only the screen can read string resources.
     * @param names (Map<CampusLocation, String>) each location's display name.
     * @return (List<CampusLocation>) the matching locations, or all of them if nothing is typed.
     */
    fun filterLocations(names: Map<CampusLocation, String>): List<CampusLocation> {
        val trimmed = locationSearch.trim()
        if (trimmed.isBlank()) return CampusLocation.entries
        return CampusLocation.entries
            .filter { names.getValue(it).contains(trimmed, ignoreCase = true) }
            .sortedByDescending { names.getValue(it).startsWith(trimmed, ignoreCase = true) }
    }

    /**
     * Updates the search text. Typing clears any picked location,
     *      so half-typed text never counts as a pick.
     * @param newQuery (String) the new text in the search box.
     * @return (Unit) nothing; updates query and selected.
     */
    fun onSearchChanged(newSearch: String) {
        locationSearch = newSearch
        selected = null
    }

    /**
     * Picks a location from the list and fills the search box with its name.
     * @param location (CampusLocation) the location that was tapped.
     * @param name (String) its display name, read from strings.xml by the screen.
     * @return (Unit) nothing; updates selected and query.
     */
    fun onLocationPicked(location: CampusLocation, name: String) {
        selected = location
        locationSearch = name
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
        //posts = database.loadPostTest().sortedByDescending { it.timestamp }
        viewModelScope.launch {
            posts = database.loadPosts().sortedByDescending { it.timestamp }
        }

        //posts = database.loadSampleJSONPosts().sortedByDescending { it.timestamp }
    }


    /**
     * Gets one post from the Database and stores it in post.
     * Stores EMPTY_POST if no post has that ID.
     * @param postID (Int) the ID of the post to load.
     * @return (Unit) nothing; updates the post state.
     */
    fun loadPost(postID: Int) {
        post = database.getPostById(postID)
    }
}
