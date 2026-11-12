// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.launcher

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import llc.singularitydefense.heimdall.coreui.CerberusAccentOption
import llc.singularitydefense.heimdall.coreui.HeimdallVisualTheme

data class OperatorSettings(
    val theme: HeimdallVisualTheme = HeimdallVisualTheme.CERBERUS_DARK,
    val accent: CerberusAccentOption = CerberusAccentOption.EMBER,
    val hubUrl: String = "",
)

class OperatorPrefs(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme")
    private val accentKey = stringPreferencesKey("accent")
    private val hubKey = stringPreferencesKey("hub_url")

    val flow: Flow<OperatorSettings> = context.operatorDataStore.data.map { p ->
        OperatorSettings(
            theme = HeimdallVisualTheme.fromId(p[themeKey]),
            accent = CerberusAccentOption.fromId(p[accentKey]),
            hubUrl = p[hubKey].orEmpty(),
        )
    }

    suspend fun setTheme(theme: HeimdallVisualTheme) {
        context.operatorDataStore.edit { it[themeKey] = theme.id }
    }

    suspend fun setAccent(accent: CerberusAccentOption) {
        context.operatorDataStore.edit { it[accentKey] = accent.id }
    }

    suspend fun setHubUrl(url: String) {
        context.operatorDataStore.edit { it[hubKey] = url.trim() }
    }
}
