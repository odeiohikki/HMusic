/*
 * HMusic — desktop local playlist artwork storage.
 */
package com.maxrave.simpmusic.expect.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.io.File

private class JvmPlaylistCoverStorage(private val playlistId: String) : PlaylistCoverStorage {
    private val coverFile: File
        get() = File(File(System.getProperty("user.home"), ".hmusic/playlist_covers"), "${playlistId.encodeToByteArray().joinToString("") { it.toUByte().toString(16).padStart(2, '0') }}.jpg")

    override fun currentUri(): String? = coverFile.takeIf { it.isFile }?.toURI()?.toString()
    override fun readPickedImageBytes(uri: String): ByteArray? = runCatching {
        val file = if (uri.startsWith("file:")) java.net.URI(uri).let(::File) else File(uri)
        file.takeIf { it.isFile }?.readBytes()
    }.getOrNull()

    override fun save(bytes: ByteArray): String? = runCatching {
        coverFile.parentFile?.mkdirs()
        coverFile.writeBytes(bytes)
        coverFile.toURI().toString()
    }.getOrNull()
}

@Composable
actual fun rememberPlaylistCoverStorage(playlistId: String): PlaylistCoverStorage = remember(playlistId) { JvmPlaylistCoverStorage(playlistId) }
