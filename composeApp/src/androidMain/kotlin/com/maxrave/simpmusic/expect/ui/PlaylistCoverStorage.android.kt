/*
 * HMusic — Android local playlist artwork storage.
 */
package com.maxrave.simpmusic.expect.ui

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.io.File

private class AndroidPlaylistCoverStorage(
    private val directory: File,
    private val playlistId: String,
) : PlaylistCoverStorage {
    private val coverFile: File
        get() = File(directory, "${playlistId.encodeToByteArray().joinToString("") { it.toUByte().toString(16).padStart(2, '0') }}.jpg")

    override fun currentUri(): String? = coverFile.takeIf { it.isFile && it.length() > 0L }?.toURI()?.toString()

    override fun save(bytes: ByteArray): String? = runCatching {
        directory.mkdirs()
        val temporary = File(directory, coverFile.name + ".tmp")
        temporary.writeBytes(bytes)
        if (coverFile.exists()) coverFile.delete()
        check(temporary.renameTo(coverFile)) { "Could not finalize playlist cover" }
        coverFile.toURI().toString()
    }.getOrNull()
}

@Composable
actual fun rememberPlaylistCoverStorage(playlistId: String): PlaylistCoverStorage {
    val context = LocalContext.current.applicationContext
    return remember(context, playlistId) {
        AndroidPlaylistCoverStorage(File(context.filesDir, "playlist_covers"), playlistId)
    }
}

actual fun readPickedImageBytes(uri: String): ByteArray? = runCatching {
    val parsed = Uri.parse(uri)
    when (parsed.scheme) {
        "content", "android.resource" -> {
            val context = com.maxrave.simpmusic.SimpMusicApplication.instance
            context.contentResolver.openInputStream(parsed)?.use { it.readBytes() }
        }
        "file" -> File(parsed.path ?: return null).readBytes()
        else -> File(uri).takeIf { it.isFile }?.readBytes()
    }
}.getOrNull()
