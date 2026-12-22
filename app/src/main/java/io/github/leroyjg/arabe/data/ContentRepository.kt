package io.github.leroyjg.arabe.data

import android.content.res.AssetManager
import io.github.leroyjg.arabe.conjugation.ConjugationIndex
import io.github.leroyjg.arabe.conjugation.Conjugations
import io.github.leroyjg.arabe.content.ContentIssue
import io.github.leroyjg.arabe.content.ContentLoader
import io.github.leroyjg.arabe.content.ContentSource
import io.github.leroyjg.arabe.content.Course
import io.github.leroyjg.arabe.content.CourseIndex
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.FileNotFoundException

/** Contenu des cours lu dans les assets de l'APK (dossier `content/`). */
class AssetContentSource(private val assets: AssetManager, private val root: String = "content") : ContentSource {
    override fun read(path: String): String? = try {
        assets.open("$root/$path").bufferedReader(Charsets.UTF_8).use { it.readText() }
    } catch (_: FileNotFoundException) {
        null
    }

    override fun list(dir: String): List<String>? = assets.list("$root/$dir")?.toList()
}

sealed interface ContentState {
    data object Loading : ContentState
    /** [loadMillis] : durée du chargement au démarrage (affichée dans Paramètres, « À propos »). */
    class Ready(val course: Course, val index: CourseIndex, val loadMillis: Long = 0) : ContentState
    class Failed(val issues: List<ContentIssue>) : ContentState
}

/** Charge le cours une fois, en arrière-plan, au démarrage de l'app. */
class ContentRepository(private val source: ContentSource, private val courseDir: String = "ar") {
    private val _state = MutableStateFlow<ContentState>(ContentState.Loading)
    val state: StateFlow<ContentState> = _state.asStateFlow()

    private val _conjugations = MutableStateFlow<ConjugationIndex?>(null)
    /** Les tableaux de conjugaison, lus juste après le cours pour ne pas retarder le démarrage ; null en attendant. */
    val conjugations: StateFlow<ConjugationIndex?> = _conjugations.asStateFlow()

    init {
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            _state.value = load()
            _conjugations.value = Conjugations.load(source, courseDir, mutableListOf())?.let(::ConjugationIndex)
        }
    }

    // Les fichiers sont décodés en parallèle sur tous les cœurs : c'est l'essentiel du temps de démarrage.
    private suspend fun load(): ContentState = try {
        val start = System.nanoTime()
        val result = ContentLoader(source).loadConcurrently(courseDir)
        val course = result.course
        if (course != null && result.issues.isEmpty()) {
            val index = CourseIndex(course)
            ContentState.Ready(course, index, (System.nanoTime() - start) / 1_000_000)
        } else {
            ContentState.Failed(result.issues)
        }
    } catch (e: Exception) {
        ContentState.Failed(listOf(ContentIssue(courseDir, e.toString())))
    }
}
