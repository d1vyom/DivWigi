package io.github.d1vyom.divwigi.widget

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import io.github.d1vyom.divwigi.catalog.catalog
import io.github.d1vyom.divwigi.store.Style
import io.github.d1vyom.divwigi.store.Tint
import io.github.d1vyom.divwigi.store.Styles
import io.github.d1vyom.divwigi.catalog.Family
import java.time.Instant
import java.util.UUID

class PinDrafts(private val store: DataStore<Preferences>) {
    suspend fun create(style: Style, now: Instant): String {
        val token = UUID.randomUUID().toString()
        store.edit { data ->
            data.asMap().forEach { (key, entry) ->
                if (decode(entry as? String, now) == null) data.remove(key)
            }
            data[stringPreferencesKey(token)] = listOf(
                now, style.preset, style.tint, style.opacity, style.radius,
            ).joinToString("|")
        }
        return token
    }

    suspend fun consume(token: String, now: Instant): Style? {
        var result: Style? = null
        store.edit { result = decode(it.remove(stringPreferencesKey(token)), now) }
        return result
    }

    suspend fun cancel(token: String) {
        store.edit { it.remove(stringPreferencesKey(token)) }
    }

    suspend fun confirm(token: String, now: Instant, family: Family, id: Int, styles: Styles) {
        store.edit { data ->
            val key = stringPreferencesKey(token)
            val draft = decode(data[key], now)
            if (draft != null && catalog(family).any { it.id == draft.preset }) {
                // Persist the instance in the separate styles store before retiring its token.
                styles.saveIfAbsent(id, draft)
            }
            data.remove(key)
        }
    }

    private fun decode(entry: String?, now: Instant): Style? {
        val fields = entry?.split('|') ?: return null
        if (fields.size != 5) return null
        val (time, preset, tint, opacity, radius) = fields
        val created = runCatching { Instant.parse(time) }.getOrNull() ?: return null
        if (created > now || created <= now.minusSeconds(86400)) return null
        return Style(
            catalog(null).find { it.id == preset }?.id ?: return null,
            Tint.entries.find { it.name == tint } ?: return null,
            opacity.toIntOrNull()?.takeIf { it in 40..90 && it % 5 == 0 } ?: return null,
            radius.toIntOrNull()?.takeIf { it in listOf(16, 24, 32) } ?: return null,
        )
    }

    companion object {
        private var instance: PinDrafts? = null

        @Synchronized
        fun get(context: Context): PinDrafts = instance ?: run {
            val app = context.applicationContext
            PinDrafts(PreferenceDataStoreFactory.create {
                app.noBackupFilesDir.resolve("pins.preferences_pb")
            }).also { instance = it }
        }
    }
}
