package com.example.frankiefinder

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

/** Represents a single Frankie sighting posted by a specific user.
 * @property postID (Int) Unique ID given to the post.
 * @property username (String) The user's unique username.
 * @property photo (Int) The drawable resource ID of the Frankie photo.
 * @property caption (String) A short description of the photo.
 * @property location (String) Where Frankie is in the photo.
 * @property timestamp (Long) The time when the post was made.
 */
data class Post(
    val postID: Int,
    val username: String,
    @DrawableRes val photo: Int,
    val caption: String,
    val location: String,
    val timestamp: Long
)
