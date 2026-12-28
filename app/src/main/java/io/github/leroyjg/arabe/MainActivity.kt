package io.github.leroyjg.arabe

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import io.github.leroyjg.arabe.data.ContentState
import io.github.leroyjg.arabe.data.ThemeMode
import io.github.leroyjg.arabe.data.World
import io.github.leroyjg.arabe.ui.LoadingScreen
import io.github.leroyjg.arabe.ui.LocalAppContainer
import io.github.leroyjg.arabe.ui.activity.ActivityScreen
import io.github.leroyjg.arabe.ui.activity.ReviewKind
import io.github.leroyjg.arabe.ui.activity.ReviewSessionScreen
import io.github.leroyjg.arabe.ui.conjugation.ConjugationSessionScreen
import io.github.leroyjg.arabe.ui.badges.BadgesScreen
import io.github.leroyjg.arabe.ui.badges.NewBadgeHost
import io.github.leroyjg.arabe.ui.main.MainScreen
import io.github.leroyjg.arabe.ui.reading.LettersReviewScreen
import io.github.leroyjg.arabe.ui.reading.ReadingLessonScreen
import io.github.leroyjg.arabe.ui.regularity.RegularityScreen
import io.github.leroyjg.arabe.ui.review.FullReviewScreen
import io.github.leroyjg.arabe.ui.text.LocalReadingPrefs
import io.github.leroyjg.arabe.ui.text.ReadingPrefs
import io.github.leroyjg.arabe.ui.theme.ArabeTheme
import kotlinx.serialization.Serializable

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val container = (application as ArabeApp).container
        setContent {
            val settings by container.settings.state.collectAsStateWithLifecycle()
            val dark = when (settings.theme) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            // Icônes de la barre d'état lisibles quel que soit le thème choisi dans l'app.
            DisposableEffect(dark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { dark },
                    navigationBarStyle = SystemBarStyle.auto(LIGHT_SCRIM, DARK_SCRIM) { dark },
                )
                onDispose {}
            }
            ArabeTheme(darkTheme = dark) {
                // Interface en français : toujours de gauche à droite, même si le téléphone est en arabe.
                CompositionLocalProvider(
                    LocalLayoutDirection provides LayoutDirection.Ltr,
                    LocalAppContainer provides container,
                    LocalReadingPrefs provides ReadingPrefs(
                        hideHarakat = !settings.showHarakat,
                        arabicScale = settings.arabicScale,
                        showTranslit = settings.showTranslit,
                        autoPlay = settings.autoPlay,
                    ),
                ) {
                    val contentState by container.content.state.collectAsStateWithLifecycle()
                    val letters by container.content.reading.collectAsStateWithLifecycle()
                    // « Lire l'arabe », lu en premier, s'ouvre sans attendre tous les autres cours.
                    val opening = contentState == ContentState.Loading && (settings.world != World.READING || letters == null)
                    Box(Modifier.fillMaxSize()) {
                        AppNavHost()
                        // Écran d'ouverture tant que les cours se chargent, puis fondu vers l'app.
                        AnimatedVisibility(visible = opening, enter = EnterTransition.None, exit = fadeOut()) {
                            LoadingScreen()
                        }
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        (application as ArabeApp).container.setAudible(true)
    }

    /** On quitte l'app, ou l'écran s'éteint : une écoute ou un dialogue en cours s'arrête. */
    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) (application as ArabeApp).container.setAudible(false)
    }

    private companion object {
        val LIGHT_SCRIM = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
        val DARK_SCRIM = Color.argb(0x80, 0x1b, 0x1b, 0x1b)
    }
}

@Serializable
internal data object MainRoute

/** Une leçon ; [fromReview] : ouverte depuis « Revoir la leçon » d'une révision (badge « Le bon réflexe »). */
@Serializable
internal data class ActivityRoute(val activityId: String, val fromReview: Boolean = false)

/** Une leçon de « Lire l'arabe ». */
@Serializable
internal data class ReadingLessonRoute(val lessonId: String)

/** La révision des lettres. */
@Serializable
internal data object LettersReviewRoute

/** L'écran « Mes badges ». */
@Serializable
internal data object BadgesRoute

/** L'écran « Ma régularité ». */
@Serializable
internal data object RegularityRoute

