package com.example.nole.core.media

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import java.awt.Dialog
import java.awt.FileDialog
import java.awt.Frame
import java.awt.KeyboardFocusManager
import java.io.File
import java.net.URI
import javax.imageio.ImageIO
import javax.swing.SwingUtilities

private val ImageExtensions = setOf("jpg", "jpeg", "png", "webp")

@Composable
actual fun rememberImagePicker(onImagePicked: (String) -> Unit): () -> Unit {
    val latestCallback = rememberUpdatedState(onImagePicked)
    return remember {
        {
            val uri = pickImageUriOnEdt()
            if (uri != null) {
                latestCallback.value(uri)
            }
        }
    }
}

@Composable
actual fun rememberImageBitmapFromUri(uri: String): ImageBitmap? {
    return remember(uri) {
        if (uri.isBlank()) return@remember null
        runCatching {
            val file = uriToFile(uri) ?: return@runCatching null
            ImageIO.read(file)?.toComposeImageBitmap()
        }.getOrNull()
    }
}

/**
 * Compose Desktop clicks usually arrive on the EDT, but Skiko/render paths can differ.
 * AWT FileDialog must run on the EDT with a real [Frame] owner — `null` parent often
 * fails to surface the native dialog above the Compose window on Windows.
 */
private fun pickImageUriOnEdt(): String? = onEdt {
    val owner = resolveOwnerFrame()
    val dialog = FileDialog(owner, "Seleccionar imagen", FileDialog.LOAD).apply {
        // Windows native peer ignores FilenameFilter; the file pattern is honored there.
        file = "*.jpg;*.jpeg;*.png;*.webp"
        setFilenameFilter { _, name ->
            name.substringAfterLast('.', "").lowercase() in ImageExtensions
        }
        isMultipleMode = false
        modalityType = if (owner != null) {
            Dialog.ModalityType.DOCUMENT_MODAL
        } else {
            Dialog.ModalityType.APPLICATION_MODAL
        }
    }
    try {
        dialog.isVisible = true // modal: blocks until the user closes the dialog
        val directory = dialog.directory ?: return@onEdt null
        val fileName = dialog.file ?: return@onEdt null
        // Native Windows dialog may return the filter pattern itself on cancel/edge cases.
        if (fileName.contains('*')) return@onEdt null
        val file = File(directory, fileName)
        if (file.isFile && file.extension.lowercase() in ImageExtensions) {
            file.toURI().toString()
        } else {
            null
        }
    } finally {
        dialog.dispose()
    }
}

private fun resolveOwnerFrame(): Frame? {
    val active = KeyboardFocusManager.getCurrentKeyboardFocusManager().activeWindow
    when (active) {
        is Frame -> return active
        is Dialog -> (active.owner as? Frame)?.let { return it }
    }
    val focused = KeyboardFocusManager.getCurrentKeyboardFocusManager().focusedWindow
    when (focused) {
        is Frame -> return focused
        is Dialog -> (focused.owner as? Frame)?.let { return it }
    }
    return Frame.getFrames().firstOrNull { it.isShowing }
        ?: Frame.getFrames().firstOrNull { it.isDisplayable }
}

private fun <T> onEdt(block: () -> T): T {
    if (SwingUtilities.isEventDispatchThread()) {
        return block()
    }
    var result: T? = null
    var error: Throwable? = null
    SwingUtilities.invokeAndWait {
        try {
            result = block()
        } catch (t: Throwable) {
            error = t
        }
    }
    error?.let { throw it }
    @Suppress("UNCHECKED_CAST")
    return result as T
}

private fun uriToFile(uri: String): File? {
    return runCatching {
        val parsed = URI(uri)
        if (parsed.scheme.equals("file", ignoreCase = true)) {
            File(parsed)
        } else {
            File(uri)
        }
    }.getOrNull()?.takeIf { it.isFile }
}
