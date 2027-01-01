package io.github.leroyjg.arabe.data

import android.content.res.AssetManager
import io.github.leroyjg.arabe.conjugation.ConjugationIndex
import io.github.leroyjg.arabe.conjugation.Conjugations
import io.github.leroyjg.arabe.content.ContentIssue
import io.github.leroyjg.arabe.content.ContentLoader
import io.github.leroyjg.arabe.content.ContentPack
import io.github.leroyjg.arabe.content.ContentSource
import io.github.leroyjg.arabe.content.Course
import io.github.leroyjg.arabe.content.CourseIndex
import io.github.leroyjg.arabe.reading.ReadingCourse
import io.github.leroyjg.arabe.reading.ReadingLoader
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface ContentState {
    data object Loading : ContentState
    /** [loadMillis] : durée du chargement au démarrage (affichée dans Paramètres, « À propos »). */
    class Ready(val course: Course, val index: CourseIndex, val loadMillis: Long = 0) : ContentState
    class Failed(val issues: List<ContentIssue>) : ContentState
}

/** Charge le cours une fois, en arrière-plan, au démarrage de l'app ([ContentPack] : les textes rangés dans l'APK). */
class ContentRepository(private val assets: AssetManager, private val courseDir: String = "ar", private val readingFirst: Boolean = false) {
    private val _state = MutableStateFlow<ContentState>(ContentState.Loading)
    val state: StateFlow<ContentState> = _state.asStateFlow()

    private val _conjugations = MutableStateFlow<ConjugationIndex?>(null)
    /** Les tableaux de conjugaison, lus juste après le cours pour ne pas retarder le démarrage ; null en attendant. */
    val conjugations: StateFlow<ConjugationIndex?> = _conjugations.asStateFlow()

    private val _reading = MutableStateFlow<ReadingCourse?>(null)
    /** « L'alphabet arabe » ; lu en premier si c'est lui qu'on ouvre ([readingFirst]). */
    val reading: StateFlow<ReadingCourse?> = _reading.asStateFlow()
    private val readingLoaded = CompletableDeferred<ReadingCourse?>()

    private val source: ContentSource by lazy { ContentPack { offset, size -> assets.readPart(ContentPack.PATH, offset, size) } }

    init {
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            if (readingFirst) loadReading()
            val loaded = load()
            _state.value = loaded
            if (!readingFirst) loadReading()
            if (loaded is ContentState.Ready) {
                loaded.course.meanings.prepare()
                _conjugations.value = Conjugations.load(source, courseDir, mutableListOf())?.let(::ConjugationIndex)
            }
        }
    }

    private fun loadReading() {
        val course = runCatching { ReadingLoader(source).load() }.getOrNull()
        _reading.value = course
        readingLoaded.complete(course)
    }

    /** « L'alphabet arabe », une fois lu ; null s'il n'a pas pu l'être. */
    suspend fun awaitReading(): ReadingCourse? = readingLoaded.await()

    // Les chapitres sont décodés en parallèle sur tous les cœurs : c'est l'essentiel du temps de démarrage.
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
