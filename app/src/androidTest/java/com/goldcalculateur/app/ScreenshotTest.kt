package com.goldcalculateur.app

import android.content.res.Configuration
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.goldcalculateur.app.core.CalcMode
import com.goldcalculateur.app.core.CalculationRunner
import com.goldcalculateur.app.core.IngotRow
import com.goldcalculateur.app.core.NumberFormatter
import com.goldcalculateur.app.core.WorkState
import com.goldcalculateur.app.ui.MainScreen
import com.goldcalculateur.app.ui.MainUiState
import com.goldcalculateur.app.ui.theme.GoldTheme
import com.goldcalculateur.engine.ScalePrecision
import java.io.File
import java.util.Locale
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Renders the real main screen (Arabic, RTL, dark) with the mockup's data and saves PNGs for review. */
@RunWith(AndroidJUnit4::class)
class ScreenshotTest {
    @get:Rule val rule = createComposeRule()

    private val rows = listOf(IngotRow(0, "100", "700"), IngotRow(1, "60", "720"), IngotRow(2, "40", "750"))

    private fun shot(name: String, mode: CalcMode, rows: List<IngotRow> = this.rows, target: String = "748", lang: String = "ar", withQuota: Boolean = false) {
        val base = InstrumentationRegistry.getInstrumentation().targetContext
        val cfg = Configuration(base.resources.configuration).apply { setLocale(Locale(lang)) }
        val arCtx = base.createConfigurationContext(cfg)
        val work = WorkState(rows, target, mode, "1000")
        val scale = ScalePrecision.G_0_01
        val state = MainUiState(
            work = work, scale = scale, selectedCutIndex = null,
            liveSummary = CalculationRunner.liveSummary(work),
            result = CalculationRunner.run(work, scale, null), restored = true,
        )
        val dirLayout = if (lang == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr
        rule.setContent {
            CompositionLocalProvider(LocalContext provides arCtx, LocalLayoutDirection provides dirLayout) {
                GoldTheme(dark = true) {
                    MainScreen(state, NumberFormatter(lang), com.goldcalculateur.app.ui.MainActions())
                    if (withQuota) com.goldcalculateur.app.ui.QuotaDialog(extra = 3, onWatch = {}, onRemoveAds = {}, onDismiss = {})
                }
            }
        }
        rule.waitForIdle()
        val dir = base.getExternalFilesDir(null)!!
        val bitmap = if (withQuota) {
            // A Dialog lives in its own window: capture the whole screen instead of the compose root.
            Thread.sleep(800)
            InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        } else rule.onRoot().captureToImage().asAndroidBitmap()
        File(dir, "$name.png").outputStream().use { bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun addMode() = shot("shot_add", CalcMode.ADD_INGOT)
    @Test fun cutMode() = shot("shot_cut", CalcMode.CUT_REFINE)
    @Test fun quotaDialog() = shot("shot_quota", CalcMode.ADD_INGOT, withQuota = true)
    @Test fun lowerKaratFrench() = shot(
        "shot_fr_lower", CalcMode.ADD_INGOT,
        listOf(IngotRow(0, "100", "730"), IngotRow(1, "100", "738")), "705", lang = "fr",
    )
    @Test fun lowerKarat() = shot(
        "shot_lower", CalcMode.ADD_INGOT,
        listOf(IngotRow(0, "100", "730"), IngotRow(1, "100", "738")), "705",
    )
}
// screenshot trigger
// retry
// retry2
// art
// fix
// again
// larger UI
// r2
// lower karat shot
// retry3
// retry4
// diag
// diag2
// store shots
