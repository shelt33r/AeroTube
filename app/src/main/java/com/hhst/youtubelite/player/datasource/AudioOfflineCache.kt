@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)

package com.hhst.youtubelite.player.datasource

import android.content.Context
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.FileDataSource
import androidx.media3.datasource.cache.CacheDataSink
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.CacheKeyFactory
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import java.io.File

/**
 * Optional, bounded LRU offline cache strictly for audio tracks.
 * Zero-overhead when disabled: the underlying [SimpleCache] is never opened
 * unless explicitly requested via [wrapIfEnabled].
 */
object AudioOfflineCache {
    private const val CACHE_DIR = "audio_offline"
    private const val MAX_CACHE_BYTES = 128L * 1024 * 1024 // 128 MB
    private const val FRAGMENT_BYTES = 1024L * 1024 // 1 MB

    @Volatile
    private var cache: SimpleCache? = null

    @Synchronized
    fun getOrCreate(context: Context): SimpleCache {
        return cache ?: SimpleCache(
            File(context.applicationContext.cacheDir, CACHE_DIR),
            LeastRecentlyUsedCacheEvictor(MAX_CACHE_BYTES),
            StandaloneDatabaseProvider(context.applicationContext),
        ).also { cache = it }
    }

    fun wrapIfEnabled(
        context: Context,
        enabled: Boolean,
        upstream: DataSource.Factory,
        keyFactory: CacheKeyFactory,
    ): DataSource.Factory {
        if (!enabled) return upstream
        val simpleCache = getOrCreate(context)
        return CacheDataSource.Factory()
            .setCache(simpleCache)
            .setUpstreamDataSourceFactory(upstream)
            .setCacheWriteDataSinkFactory(
                CacheDataSink.Factory()
                    .setCache(simpleCache)
                    .setFragmentSize(FRAGMENT_BYTES),
            )
            .setCacheReadDataSourceFactory(FileDataSource.Factory())
            .setCacheKeyFactory(keyFactory)
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
    }

    @Synchronized
    fun clear(context: Context) {
        runCatching {
            cache?.release()
            cache = null
            File(context.applicationContext.cacheDir, CACHE_DIR).deleteRecursively()
        }
    }
}
