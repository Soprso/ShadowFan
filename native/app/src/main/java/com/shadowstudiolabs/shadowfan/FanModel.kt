package com.shadowstudiolabs.shadowfan

import android.app.Application
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.datastore.core.DataMigration
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray

enum class Skin(val id: String, val title: String, val sound: Int) {
    Classic("classic", "Classic", R.raw.fanlevel5),
    Furnace("furnace", "Furnace Fan", R.raw.furnace),
    Frost("frost", "Frost Fan", R.raw.frost)
}

data class Settings(
    val dark: Boolean = false,
    val palette: Palette = palettes[1],
    val skin: Skin = Skin.Classic,
    val unlocked: Set<String> = setOf("classic")
)

private val dark = booleanPreferencesKey("dark")
private val color = stringPreferencesKey("color")
private val skin = stringPreferencesKey("skin")
private val unlocked = stringSetPreferencesKey("unlocked")
private val imported = booleanPreferencesKey("asyncStorageImported")

// AsyncStorage 2.2.0 ReactDatabaseSupplier (useNextStorage defaults to false).
// A failed read aborts the whole transaction including the marker. Never clear RKStorage.
private class LegacyStorage(private val context: Context) : DataMigration<Preferences> {
    override suspend fun shouldMigrate(currentData: Preferences) = currentData[imported] != true

    override suspend fun migrate(currentData: Preferences): Preferences {
        val data = currentData.toMutablePreferences()
        val file = context.getDatabasePath("RKStorage")
        if (file.exists()) {
            val values = mutableMapOf<String, String>()
            // Android's default corruption handler can delete the file even on a read attempt.
            SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY, {
                throw java.io.IOException("Cannot read legacy preferences")
            }).use { db ->
                db.rawQuery("SELECT `key`, `value` FROM catalystLocalStorage WHERE `key` LIKE '@shadowfan/%'", null).use {
                    while (it.moveToNext()) values[it.getString(0)] = it.getString(1)
                }
            }
            values["@shadowfan/theme"]?.let { data[dark] = it == "dark" }
            values["@shadowfan/fan-color"]?.let { data[color] = it }
            val ids = data[unlocked].orEmpty().toMutableSet()
            values["@shadowfan/unlocked-skins"]?.let {
                val array = JSONArray(it)
                repeat(array.length()) { i -> ids.add(array.getString(i)) }
            }
            // Earlier versions could save an applied skin without a separate unlock list.
            values["@shadowfan/skin"]?.let {
                if (Skin.entries.any { s -> s.id == it }) {
                    data[skin] = it
                    ids.add(it)
                }
            }
            data[unlocked] = ids + "classic"
        }
        data[imported] = true
        return data
    }

    override suspend fun cleanUp() = Unit
}

private val Context.store by preferencesDataStore("fan", produceMigrations = { listOf(LegacyStorage(it)) })

class FanModel(app: Application) : AndroidViewModel(app) {
    private val store = app.store
    val failed = MutableStateFlow(false)
    val settings = store.data
        .catch { failed.value = true }
        .map { it.toSettings() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private fun Preferences.toSettings() = Settings(
        this[dark] == true,
        palettes.find { it.id == this[color] } ?: palettes[1],
        Skin.entries.find { it.id == this[skin] } ?: Skin.Classic,
        this[unlocked].orEmpty() + "classic"
    )

    val power = MutableStateFlow(false)
    val speed = MutableStateFlow(2)
    val ads = Rewards(app)

    private fun save(change: (MutablePreferences) -> Unit) {
        viewModelScope.launch {
            try {
                store.edit { change(it) }
            } catch (e: java.io.IOException) {
                failed.value = true
            }
        }
    }

    fun toggleTheme() = save { it[dark] = it[dark] != true }
    fun paint(p: Palette) = save { it[color] = p.id }
    fun applySkin(s: Skin) = save {
        if (s == Skin.Classic || s.id in it[unlocked].orEmpty()) it[skin] = s.id
    }
    fun unlock(s: Skin) = save { it[unlocked] = it[unlocked].orEmpty() + s.id }
}
