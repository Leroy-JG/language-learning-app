package io.github.leroyjg.arabe.conjugation

import io.github.leroyjg.arabe.arabic.ArabicScript
import io.github.leroyjg.arabe.content.AudioNeed
import io.github.leroyjg.arabe.content.ContentIssue
import io.github.leroyjg.arabe.content.ContentJson
import io.github.leroyjg.arabe.content.ContentSource
import io.github.leroyjg.arabe.content.Course
import io.github.leroyjg.arabe.content.ItemKind
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException

/**
 * Les tableaux de conjugaison du module « Conjugaison » (docs/conjugaison.md) : un fichier `conjugaison.json` à la
 * racine du cours, écrit par `tools/conjugaison.py --ecrire` à partir des verbes enseignés.
 */
@Serializable
data class ConjugationFile(
    val formatVersion: Int,
    /** Rappel pour qui ouvre le fichier (il est écrit par l'outil). */
    @SerialName("_note") val note: String? = null,
    val verbs: List<VerbTable>,
)

/** Une personne de la conjugaison, dans l'ordre des tableaux du professeur (« je » d'abord). */
enum class Person(val pronoun: String) {
    ANA("أَنَا"), NAHNU("نَحْنُ"), ANTA("أَنْتَ"), ANTI("أَنْتِ"), ANTUMA("أَنْتُمَا"), ANTUM("أَنْتُمْ"), ANTUNNA("أَنْتُنَّ"),
    HUWA("هُوَ"), HIYA("هِيَ"), HUMA("هُمَا"), HUMA_F("هُمَا"), HUM("هُمْ"), HUNNA("هُنَّ");

    /** Nom de la personne dans les clés de variantes (`past.huma_f`). */
    val key: String get() = name.lowercase()

    companion object {
        /** Les cinq personnes de l'impératif, dans l'ordre du tableau. */
        val IMPERATIVE: List<Person> = listOf(ANTA, ANTI, ANTUMA, ANTUM, ANTUNNA)
    }
}

enum class Tense(val key: String) { PAST("past"), PRESENT("present"), IMPERATIVE("imperative") }

/** Famille d'un verbe selon sa racine (tome 2, cours 26 à 31). */
@Serializable
enum class VerbFamily {
    @SerialName("salim") SALIM,
    @SerialName("mahmuz") MAHMUZ,
    @SerialName("mudaaf") MUDAAF,
    @SerialName("mithal") MITHAL,
    @SerialName("ajwaf") AJWAF,
    @SerialName("naqis") NAQIS,
    @SerialName("lafif_maqrun") LAFIF_MAQRUN,
    @SerialName("lafif_mafruq") LAFIF_MAFRUQ,
}

@Serializable
data class VerbTable(
    /** Élément `w:…` du verbe (le passé « il »), dans le premier chapitre où il est présenté. */
    val item: String,
    /** Chapitre de cet élément (`medine-t1.l08`) : le verbe n'apparaît qu'une fois ce chapitre atteint. */
    val chapter: String,
    /** Mesure : I à XI, Q (`فَعْلَلَ`), QII (`تَفَعْلَلَ`), QIV (`اِفْعَلَلَّ`). */
    val measure: String,
    val root: List<String>,
    val family: VerbFamily,
    /** 13 formes, dans l'ordre de [Person]. */
    val past: List<String>,
    val present: List<String>,
    /** 5 formes ([Person.IMPERATIVE]) ; absent pour un verbe sans impératif d'usage (`كَادَ`). */
    val imperative: List<String>? = null,
    /** Autres formes justes, par clé `temps.personne` (`imperative.anta` : `اُرْدُدْ` à côté de `رُدَّ`). */
    val variants: Map<String, List<String>> = emptyMap(),
    /** Mesure I : mauvaises réponses de l'exercice « Le présent du verbe » (`يَكْتِبُ`), relues ; vide : pas d'exercice. */
    val wrongPresents: List<String> = emptyList(),
) {
    fun form(tense: Tense, person: Person): String? = when (tense) {
        Tense.PAST -> past.getOrNull(person.ordinal)
        Tense.PRESENT -> present.getOrNull(person.ordinal)
        Tense.IMPERATIVE -> imperative?.getOrNull(Person.IMPERATIVE.indexOf(person).takeIf { it >= 0 } ?: -1)
    }

    fun variants(tense: Tense, person: Person): List<String> = variants["${tense.key}.${person.key}"].orEmpty()
}

