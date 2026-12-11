package io.github.leroyjg.arabe.content

import io.github.leroyjg.arabe.arabic.ArabicScript

/** Règles d'une compréhension orale (docs/comprehension-orale.md). */
object Listening {
    /** Durée visée d'une écoute, en secondes : assez courte pour l'écouter trois fois. */
    val SECONDS = 60..120

    /** Nombre de questions d'une écoute. */
    val QUESTIONS = 4..7

    /** Mots nouveaux au plus (pas encore enseignés à ce point du parcours). */
    const val MAX_GLOSSARY = 6

    /** Débit d'une voix arabe un peu ralentie, en mots par seconde (mots graphiques : `وَبِالْكِتَابِ` compte pour un). */
    private const val WORDS_PER_SECOND = 1.8

    /** Silence entre deux lignes, en secondes (celui du lecteur et celui de la voix). */
    private const val PAUSE_SECONDS = 0.6

    /** Nombre de mots arabes de l'écoute. */
    fun words(screen: ListeningScreen): Int = screen.lines.sumOf { words(it.ar) }

    fun words(text: String): Int = text.split(' ', '\n').count { w -> w.any { ArabicScript.isLetter(it) } }

    /** Durée estimée d'une écoute, en secondes (une seule écoute, à vitesse normale). */
    fun estimatedSeconds(screen: ListeningScreen): Int =
        (words(screen) / WORDS_PER_SECOND + PAUSE_SECONDS * screen.lines.size).toInt()
}
