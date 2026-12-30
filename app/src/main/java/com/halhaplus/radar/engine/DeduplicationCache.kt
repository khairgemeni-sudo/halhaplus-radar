package com.halhaplus.radar.engine

import java.util.LinkedHashMap

class DeduplicationCache(
    private val windowMillis: Long = 10_000L,
    private val maxEntries: Int = 500
) {
    private val cache = object : LinkedHashMap<String, Long>(maxEntries, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Long>?): Boolean {
            return size > maxEntries
        }
    }

    @Synchronized
    fun isDuplicateAndRecord(key: String, nowMillis: Long = System.currentTimeMillis()): Boolean {
        evictExpired(nowMillis)
        val previous = cache[key]
        if (previous != null && (nowMillis - previous) < windowMillis) {
            return true
        }
        cache[key] = nowMillis
        return false
    }

    private fun evictExpired(nowMillis: Long) {
        val iterator = cache.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            if ((nowMillis - entry.value) >= windowMillis) {
                iterator.remove()
            }
        }
    }

    @Synchronized
    fun clear() {
        cache.clear()
    }
}
