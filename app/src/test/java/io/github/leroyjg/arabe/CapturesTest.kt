package io.github.leroyjg.arabe

import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.captureScreenRoboImage
import io.github.leroyjg.arabe.data.ActivityResultEntity
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate
import java.time.ZoneId

/**
 * Captures d'écran de l'app entière (Robolectric, sans téléphone), pour vérifier l'interface sans pouvoir la
 * compiler ici. Lancé seulement avec `-Pcaptures=true` (voir app/build.gradle.kts) ; les images vont dans
 * `app/build/captures/` et la CI les recopie dans son journal.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xhdpi")
@OptIn(ExperimentalRoborazziApi::class)
class CapturesTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    private val app get() = compose.activity.application as ArabeApp

    private fun capture(name: String) {
        compose.waitForIdle()
        captureScreenRoboImage("build/captures/$name.png")
    }

    @Test
    fun captures() {
        runBlocking { app.container.progress.dao.insertAll(history(LocalDate.now())) }

        // L'en-tête montre la pastille 🔥 dès que le cours et l'historique sont chargés (série de 5 jours).
        val chip = hasContentDescription(app.getString(R.string.stats_chip_description)) and hasText("5")
        compose.waitUntil(timeoutMillis = 120_000) { compose.onAllNodes(chip).fetchSemanticsNodes().isNotEmpty() }
        capture("01-apprendre")

        compose.onNode(chip).performClick()
        capture("02-regularite")
        compose.onNode(hasText(app.getString(R.string.close))).performClick()

        compose.onNode(hasText(app.getString(R.string.tab_review)) and isSelectable()).performClick()
        capture("03-reviser")

        compose.onNode(hasText(app.getString(R.string.tab_settings)) and isSelectable()).performClick()
        compose.waitForIdle()
        // Jusqu'à la section « Objectif et rappel » (si l'écran a plusieurs zones défilantes, on capture le haut).
        runCatching { compose.onNode(hasScrollAction()).performScrollToNode(hasText(app.getString(R.string.settings_goal))) }
        capture("04-parametres")
    }

    /** Un historique fictif : une série de 5 jours jusqu'à aujourd'hui, et quelques jours épars avant. */
    private fun history(today: LocalDate): List<ActivityResultEntity> {
        val days = mapOf(0 to 60, 1 to 120, 2 to 80, 3 to 150, 4 to 100, 6 to 40, 7 to 110, 9 to 70, 13 to 30, 20 to 100, 21 to 90, 22 to 130, 30 to 50, 45 to 100)
        return days.map { (ago, xp) ->
            val date = today.minusDays(ago.toLong())
            ActivityResultEntity(
                activityId = "revision:vocabulaire",
                finishedAt = date.atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli(),
                localDate = date.toString(),
                score = 1.0,
                firstTryCorrect = xp / 10,
                exerciseCount = xp / 10,
                xp = xp,
                passed = true,
            )
        }
    }
}
