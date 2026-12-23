package com.shadowstudiolabs.shadowfan

import android.app.Application
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.datastore.core.DataMigration
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray

sealed interface ShopItem

enum class Skin(val id: String, val title: String) : ShopItem {
    Classic("classic", "Classic"),
    Furnace("furnace", "Furnace Fan"),
    Frost("frost", "Frost Fan"),
    Cosmic("cosmic_vortex", "Cosmic Vortex"),
    Titanium("titanium_storm", "Titanium Storm"),
    Infinity("infinity_air", "Infinity Air")
}

enum class Breeze(val id: String, val title: String, val description: String, val free: Boolean = false) : ShopItem {
    None("none", "None", "Just the fan and its own atmosphere.", true),
    Gentle("gentle", "Gentle Breeze", "Soft ribbons of air and floating dust.", true),
    Firefly("firefly", "Firefly Night", "Golden lights drifting in the dusk."),
    Petal("petal", "Petal Drift", "Pink cherry blossoms on the wind."),
    Snow("snow", "Snowfall", "Slowly turning crystals of ice."),
    Ember("ember", "Ember Glow", "Warm sparks with amber trails."),
    Aurora("aurora", "Aurora Flow", "Waves of violet, cyan and green.")
}

data class Settings(
    val dark: Boolean = false,
    val palette: Palette = palettes[1],
    val skin: Skin = Skin.Classic,
    val unlocked: Set<String> = setOf("classic"),
    val breeze: Breeze = Breeze.None,
    val breezeUnlocks: Set<String> = emptySet()
) {
    fun owns(effect: Breeze) = effect.free || effect.id in breezeUnlocks
}

private val dark = booleanPreferencesKey("dark")
private val color = stringPreferencesKey("color")
private val skin = stringPreferencesKey("skin")
private val unlocked = stringSetPreferencesKey("unlocked")
private val selectedBreeze = stringPreferencesKey("breeze")
private val breezeUnlocks = stringSetPreferencesKey("breezeUnlocks")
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

// Each value is a completed-work milestone, not a time estimate.
enum class StartupStep(val percent: Int) {
    Starting(0), Preferences(25), Appearance(45), Content(65), Audio(85), Home(100)
}

class FanModel(app: Application) : AndroidViewModel(app) {
    private val store = app.store
    private val retry = Channel<Unit>(Channel.CONFLATED)
    private val completed = MutableStateFlow(StartupStep.Starting)
    val startup = completed.asStateFlow()
    val failed = MutableStateFlow(false)
    val settings = store.data
        .map { it.toSettings() }
        .retryWhen { _, _ ->
            failed.value = true
            retry.receive()
            failed.value = false
            true
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun retryStartup() { retry.trySend(Unit) }

    private fun mark(step: StartupStep) {
        if (step > completed.value) completed.value = step
    }

    private fun Preferences.toSettings(): Settings {
        val darkMode = this[dark] == true
        mark(StartupStep.Preferences)
        val palette = palettes.find { it.id == this[color] } ?: palettes[1]
        val selected = Skin.entries.find { it.id == this[skin] } ?: Skin.Classic
        mark(StartupStep.Appearance)
        val owned = this[unlocked].orEmpty() + "classic"
        val effects = this[breezeUnlocks].orEmpty()
        val breeze = Breeze.entries.find { it.id == this[selectedBreeze] &&
            (it.free || it.id in effects) } ?: Breeze.None
        mark(StartupStep.Content)
        // Resolve the local profile, but defer decoding and audio focus until Power.
        if (completed.value < StartupStep.Audio) audioProfiles.getValue(selected.id)
        mark(StartupStep.Audio)
        return Settings(darkMode,palette,selected,owned,breeze,effects)
    }

    val playback = FanPlayback.state.asStateFlow()
    val ads = Rewards(app)

    init {
        viewModelScope.launch {
            settings.filterNotNull().collect { prefs ->
                FanPlayback.state.update { it.copy(skin = prefs.skin) }
            }
        }
    }

    fun homeLaidOut() = mark(StartupStep.Home)

    fun togglePower() {
        if (playback.value.on) FanPlayback.stop()
        else FanPlayback.start(getApplication(), settings.value?.skin ?: Skin.Classic)
    }

    fun setSpeed(level: Int) = FanPlayback.state.update { it.transition(it.on, level) }

    fun timer(minutes: Int?, startFan: Boolean) {
        if (startFan && !playback.value.on && minutes != null)
            FanPlayback.start(getApplication(), settings.value?.skin ?: Skin.Classic, minutes)
        else FanPlayback.timer(minutes)
    }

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
    fun applySkin(s: Skin) {
        if (s == Skin.Classic || s.id in settings.value?.unlocked.orEmpty()) {
            FanPlayback.selectSkin(s)
            save { it[skin] = s.id }
        }
    }
    fun unlock(s: Skin) = save { it[unlocked] = it[unlocked].orEmpty() + s.id }

    fun applyBreeze(effect: Breeze) = save {
        if (effect.free || effect.id in it[breezeUnlocks].orEmpty()) it[selectedBreeze] = effect.id
    }

    fun rewardBreeze(effect: Breeze) = save {
        it[breezeUnlocks] = it[breezeUnlocks].orEmpty() + effect.id
        it[selectedBreeze] = effect.id
    }
}
