package io.github.leroyjg.arabe.badges

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Un badge du catalogue (fichier `assets/badges/catalogue.json`, écrit par `tools/badges_catalogue.py`).
 * [mesure] dit ce que l'app compte (« serie-lecons », « cours-valide:medine-t1 »…) ; [seuil] le nombre à atteindre
 * pour une famille (-1 : tous ceux du périmètre). [id] est stable : un badge publié ne change jamais d'identifiant.
 */
@Serializable
data class BadgeDef(
    val id: String,
    val nom: String,
    val condition: String,
    /** 1 bronze, 2 argent, 3 or, 4 platine, 5 diamant, 6 émeraude (toujours secret). */
    val niveau: Int,
    val secret: Boolean,
    /** Badge de date ou d'heure : il ne compte que les séances à l'heure fiable (anti-triche). */
    val horloge: Boolean,
    val icone: String,
    val categorie: String,
    val famille: String? = null,
    val mesure: String,
    val seuil: Int = 0,
    val ordre: Int = 0,
    /** Où il se gagne : dans les cours ([COURS]), dans « L'alphabet arabe » seulement ([ALPHABET]), ou dans l'un comme dans l'autre ([PARTOUT]). */
    val lieu: String = COURS,
) {
    /** Nom de la mesure, sans son paramètre (« cours-valide » pour « cours-valide:medine-t1 »). */
    val code: String get() = mesure.substringBefore(':')

    /** Paramètre de la mesure (« medine-t1 », « 16 »…), ou null. */
    val param: String? get() = mesure.substringAfter(':', "").ifEmpty { null }

    /** Le nombre à atteindre, quand la mesure le porte (« lire-lettres:14 »). */
    val count: Int get() = param?.toIntOrNull() ?: Int.MAX_VALUE

    companion object {
        const val COURS = "cours"
        const val ALPHABET = "alphabet"
        const val PARTOUT = "partout"
    }
}

@Serializable
data class BadgeCatalogFile(val version: Int, val perimetre: List<String>, val badges: List<BadgeDef>)

/** Le catalogue des badges, et le périmètre figé des cours qu'il couvre. */
class BadgeCatalog(val perimetre: Set<String>, val badges: List<BadgeDef>) {
    private val byId = badges.associateBy { it.id }

    fun badge(id: String): BadgeDef? = byId[id]

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        fun parse(text: String): BadgeCatalog {
            val file = json.decodeFromString(BadgeCatalogFile.serializer(), text)
            require(file.badges.map { it.id }.toSet().size == file.badges.size) { "identifiant de badge en double" }
            return BadgeCatalog(file.perimetre.toSet(), file.badges)
        }

        const val NIVEAU_DIAMANT = 5
        const val NIVEAU_EMERAUDE = 6
    }
}
