package io.github.leroyjg.arabe.data

import android.content.Context
import io.github.leroyjg.arabe.badges.BadgeCounters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Les badges tels qu'ils sont sauvegardés (fichier de réglages « badges », et export de la progression). */
@Serializable
data class BadgeBackup(
    /** Badges gagnés : identifiant → jour (jours depuis le 1er janvier 1970). Jamais retirés. */
    val earned: Map<String, Long> = emptyMap(),
    /** Ce que l'historique des séances ne dit pas (missions, enchaînements, écriture…). */
    val counters: BadgeCounters = BadgeCounters(),
    /** Badges du catalogue déjà connus lors d'un calcul : un badge ajouté plus tard est attribué en silence. */
    val known: Set<String> = emptySet(),
    /** Badges gagnés pas encore annoncés (fenêtre « Nouveau badge ! »). */
    val pending: List<String> = emptyList(),
)

/**
 * La mémoire des badges : gagnés (avec leur date), à annoncer, compteurs, et le dernier relevé de l'horloge (pour
 * repérer une heure changée à la main).
 */
class BadgeStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }
    private var data: BadgeBackup = read()

    private val _earned = MutableStateFlow(data.earned)

    /** Badges gagnés : identifiant → jour. */
    val earned: StateFlow<Map<String, Long>> = _earned.asStateFlow()

    private val _pending = MutableStateFlow(data.pending)

    /** Badges gagnés à annoncer, dans l'ordre. */
    val pending: StateFlow<List<String>> = _pending.asStateFlow()

    /** Vrai tant que les badges n'ont jamais été calculés (premier lancement avec les badges : rattrapage en silence). */
    @get:Synchronized
    val firstRun: Boolean get() = !prefs.contains(KEY)

    @Synchronized
    fun snapshot(): BadgeBackup = data

    @Synchronized
    fun counters(): BadgeCounters = data.counters

    @Synchronized
    fun updateCounters(change: (BadgeCounters) -> BadgeCounters) {
        val next = change(data.counters)
        if (next != data.counters) write(data.copy(counters = next))
    }

    /**
     * Ajoute les badges [fresh] (identifiant → jour). Ceux de [announce] sont annoncés ; les autres (rattrapage,
     * badges ajoutés au catalogue) sont gagnés en silence. [catalog] : les badges du catalogue, désormais connus.
     */
    @Synchronized
    fun record(fresh: Map<String, Long>, announce: Collection<String>, catalog: Set<String>) {
        val earned = data.earned + fresh.filterKeys { it !in data.earned }
        val pending = data.pending + announce.filter { it in fresh && it !in data.pending && it !in data.earned }
        write(data.copy(earned = earned, pending = pending, known = data.known + catalog))
    }

    /** Le badge [id] a été annoncé. */
    @Synchronized
    fun dismiss(id: String) {
        write(data.copy(pending = data.pending - id))
    }

    /** Remplace tout (import d'une sauvegarde ; null : remise à zéro). */
    @Synchronized
    fun replace(backup: BadgeBackup?) {
        if (backup == null) {
            prefs.edit().clear().commit()
            data = BadgeBackup()
            _earned.value = data.earned
            _pending.value = data.pending
        } else {
            write(backup.copy(pending = emptyList()))
        }
    }

    /**
     * Anti-triche : l'heure d'une séance est-elle fiable ? Non si la date et l'heure automatiques sont coupées, si
     * l'heure recule par rapport au relevé précédent, ou si, sans redémarrage, l'horloge a avancé bien plus que le
     * chronomètre du téléphone (qui, lui, ne se règle pas).
     */
    @Synchronized
    fun clockTrusted(wallMillis: Long, elapsedMillis: Long, automaticTime: Boolean): Boolean {
        val lastWall = prefs.getLong(KEY_WALL, -1L)
        val lastElapsed = prefs.getLong(KEY_ELAPSED, -1L)
        var trusted = automaticTime
        if (lastWall >= 0) {
            if (wallMillis < lastWall - TOLERANCE_MILLIS) trusted = false
            val sameBoot = elapsedMillis >= lastElapsed
            if (sameBoot && (wallMillis - lastWall) - (elapsedMillis - lastElapsed) > TOLERANCE_MILLIS) trusted = false
        }
        prefs.edit().putLong(KEY_WALL, maxOf(wallMillis, lastWall)).putLong(KEY_ELAPSED, elapsedMillis).apply()
        return trusted
    }

    private fun read(): BadgeBackup =
        prefs.getString(KEY, null)?.let { runCatching { json.decodeFromString(BadgeBackup.serializer(), it) }.getOrNull() } ?: BadgeBackup()

    private fun write(next: BadgeBackup) {
        data = next
        prefs.edit().putString(KEY, json.encodeToString(BadgeBackup.serializer(), next)).apply()
        _earned.value = next.earned
        _pending.value = next.pending
    }

    companion object {
        private const val FILE = "badges"
        private const val KEY = "badges"
        private const val KEY_WALL = "horloge"
        private const val KEY_ELAPSED = "chronometre"
        private const val TOLERANCE_MILLIS = 10 * 60 * 1000L
    }
}
