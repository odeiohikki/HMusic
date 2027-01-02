/*
 * HMusic — local playlist artwork storage.
 */
package com.maxrave.simpmusic.expect.ui

import androidx.compose.runtime.Composable

interface PlaylistCoverStorage {
    fun currentUri(): String?
    fun save(bytes: ByteArray): String?
    fun readPickedImageBytes(uri: String): ByteArray?
}

@Composable
expect fun rememberPlaylistCoverStorage(playlistId: String): PlaylistCoverStorage
