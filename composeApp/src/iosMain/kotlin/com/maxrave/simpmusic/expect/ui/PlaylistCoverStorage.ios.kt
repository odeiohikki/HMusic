/*
 * HMusic — platform fallback for local playlist artwork storage.
 */
package com.maxrave.simpmusic.expect.ui

import androidx.compose.runtime.Composable

private object IosPlaylistCoverStorage : PlaylistCoverStorage {
    override fun currentUri(): String? = null
    override fun save(bytes: ByteArray): String? = null
    override fun readPickedImageBytes(uri: String): ByteArray? = null
}

@Composable
actual fun rememberPlaylistCoverStorage(playlistId: String): PlaylistCoverStorage = IosPlaylistCoverStorage
