/*
 * HMusic — editable local playlist artwork.
 */
package com.maxrave.simpmusic.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.maxrave.simpmusic.expect.ui.toImageBitmap
import com.maxrave.simpmusic.expect.ui.photoPickerResult
import com.maxrave.simpmusic.expect.ui.rememberPlaylistCoverStorage

/**
 * A playlist image whose optional custom artwork is stored locally, independently from YouTube.
 * The same stable ID is used on the playlist page, Home and Library so the override follows it.
 */
@Composable
fun EditablePlaylistCover(
    playlistId: String,
    model: Any?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    placeholder: Painter? = null,
    error: Painter? = null,
    fallback: Painter? = null,
    onImageLoaded: ((ImageBitmap) -> Unit)? = null,
    editable: Boolean = true,
) {
    val storage = rememberPlaylistCoverStorage(playlistId)
    var overrideUri by remember(playlistId) { mutableStateOf(storage.currentUri()) }
    var pickedUri by remember { mutableStateOf<String?>(null) }
    var cropBytes by remember { mutableStateOf<ByteArray?>(null) }
    val picker = photoPickerResult { pickedUri = it }

    LaunchedEffect(pickedUri) {
        cropBytes = pickedUri?.let(storage::readPickedImageBytes)
    }

    Box(modifier = if (editable) modifier.clickable { picker.launch() } else modifier) {
        AsyncImage(
            model = overrideUri ?: model,
            contentDescription = "Capa da playlist. Toque para personalizar",
            contentScale = contentScale,
            placeholder = placeholder,
            error = error,
            fallback = fallback,
            onSuccess = { state -> onImageLoaded?.invoke(state.result.image.toImageBitmap()) },
            modifier = Modifier.fillMaxSize(),
        )
    }

    cropBytes?.let { bytes ->
        ImageCropperDialog(
            imageBytes = bytes,
            titleText = "Personalizar capa",
            confirmText = "Salvar",
            cancelText = "Cancelar",
            onDismiss = {
                cropBytes = null
                pickedUri = null
            },
            onCropped = { cropped ->
                storage.save(cropped)?.let { overrideUri = it }
                cropBytes = null
                pickedUri = null
            },
        )
    }
}
