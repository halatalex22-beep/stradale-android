package com.stradale.game.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.stradale.game.domain.StradaleEngine
import com.stradale.game.model.GameState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.stradaleDataStore: DataStore<Preferences> by preferencesDataStore(name = "stradale_game_prefs")

class GameRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val stateKey = stringPreferencesKey("game_state_json")

    val gameStateFlow: Flow<GameState> = context.stradaleDataStore.data.map { prefs ->
        val raw = prefs[stateKey]
        if (raw.isNullOrBlank()) {
            StradaleEngine.createInitialState()
        } else {
            runCatching { json.decodeFromString<GameState>(raw) }
                .getOrElse { StradaleEngine.createInitialState() }
        }
    }

    suspend fun saveState(state: GameState) {
        val serialized = json.encodeToString(state)
        context.stradaleDataStore.edit { prefs ->
            prefs[stateKey] = serialized
        }
    }

    suspend fun resetGame(): GameState {
        val fresh = StradaleEngine.createInitialState()
        saveState(fresh)
        return fresh
    }
}
