package com.example.nole.core.media

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap

@Composable
actual fun rememberImagePicker(onImagePicked: (String) -> Unit): () -> Unit {
    return remember(onImagePicked) { { /* no-op on Wasm */ } }
}

@Composable
actual fun rememberImageBitmapFromUri(uri: String): ImageBitmap? {
    return remember(uri) { null }
}
