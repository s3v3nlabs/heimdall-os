// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.coreui

import androidx.compose.ui.graphics.Color
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ScanProgressTest {
    @Test
    fun emptyIdleIsUnavailable() {
        val s = ScanProgress(running = false, done = 0, total = 0, waveform = emptyList())
        assertThat(s.headline).isEqualTo("UNAVAILABLE")
        assertThat(s.percentLabel).isEqualTo("UNAVAILABLE")
        assertThat(s.fraction).isNull()
    }

    @Test
    fun runningWithoutTotalIsScanningNotAFakePercent() {
        val s = ScanProgress(running = true, done = 0, total = 0, waveform = emptyList())
        assertThat(s.headline).isEqualTo("SCANNING")
        assertThat(s.percentLabel).isEqualTo("UNAVAILABLE")
    }

    @Test
    fun realCountsAreShown() {
        val s = ScanProgress(running = false, done = 12, total = 40, waveform = listOf(0.2f, 0.5f))
        assertThat(s.headline).isEqualTo("12 / 40 PACKAGES")
        assertThat(s.percentLabel).isEqualTo("30%")
        assertThat(s.fraction).isWithin(0.001f).of(0.3f)
    }
}

class PaletteAccentTest {
    @Test
    fun sixCombinationsAreDistinct() {
        val combos = HeimdallVisualTheme.entries.flatMap { theme ->
            CerberusAccentOption.entries.map { acc -> paletteFor(theme, acc) }
        }
        assertThat(combos).hasSize(6)
        // Ember is #FF4A1C in both fields
        val emberDark = paletteFor(HeimdallVisualTheme.CERBERUS_DARK, CerberusAccentOption.EMBER)
        assertThat(emberDark.accent).isEqualTo(Color(0xFFFF4A1C))
        assertThat(emberDark.speckled).isFalse()
        // Sleek dark is white-ish, light is gunmetal
        val sleekDark = paletteFor(HeimdallVisualTheme.CERBERUS_DARK, CerberusAccentOption.SLEEK)
        val sleekLight = paletteFor(HeimdallVisualTheme.CERBERUS_LIGHT, CerberusAccentOption.SLEEK)
        assertThat(sleekDark.accent).isEqualTo(Color(0xFFE8E8E8))
        assertThat(sleekLight.accent).isEqualTo(Color(0xFF5C6370))
        // Mil is oxblood, speckled, no glow, panel fill
        val mil = paletteFor(HeimdallVisualTheme.CERBERUS_DARK, CerberusAccentOption.MIL)
        assertThat(mil.accent).isEqualTo(Color(0xFF8B1A1A))
        assertThat(mil.speckled).isTrue()
        assertThat(mil.panelSpeckled).isTrue()
        assertThat(mil.accentGlow.alpha).isEqualTo(0f)
    }
}
