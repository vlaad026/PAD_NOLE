package com.example.nole.core.media

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap

/** True when [this] looks like a gallery / file / remote URI rather than a drawable name. */
fun String.isImageUri(): Boolean {
    val value = trim()
    return value.startsWith("content:", ignoreCase = true) ||
        value.startsWith("file:", ignoreCase = true) ||
        value.startsWith("http://", ignoreCase = true) ||
        value.startsWith("https://", ignoreCase = true)
}

/**
 * Returns a launcher that opens the platform image picker.
 * On success, [onImagePicked] receives a URI string (`uri.toString()` / `file.toURI().toString()`).
 */
@Composable
expect fun rememberImagePicker(onImagePicked: (String) -> Unit): () -> Unit

/** Decodes a previously picked image URI into an [ImageBitmap], or null if unavailable. */
@Composable
expect fun rememberImageBitmapFromUri(uri: String): ImageBitmap?
