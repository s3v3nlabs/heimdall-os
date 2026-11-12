// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.companion.data

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import llc.singularitydefense.heimdall.coreui.CerberusAccentOption
import llc.singularitydefense.heimdall.coreui.HeimdallVisualTheme

val Context.companionDataStore: DataStore<Preferences> by preferencesDataStore(name = "companion")

data class CompanionSettings(
    val theme: HeimdallVisualTheme = HeimdallVisualTheme.CERBERUS_DARK,
    val accent: CerberusAccentOption = CerberusAccentOption.EMBER,
    val hubUrl: String = "",
    val hubSyncEnabled: Boolean = false,
)

class CompanionPrefs(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme")
    private val accentKey = stringPreferencesKey("accent")
    private val hubKey = stringPreferencesKey("hub_url")
    private val syncKey = booleanPreferencesKey("hub_sync")

    val flow: Flow<CompanionSettings> = context.companionDataStore.data.map { p ->
        CompanionSettings(
            theme = HeimdallVisualTheme.fromId(p[themeKey]),
            accent = CerberusAccentOption.fromId(p[accentKey]),
            hubUrl = p[hubKey].orEmpty(),
            hubSyncEnabled = p[syncKey] == true,
        )
    }

    suspend fun setTheme(theme: HeimdallVisualTheme) {
        context.companionDataStore.edit { it[themeKey] = theme.id }
    }

    suspend fun setAccent(accent: CerberusAccentOption) {
        context.companionDataStore.edit { it[accentKey] = accent.id }
    }

    suspend fun setHubUrl(url: String) {
        context.companionDataStore.edit { it[hubKey] = url.trim() }
    }

    suspend fun setHubSync(enabled: Boolean) {
        context.companionDataStore.edit { it[syncKey] = enabled }
    }

    /** Bearer lives in EncryptedSharedPreferences (Keystore-backed). Never logged. */
    fun tokenStore(): SharedPreferences? = try {
        val key = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)
        EncryptedSharedPreferences.create(
            "hub_token",
            key,
            context,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    } catch (_: Throwable) {
        null
    }

    fun token(): String? = try {
        tokenStore()?.getString("bearer", null)?.trim()?.takeIf { it.isNotEmpty() }
    } catch (_: Throwable) {
        null
    }

    fun setToken(value: String?) {
        val store = tokenStore() ?: return
        if (value.isNullOrBlank()) store.edit().remove("bearer").apply()
        else store.edit().putString("bearer", value.trim()).apply()
    }
}