object Conjugations {
    const val FILE = "conjugaison.json"
    const val FORMAT_VERSION = 1
    val MEASURES = setOf("I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "Q", "QII", "QIV")

    /** Lit `<cours>/conjugaison.json` ; null (sans erreur) si le cours n'en a pas. */
    fun load(source: ContentSource, courseDir: String, issues: MutableList<ContentIssue>): ConjugationFile? {
        val path = "$courseDir/$FILE"
        val text = source.read(path) ?: return null
        return try {
            ContentJson.decodeFromString<ConjugationFile>(text)
        } catch (e: SerializationException) {
            issues += ContentIssue(path, "JSON non conforme : ${e.message}")
            null
        } catch (e: IllegalArgumentException) {
            issues += ContentIssue(path, "JSON non conforme : ${e.message}")
            null
        }
    }

    /**
     * Les formes enregistrées (étape 4) : les trois tableaux de chaque verbe, dans la voix par défaut du cours. Les
     * variantes (« aussi … ») sont seulement écrites, jamais lues.
     */
    fun recorded(file: ConjugationFile, course: Course): Set<AudioNeed> =
        file.verbs.flatMap(::spoken).mapTo(linkedSetOf()) { AudioNeed(ArabicScript.nfc(it), course.file.defaultVoice) }

    /** Les formes d'un verbe que l'app peut lire à voix haute. */
    fun spoken(verb: VerbTable): List<String> = verb.past + verb.present + verb.imperative.orEmpty()

    /** Erreurs du fichier : verbes reliés au cours, tableaux complets et vocalisés. */
    fun validate(file: ConjugationFile, course: Course): List<ContentIssue> {
        val issues = mutableListOf<ContentIssue>()
        if (file.formatVersion != FORMAT_VERSION) issues += ContentIssue(FILE, "formatVersion ${file.formatVersion} inconnu")
        val seen = mutableSetOf<String>()
        val variantKeys = Tense.entries.flatMap { t -> Person.entries.map { "${t.key}.${it.key}" } }.toSet()
        for (v in file.verbs) {
            val where = "$FILE ${v.item}"
            fun err(msg: String) { issues += ContentIssue(where, msg) }
            if (!seen.add(v.item)) err("verbe en double")
            val item = course.item(v.item)
            if (item == null) {
                err("élément inconnu")
                continue
            }
            if (item.kind != ItemKind.WORD) err("l'élément n'est pas un mot")
            val chapter = course.chapterOfItem(v.item)
            if (chapter?.id != v.chapter) err("chapitre ${v.chapter} : l'élément est dans ${chapter?.id}")
            if (v.measure !in MEASURES) err("mesure inconnue : ${v.measure}")
            if (v.root.size !in 3..4 || v.root.any { it.length != 1 }) err("racine invalide : ${v.root}")
            if (v.past.size != Person.entries.size) err("passé : ${v.past.size} formes au lieu de 13")
            if (v.present.size != Person.entries.size) err("présent : ${v.present.size} formes au lieu de 13")
            if (v.imperative != null && v.imperative.size != Person.IMPERATIVE.size) err("impératif : ${v.imperative.size} formes au lieu de 5")
            if (v.past.size == Person.entries.size && canonical(v.past[Person.HUWA.ordinal]) != canonical(item.ar)) {
                err("le passé « il » (${v.past[Person.HUWA.ordinal]}) n'est pas le mot de l'élément (${item.ar})")
            }
            val forms = v.past + v.present + v.imperative.orEmpty() + v.variants.values.flatten()
            forms.filterNot(::isVocalizedForm).forEach { err("forme mal écrite ou sans voyelles : « $it »") }
            v.wrongPresents.filterNot(::isVocalizedForm).forEach { err("faux présent mal écrit : « $it »") }
            val rightPresents = (listOfNotNull(v.present.getOrNull(Person.HUWA.ordinal)) + v.variants(Tense.PRESENT, Person.HUWA)).map(::canonical)
            v.wrongPresents.filter { canonical(it) in rightPresents }.forEach { err("« $it » est un présent juste, pas une erreur") }
            if (v.wrongPresents.map(::canonical).toSet().size != v.wrongPresents.size) err("faux présents en double")
            v.variants.keys.filterNot { it in variantKeys }.forEach { err("clé de variante inconnue : $it") }
            if (v.imperative == null) v.variants.keys.filter { it.startsWith("imperative.") }.forEach { err("variante d'un impératif absent : $it") }
        }
        return issues
    }

    private const val SHADDA = '\u0651'
    private fun isMark(c: Char) = c in '\u064B'..'\u0652' || c == '\u0670'
    private fun isArabicLetter(c: Char) = c in '\u0621'..'\u064A'

    /** Une forme : des lettres arabes et leurs marques, au moins une voyelle, rien d'autre. */
    fun isVocalizedForm(s: String): Boolean =
        s.isNotEmpty() && isArabicLetter(s.first()) && s.all { isArabicLetter(it) || isMark(it) } && s.any { isMark(it) }

    /** Même mot écrit avec les marques dans un autre ordre (shadda avant ou après la voyelle) : même chaîne. */
    fun canonical(s: String): String {
        val out = StringBuilder()
        var marks = StringBuilder()
        fun flush() {
            val m = marks.toString()
            if (SHADDA in m) out.append(SHADDA)
            m.filter { it != SHADDA }.toList().sorted().forEach { out.append(it) }
            marks = StringBuilder()
        }
        for (c in s) {
            if (isMark(c)) marks.append(c) else { flush(); out.append(c) }
        }
        flush()
        return out.toString()
    }
}
