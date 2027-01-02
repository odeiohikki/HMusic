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
    private val context: android.content.Context,
) : PlaylistCoverStorage {
    private val filePrefix: String
        get() = playlistId.encodeToByteArray().joinToString("") { it.toUByte().toString(16).padStart(2, '0') } + "-"

    private fun coverFile(bytes: ByteArray): File = File(directory, filePrefix + bytes.contentHashCode().toUInt().toString(16) + ".jpg")

    override fun currentUri(): String? =
        directory.listFiles()
            ?.filter { it.name.startsWith(filePrefix) && it.isFile && it.length() > 0L }
            ?.maxByOrNull { it.lastModified() }
            ?.toURI()
            ?.toString()

    override fun readPickedImageBytes(uri: String): ByteArray? = runCatching {
        val parsed = Uri.parse(uri)
        when (parsed.scheme) {
            "content", "android.resource" -> context.contentResolver.openInputStream(parsed)?.use { it.readBytes() }
            "file" -> parsed.path?.let(::File)?.takeIf { it.isFile }?.readBytes()
            else -> File(uri).takeIf { it.isFile }?.readBytes()
        }
    }.getOrNull()

    override fun save(bytes: ByteArray): String? = runCatching {
        directory.mkdirs()
        val destination = coverFile(bytes)
        val temporary = File(directory, destination.name + ".tmp")
        temporary.writeBytes(bytes)
        if (destination.exists()) destination.delete()
        check(temporary.renameTo(destination)) { "Could not finalize playlist cover" }
        directory.listFiles()?.filter { it.name.startsWith(filePrefix) && it != destination }?.forEach { it.delete() }
        destination.toURI().toString()
    }.getOrNull()
}

@Composable
actual fun rememberPlaylistCoverStorage(playlistId: String): PlaylistCoverStorage {
    val context = LocalContext.current.applicationContext
    return remember(context, playlistId) {
        AndroidPlaylistCoverStorage(File(context.filesDir, "playlist_covers"), playlistId, context)
    }
}

