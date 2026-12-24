package com.internship.quotesapp.data

import android.content.Context

class FavoritesStorage(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getFavoriteIds(): Set<Int> {
        val raw = prefs.getStringSet(KEY_FAVORITE_IDS, emptySet()).orEmpty()
        return raw.mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun toggleFavorite(quoteId: Int): Boolean {
        val current = getFavoriteIds().toMutableSet()
        val isNowFavorite = if (current.contains(quoteId)) {
            current.remove(quoteId)
            false
        } else {
            current.add(quoteId)
            true
        }
        prefs.edit()
            .putStringSet(KEY_FAVORITE_IDS, current.map { it.toString() }.toSet())
            .apply()
        return isNowFavorite
    }

    companion object {
        private const val PREFS_NAME = "quotes_prefs"
        private const val KEY_FAVORITE_IDS = "favorite_quote_ids"
    }
}
