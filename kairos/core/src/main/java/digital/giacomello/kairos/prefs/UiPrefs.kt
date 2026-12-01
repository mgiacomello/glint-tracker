package digital.giacomello.kairos.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.uiStore by preferencesDataStore(name = "kairos_ui")

/** Preferenze di interfaccia ricordate tra un'apertura e l'altra (per dispositivo). */
class UiPrefs(private val context: Context) {
    private val mapWorldKey = booleanPreferencesKey("stats_map_world")

    /** Vista della mappa rotte nelle statistiche: true = Mondo, false = Europa (default). */
    val mapWorld: Flow<Boolean> = context.uiStore.data.map { it[mapWorldKey] ?: false }

    suspend fun setMapWorld(world: Boolean) {
        context.uiStore.edit { it[mapWorldKey] = world }
    }
}
