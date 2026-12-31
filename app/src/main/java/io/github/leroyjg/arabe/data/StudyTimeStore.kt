package io.github.leroyjg.arabe.data

import android.content.Context
import io.github.leroyjg.arabe.engine.StudyDay
import io.github.leroyjg.arabe.engine.StudyKind
import io.github.leroyjg.arabe.engine.StudyTotals
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.time.LocalDate

/**
 * Temps d'étude, jour par jour (fichier de réglages « temps_etude » : une clé par date locale (de 3 h à 3 h), « 2026-12-12 »,
 * et pour valeur les millisecondes des leçons, de la révision du vocabulaire, de celle de la grammaire, de la conjugaison
 * et des lettres, séparées par des virgules ; trois ou quatre valeurs les jours où il n'y avait pas la suite). Il fait partie de la
 * sauvegarde de la progression.
 */
class StudyTimeStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    private val _days = MutableStateFlow(readAll())

    /** Tous les jours enregistrés (date locale et millisecondes par sorte). */
    val days: StateFlow<List<StudyRecord>> = _days

    /** Ajoute [millis] millisecondes d'étude à aujourd'hui. */
    @Synchronized
    fun add(kind: StudyKind, millis: Long) {
        if (millis <= 0) return
        val date = learnerToday().toString()
        val old = decode(date, prefs.getString(date, null)) ?: StudyRecord(date, 0, 0, 0)
        val new = old.plus(kind, millis)
        prefs.edit().putString(date, new.encode()).apply()
        _days.value = _days.value.filter { it.localDate != date } + new
    }

    /** Remplace tout le temps d'étude (import d'une sauvegarde, réinitialisation). */
    @Synchronized
    fun replaceAll(records: List<StudyRecord>) {
        val edit = prefs.edit().clear()
        for (r in records) edit.putString(r.localDate, r.encode())
        edit.commit()
        _days.value = readAll()
    }

    private fun readAll(): List<StudyRecord> =
        prefs.all.mapNotNull { (key, value) -> decode(key, value as? String) }.sortedBy { it.localDate }

    private fun decode(date: String, value: String?): StudyRecord? {
        if (value == null || runCatching { LocalDate.parse(date) }.isFailure) return null
        val parts = value.split(',').map { it.toLongOrNull() ?: return null }
        if (parts.size !in 3..5 || parts.any { it < 0 }) return null
        return StudyRecord(date, parts[0], parts[1], parts[2], parts.getOrElse(3) { 0 }, parts.getOrElse(4) { 0 })
    }

    companion object {
        private const val FILE = "temps_etude"
    }
}

/** Le temps d'étude d'une journée, en millisecondes, tel qu'il est enregistré. */
data class StudyRecord(
    val localDate: String,
    val lessonsMillis: Long,
    val vocabularyMillis: Long,
    val grammarMillis: Long,
    val conjugationMillis: Long = 0,
    val lettersMillis: Long = 0,
) {
    fun plus(kind: StudyKind, millis: Long): StudyRecord = when (kind) {
        StudyKind.LESSONS -> copy(lessonsMillis = lessonsMillis + millis)
        StudyKind.VOCABULARY -> copy(vocabularyMillis = vocabularyMillis + millis)
        StudyKind.GRAMMAR -> copy(grammarMillis = grammarMillis + millis)
        StudyKind.CONJUGATION -> copy(conjugationMillis = conjugationMillis + millis)
        StudyKind.LETTERS -> copy(lettersMillis = lettersMillis + millis)
    }

    fun encode(): String = "$lessonsMillis,$vocabularyMillis,$grammarMillis,$conjugationMillis" + if (lettersMillis > 0) ",$lettersMillis" else ""
}

/** Les jours enregistrés, prêts à être comptés. */
fun List<StudyRecord>.toStudyDays(): List<StudyDay> = mapNotNull { r ->
    runCatching { LocalDate.parse(r.localDate).toEpochDay() }.getOrNull()
        ?.let { StudyDay(it, r.lessonsMillis, r.vocabularyMillis, r.grammarMillis, r.conjugationMillis, r.lettersMillis) }
}

/** Les totaux (en tout, aujourd'hui, cette semaine, ce mois) à la date du jour ; [kinds] : ce qu'on additionne. */
fun studyTotals(records: List<StudyRecord>, kinds: Collection<StudyKind> = StudyKind.entries): StudyTotals =
    StudyTotals(records.toStudyDays(), learnerToday().toEpochDay(), kinds)