/**
 * Séance de révision : [kind] « vocabulaire » (avec un [filter] facultatif) ou « grammaire » (avec un [topicId] facultatif),
 * « conjugaison » ([topicId] : un verbe, [filter] : « suite » ou un nombre de minutes), ou « tout » (les trois mélangées).
 */
@Serializable
internal data class ReviewRoute(val kind: String, val topicId: String? = null, val filter: String? = null)

@Composable
private fun AppNavHost() {
    val nav = rememberNavController()
    // Retour au parcours : `popBackStack(MainRoute)` ne fait rien si on y est déjà (un double appui sur
    // « Continuer » ne vide donc jamais la pile, ce qui laisserait un écran vide).
    Box(Modifier.fillMaxSize()) {
        NavHost(navController = nav, startDestination = MainRoute) {
            composable<MainRoute> {
                MainScreen(
                    onOpenActivity = { nav.navigate(ActivityRoute(it)) { launchSingleTop = true } },
                    onStartAll = { nav.navigate(ReviewRoute(ReviewKind.ALL)) { launchSingleTop = true } },
                    onStartVocabulary = { filter -> nav.navigate(ReviewRoute(ReviewKind.VOCABULARY, filter = filter)) { launchSingleTop = true } },
                    onStartGrammar = { topic -> nav.navigate(ReviewRoute(ReviewKind.GRAMMAR, topicId = topic)) { launchSingleTop = true } },
                    onStartConjugation = { verb, filter ->
                        nav.navigate(ReviewRoute(ReviewKind.CONJUGATION, topicId = verb, filter = filter)) { launchSingleTop = true }
                    },
                    onOpenBadges = { nav.navigate(BadgesRoute) { launchSingleTop = true } },
                    onOpenRegularity = { nav.navigate(RegularityRoute) { launchSingleTop = true } },
                    onOpenReadingLesson = { nav.navigate(ReadingLessonRoute(it)) { launchSingleTop = true } },
                    onStartLetters = { nav.navigate(LettersReviewRoute) { launchSingleTop = true } },
                )
            }
            composable<ActivityRoute> { entry ->
                val route = entry.toRoute<ActivityRoute>()
                ActivityScreen(activityId = route.activityId, onClose = { nav.popBackStack(MainRoute, inclusive = false) }, fromReview = route.fromReview)
            }
            composable<ReviewRoute> { entry ->
                val route = entry.toRoute<ReviewRoute>()
                // La leçon s'ouvre par-dessus la révision ; la fermer ramène au parcours.
                val openLesson: (String) -> Unit = { id -> nav.navigate(ActivityRoute(id, fromReview = true)) { launchSingleTop = true } }
                if (route.kind == ReviewKind.ALL) {
                    FullReviewScreen(onClose = { nav.popBackStack(MainRoute, inclusive = false) }, onOpenLesson = openLesson)
                    return@composable
                }
                if (route.kind == ReviewKind.CONJUGATION) {
                    ConjugationSessionScreen(verb = route.topicId, filter = route.filter, onClose = { nav.popBackStack(MainRoute, inclusive = false) })
                    return@composable
                }
                ReviewSessionScreen(
                    kind = route.kind,
                    topicId = route.topicId,
                    filter = route.filter,
                    onClose = { nav.popBackStack(MainRoute, inclusive = false) },
                    onOpenLesson = openLesson,
                )
            }
            composable<ReadingLessonRoute> { entry ->
                ReadingLessonScreen(
                    lessonId = entry.toRoute<ReadingLessonRoute>().lessonId,
                    onClose = { nav.popBackStack(MainRoute, inclusive = false) },
                    onNextLesson = { id -> nav.navigate(ReadingLessonRoute(id)) { popUpTo(MainRoute) } },
                )
            }
            composable<LettersReviewRoute> {
                LettersReviewScreen(onClose = { nav.popBackStack(MainRoute, inclusive = false) })
            }
            composable<BadgesRoute> {
                BadgesScreen(onBack = { nav.popBackStack() })
            }
            composable<RegularityRoute> {
                RegularityScreen(onBack = { nav.popBackStack() })
            }
        }
        // Un badge vient d'être gagné : sa fenêtre s'ouvre par-dessus l'écran en cours (fin de séance, action…).
        NewBadgeHost(onSeeAll = { nav.navigate(BadgesRoute) { launchSingleTop = true } })
    }
}
