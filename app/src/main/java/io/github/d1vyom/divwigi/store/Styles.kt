package io.github.d1vyom.divwigi.store

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.d1vyom.divwigi.catalog.Family
import io.github.d1vyom.divwigi.catalog.catalog
import kotlinx.coroutines.flow.first

enum class Tint { FROST, SKY, MINT }

data class Style(
    val preset: String,
    val tint: Tint,
    val opacity: Int,
    val radius: Int,
)

fun defaultStyle(family: Family): Style =
    Style(catalog(family).first().id, Tint.FROST, 70, 24)

private const val SCHEMA = "1"
private fun widgetKey(id: Int) = stringPreferencesKey("widget_$id")

class Styles(private val dataStore: DataStore<Preferences>) {
    suspend fun read(id: Int, family: Family): Style {
        val defaults = defaultStyle(family)
        val entry = dataStore.data.first().asMap()[widgetKey(id)] as? String ?: return defaults
        val fields = entry.split('|')
        if (fields.size != 5 || fields.first() != SCHEMA) return defaults

        val (_, presetId, tintName, opacityValue, radiusValue) = fields
        return Style(
            preset = catalog(family).find { it.id == presetId }?.id ?: defaults.preset,
            tint = Tint.entries.find { it.name == tintName } ?: defaults.tint,
            opacity = opacityValue.toIntOrNull()?.takeIf { it in 40..90 && it % 5 == 0 }
                ?: defaults.opacity,
            radius = radiusValue.toIntOrNull()?.takeIf { it in listOf(16, 24, 32) }
                ?: defaults.radius,
        )
    }

    private fun encode(style: Style): String {
        val preset = catalog(null).find { it.id == style.preset }?.id.orEmpty()
        return listOf(SCHEMA, preset, style.tint.name, style.opacity, style.radius).joinToString("|")
    }

    suspend fun save(id: Int, style: Style) {
        dataStore.edit { it[widgetKey(id)] = encode(style) }
    }

    suspend fun saveIfAbsent(id: Int, style: Style) {
        dataStore.edit { if (!it.contains(widgetKey(id))) it[widgetKey(id)] = encode(style) }
    }

    suspend fun has(id: Int) = dataStore.data.first().contains(widgetKey(id))

    suspend fun remove(id: Int) {
        dataStore.edit { it.remove(widgetKey(id)) }
    }

    suspend fun restore(old: Int, new: Int) {
        restore(mapOf(old to new))
    }

    suspend fun restore(ids: Map<Int, Int>) {
        dataStore.edit { preferences ->
            // Capture all values before moving any so overlapping ID ranges can be remapped.
            val snapshot = preferences.asMap()
            val moved = ids.mapNotNull { (old, new) ->
                if (old == new) return@mapNotNull null
                val entry = snapshot[widgetKey(old)] as? String ?: return@mapNotNull null
                new to entry
            }
            ids.forEach { (old, new) ->
                if (old != new) preferences.remove(widgetKey(old))
            }
            moved.forEach { (new, entry) -> preferences[widgetKey(new)] = entry }
        }
    }

    companion object {
        private var instance: Styles? = null

        @Synchronized
        fun get(context: Context): Styles = instance ?: run {
            val appContext = context.applicationContext
            Styles(
                PreferenceDataStoreFactory.create {
                    appContext.noBackupFilesDir.resolve("styles.preferences_pb")
                },
            ).also { instance = it }
        }
    }
}
