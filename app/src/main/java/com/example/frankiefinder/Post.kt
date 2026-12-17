// Post.kt: The data class for one Frankie sighting.
package com.example.frankiefinder

/** Represents a single Frankie sighting posted by a specific user.
 * @property postID (Int) Unique ID given to the post.
 * @property username (String) The user's unique username.
 * @property photo (String) The URL of the Frankie photo on the server.
 * @property caption (String) A short description of the photo.
 * @property location (String) Where Frankie is in the photo.
 * @property timestamp (Long) The time when the post was made, in milliseconds.
 */
data class Post(
    val postID: Int,
    val username: String,
    val photo: String,
    val caption: String,
    val location: String,
    val timestamp: Long
)
