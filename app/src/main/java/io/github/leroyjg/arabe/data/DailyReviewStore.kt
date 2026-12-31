package io.github.leroyjg.arabe.data

import android.content.Context

/**
 * Le bloc de révision du jour (fichier de réglages « revision_du_jour ») : la liste des mots, celle des points de
 * grammaire et celle des formes à conjuguer, choisie la première fois que le bloc est demandé dans la journée (les plus menacés d'oubli, dans le temps
 * prévu). Elle ne change plus de la journée ; le lendemain, un nouveau bloc est choisi. Elle n'entre pas dans la
 * sauvegarde : un import ou une remise à zéro l'efface, et le bloc est choisi de nouveau.
 */
class DailyReviewStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    /** Le bloc [kind] du jour [day] ; [compute] le choisit s'il ne l'est pas encore. Avec [keepEmpty] faux, un bloc vide n'est pas
     *  gardé ; avec [keep] faux, rien n'est gardé : on regarde seulement ce que serait le bloc. */
    @Synchronized
    fun block(kind: String, day: Long, keepEmpty: Boolean = true, keep: Boolean = true, compute: () -> List<String>): List<String> {
        val dayKey = "$kind.jour"
        val keysKey = "$kind.cartes"
        if (prefs.getLong(dayKey, -1L) == day) {
            return prefs.getString(keysKey, "").orEmpty().split('\n').filter { it.isNotEmpty() }
        }
        val keys = compute()
        if (!keep || (keys.isEmpty() && !keepEmpty)) return keys
        prefs.edit().putLong(dayKey, day).putString(keysKey, keys.joinToString("\n")).apply()
        return keys
    }

    /** Oublie les blocs choisis (import d'une sauvegarde, remise à zéro). */
    @Synchronized
    fun clear() {
        prefs.edit().clear().commit()
    }

    companion object {
        private const val FILE = "revision_du_jour"
        const val VOCABULARY = "vocabulaire"
        const val GRAMMAR = "grammaire"
        const val CONJUGATION = "conjugaison"
    }
}
