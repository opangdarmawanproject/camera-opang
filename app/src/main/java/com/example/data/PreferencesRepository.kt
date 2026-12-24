package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CameraAspectRatio
import com.example.model.GridOverlayMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.cineLensDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "cinelens_preferences"
)

data class UserCameraPreferences(
    val dualSaveEnabled: Boolean = false,
    val gridMode: GridOverlayMode = GridOverlayMode.RULE_OF_THIRDS,
    val aspectRatio: CameraAspectRatio = CameraAspectRatio.RATIO_4_3,
    val lastThemeId: String = "cyber_neo_tokyo"
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val DUAL_SAVE = booleanPreferencesKey("dual_save_enabled")
        val GRID_MODE = stringPreferencesKey("grid_mode")
        val ASPECT_RATIO = stringPreferencesKey("aspect_ratio")
        val LAST_THEME_ID = stringPreferencesKey("last_theme_id")
    }

    val preferencesFlow: Flow<UserCameraPreferences> = context.cineLensDataStore.data.map { prefs ->
        UserCameraPreferences(
            dualSaveEnabled = prefs[Keys.DUAL_SAVE] ?: false,
            gridMode = runCatching {
                GridOverlayMode.valueOf(prefs[Keys.GRID_MODE] ?: GridOverlayMode.RULE_OF_THIRDS.name)
            }.getOrDefault(GridOverlayMode.RULE_OF_THIRDS),
            aspectRatio = runCatching {
                CameraAspectRatio.valueOf(prefs[Keys.ASPECT_RATIO] ?: CameraAspectRatio.RATIO_4_3.name)
            }.getOrDefault(CameraAspectRatio.RATIO_4_3),
            lastThemeId = prefs[Keys.LAST_THEME_ID] ?: "cyber_neo_tokyo"
        )
    }

    suspend fun setDualSave(enabled: Boolean) {
        context.cineLensDataStore.edit { it[Keys.DUAL_SAVE] = enabled }
    }

    suspend fun setGridMode(mode: GridOverlayMode) {
        context.cineLensDataStore.edit { it[Keys.GRID_MODE] = mode.name }
    }

    suspend fun setAspectRatio(ratio: CameraAspectRatio) {
        context.cineLensDataStore.edit { it[Keys.ASPECT_RATIO] = ratio.name }
    }

    suspend fun setLastThemeId(themeId: String) {
        context.cineLensDataStore.edit { it[Keys.LAST_THEME_ID] = themeId }
    }
}
