package io.github.leroyjg.arabe.reading

import io.github.leroyjg.arabe.arabic.ArabicScript
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/*
 * Le cours « L'alphabet arabe » (docs/alphabet.md) : un monde à part, pour qui ne connaît aucune lettre. On n'y apprend que des
 * lettres, des signes et des sons ; ni grammaire ni vocabulaire. Le contenu est dans `assets/content/lire/`, écrit par
 * `tools/lire/` ; rien n'est écrit dans le code.
 */

/** Une lettre (ou une des quatre formes à part : la hamza, `ة`, `ى`, `لا`). */
@Serializable
data class Letter(
    val id: String,
    val ar: String,
    /** Son nom en lettres latines, écrit pour un Français (« djîm »). */
    val name: String,
    /** Comment une phrase la nomme (« la lettre djîm », « la hamza »). */
    val called: String,
    /** Son nom en phonétique, sans les crochets (« dʒiːm »). */
    val ipa: String,
    /** Sa place dans l'alphabet, de 1 à 28 ; nulle pour les quatre formes à part. */
    val rank: Int? = null,
    /** Une forme à part : ce qu'elle est, puisqu'elle n'est pas une des 28 lettres. */
    val aside: String? = null,
    /** Ce qui la distingue d'une lettre de même nom à l'oreille (« le souffle »). */
    val hint: String? = null,
    /** Le son qu'elle fait, comparé au français quand c'est possible. */
    val sound: String,
    /** Le geste à faire, pour un son que le français n'a pas. */
    val gesture: String? = null,
    /** Clé du schéma de la bouche ([Mouth.letters]). */
    val mouth: String? = null,
    val forms: List<LetterForm>,
    /** Les syllabes qui font entendre son son. */
    val syllables: List<String>,
    /** La voyelle longue qu'elle est aussi, dite seule (« ouou » pour `و`, « iii » pour `ي`). */
    val vowel: String? = null,
    /** Mots courts qui commencent par elle (bouton « Dans un mot »). */
    val words: List<String> = emptyList(),
    /** Lettres au son proche, de la plus proche à la plus lointaine. */
    val near: List<String> = emptyList(),
    /** Lettres au dessin proche. */
    val look: List<String> = emptyList(),
    /** Vrai si la voix doit toujours dire son nom : le son seul ne suffit pas à la reconnaître (`ا`, `ة`, `ى`, `لا`). */
    val keepsName: Boolean = false,
) {
    /** Seule, elle n'a aucun son à elle (`ا`, `ة`, `ى`) : c'est son nom qu'on demande. */
    val askedByName: Boolean get() = keepsName && ar.length == 1

    /** Le son de son nom (« djîm ») dans [ReadingCourse.sounds]. */
    val nameSound: String get() = NAME + ar

    /**
     * Ce qu'on fait entendre pour [form], à la suite : son propre son si elle en a un (`إ` se dit toujours « i »), sinon une syllabe de la lettre ; puis la voyelle longue
     * qu'elle est aussi. Jamais la consonne d'à côté : l'élève la prendrait pour le son de la lettre (« na » pour `ا`).
     */
    fun soundsOf(form: LetterForm? = null, turn: Int = 0): List<String> = listOfNotNull(form?.sound ?: syllables[turn.mod(syllables.size)], vowel)

    companion object {
        const val NAME = "nom:"
    }
}

/** Une forme d'une lettre : seule, au début, au milieu, à la fin d'un mot, ou portée par une autre. */
@Serializable
data class LetterForm(
    val id: String,
    /** Ce qu'on affiche : la lettre et, s'il le faut, le trait qui l'attache. */
    val show: String,
    /** Où l'on trouve cette forme (« au début d'un mot »). */
    val place: String,
    /** Un vrai mot qui la contient ; clé de [WordShape]. */
    val word: String? = null,
    /** Clé de son dessin et de son tracé ([LetterShape]). */
    val trace: String,
    /** Son propre son, si toutes les syllabes de la lettre ne lui vont pas (les places de la hamza). */
    val sound: String? = null,
)

/** Un signe : une voyelle, le sukūn, la shadda, le tanwin… */
@Serializable
data class Sign(
    val id: String,
    /** Ce qu'il fait dire (« a »). */
    val name: String,
    /** Le son qu'il ajoute, en phonétique ; nul s'il n'en ajoute aucun. */
    val ipa: String? = null,
    /** Son nom arabe, celui qu'on emploie partout : en lettres latines (« la fatha »), en phonétique, comme il s'écrit, et les sons qui le disent. */
    val arabicName: String? = null,
    val arabicIpa: String? = null,
    val script: String? = null,
    val nameSounds: List<String> = emptyList(),
    /** L'explication montrée au dos de la carte. */
    val says: String,
    /** Des exemples, tous différents : on apprend le signe, pas l'image d'une carte. */
    val samples: List<SignSample>,
    /** Vrai si on peut l'interroger à l'oreille. */
    val ear: Boolean = true,
) {
    /** Ce qu'il fait dire, sans aucune lettre, quand la voix sait le dire seul (« a », « aaa ») ; sinon son premier exemple (« boun »). */
    val sound: String get() = (samples.firstOrNull { it.ar.startsWith(ArabicScript.CIRCLE) } ?: samples.first()).ar
}

/** Un signe posé sur une lettre ou dans un mot court. */
@Serializable
data class SignSample(
    val ar: String,
    /** Des écritures voisines, jamais la bonne (sens « entendre → retrouver »). */
    val others: List<String> = emptyList(),
)

@Serializable
data class LettersFile(val letters: List<Letter>, val signs: List<Sign>)

@Serializable
data class ReadingChapter(
    val id: String,
    val number: Int,
    val title: String,
    /** Ce qu'on saura faire à la fin du chapitre, en une phrase courte. */
    val goal: String,
    val lessons: List<ReadingLesson>,
)

/** Une leçon de quatre à cinq minutes. */
@Serializable
data class ReadingLesson(
    val id: String,
    val title: String,
    /** Ce qu'on voit sur le chemin : une lettre, un signe, ou rien (lecture, oreille, bilan). */
    val badge: String? = null,
    val kind: LessonKind,
    /** Lettres et signes montrés pour la première fois ici (ids). */
    val introduces: List<String> = emptyList(),
    /** Cartes qui entrent dans Réviser à la fin de la leçon ([ReadingDeck]). */
    val cards: List<String> = emptyList(),
    val screens: List<ReadingScreen> = emptyList(),
    /** Une manche de 60 secondes ([LessonKind.SPEED]) : ses questions, à la place des écrans. */
    val round: SpeedRound? = null,
)

@Serializable
enum class LessonKind {
    @SerialName("letter") LETTER,
    @SerialName("sign") SIGN,
    @SerialName("ear") EAR,
    @SerialName("read") READ,
    @SerialName("review") REVIEW,

    /** Une manche de 60 secondes. */
    @SerialName("speed") SPEED,
}

/** Une manche : soixante secondes, vingt questions d'un seul jeu. À chaque partie, l'app en change l'ordre et les réponses ([SpeedSession]). */
@Serializable
data class SpeedRound(val game: SpeedGame, val questions: List<SpeedQuestion>, val legend: SpeedLegend? = null)

/** Un jeu, et combien de bonnes réponses sur vingt valident sa manche (choix de l'utilisateur, 1er janvier) : écouter prend plus de temps que lire. */
@Serializable
enum class SpeedGame(val toPass: Int) {
    /** On entend une lettre, on touche celle qui l'écrit. */
    @SerialName("letter") LETTER(8),

    /** On voit une lettre, on touche son son. */
    @SerialName("sound") SOUND(12),

    /** On entend une syllabe ou un mot court, on touche son écriture parmi des voisines. */
    @SerialName("word") WORD(8),
}

/** Une question : la bonne réponse, et au moins trois autres, de la plus trompeuse à la moins trompeuse. */
@Serializable
data class SpeedQuestion(val id: String, val right: SpeedAnswer, val others: List<SpeedAnswer>)

/** Ce qui s'écrit ([ar]), se fait entendre ([sound]), et comment un Français écrirait ce son ([latin], et sa phonétique [ipa]). */
@Serializable
data class SpeedAnswer(val ar: String? = null, val sound: String? = null, val latin: String? = null, val ipa: String? = null)

/** Des signes nouveaux dans les lettres latines (le point dessous), expliqués une fois, avant de jouer. */
@Serializable
data class SpeedLegend(val text: String? = null, val tiles: List<SpeedTile>)

@Serializable
data class SpeedTile(val sound: String, val latin: String, val ipa: String, val caption: String? = null)

/** Un écran d'une leçon. [Exercise] : on y répond ; les autres montrent. */
@Serializable
sealed interface ReadingScreen {
    val id: String
}

/** Un écran où l'on répond ; raté, il revient à la fin de la leçon. */
sealed interface ReadingExercise : ReadingScreen

/** Vrai si cet écran est noté : une question, une lettre tracée de mémoire, un mot écrit au doigt. Écrire cinq fois n'est que de l'entraînement. */
val ReadingScreen.graded: Boolean get() = this is ReadingExercise || this is WordScreen || (this is TraceScreen && memory)

/** Une explication, une idée à la fois. */
@Serializable
@SerialName("note")
data class NoteScreen(
    override val id: String,
    val title: String,
    val blocks: List<NoteBlock>,
) : ReadingScreen

/** Un paragraphe, un exemple à toucher, une comparaison ou un dessin. */
@Serializable
sealed interface NoteBlock

@Serializable
@SerialName("text")
data class TextBlock(val text: String) : NoteBlock

/** De l'arabe à écouter, avec ce qu'il faut y voir. */
@Serializable
@SerialName("show")
data class ShowBlock(val items: List<ShowItem>) : NoteBlock

@Serializable
data class ShowItem(
    val ar: String,
    val label: String? = null,
    /** Comment ça se lit, en phonétique : toujours là quand la légende le dit en lettres latines. */
    val ipa: String? = null,
    val sound: String? = null,
)

/** Un dessin fait dans le code : le sens de lecture, des lettres qui s'attachent… */
@Serializable
@SerialName("figure")
data class FigureBlock(val name: String, val ar: String? = null) : NoteBlock

/** La fiche d'une lettre : son dessin, son nom, son son. */
@Serializable
@SerialName("letter")
data class LetterScreen(override val id: String, val letter: String, val syllables: List<String>, val text: String? = null) : ReadingScreen

/** La bouche en coupe : une lettre, ou deux à comparer. */
@Serializable
@SerialName("mouth")
data class MouthScreen(
    override val id: String,
    val title: String,
    val letters: List<String>,
    /** Ce que fait la bouche pour chacune de ces lettres, dans le même ordre. */
    val steps: List<String>,
    /** À faire soi-même, sur son propre corps. */
    val tryIt: String? = null,
    val sounds: List<String> = emptyList(),
) : ReadingScreen

/** Les formes d'une lettre, chacune dans un vrai mot. */
@Serializable
@SerialName("forms")
data class FormsScreen(override val id: String, val letter: String, val forms: List<String>, val text: String? = null) : ReadingScreen

/** Tracer au doigt. [memory] : sans modèle ; l'app vérifie le dessin ([Handwriting]), et une forme ratée revient à la fin de la leçon. */
@Serializable
@SerialName("trace")
data class TraceScreen(override val id: String, val letter: String, val forms: List<String>, val memory: Boolean = false) : ReadingScreen

/** Écrire la même forme plusieurs fois de suite : le modèle, sous les yeux au début, s'efface peu à peu. De l'entraînement : rien n'est vérifié. */
@Serializable
@SerialName("write")
data class WriteScreen(override val id: String, val letter: String, val form: String, val times: Int) : ReadingScreen

/**
 * Écrire au doigt un mot entier qu'on entend : à l'élève de choisir la forme de chaque lettre, et de l'attacher ou non. L'app ne vérifie pas un mot :
 * il compare avec le modèle, et dit s'il l'a bien écrit.
 */
@Serializable
@SerialName("word")
data class WordScreen(override val id: String, val word: String, val fr: String? = null) : ReadingScreen

/** Lire à voix haute, puis toucher pour vérifier. */
@Serializable
@SerialName("read")
data class ReadScreen(override val id: String, val items: List<ReadItem>) : ReadingScreen

@Serializable
data class ReadItem(
    val ar: String,
    val sound: String? = null,
    /** Le sens et l'image, montrés après la lecture : une récompense, jamais demandés. */
    val fr: String? = null,
    val icon: String? = null,
)

/** Toucher toutes les cases qui portent la lettre (ou le signe) demandée. */
@Serializable
@SerialName("find")
data class FindScreen(
    override val id: String,
    val ask: String,
    /** La lettre à trouver : on l'entend, sans la voir, sinon la question donnerait la réponse. */
    val letter: String? = null,
    /** Vrai si son nom est aussi écrit : une aide des tout premiers chapitres. */
    val named: Boolean = false,
    val cells: List<String>,
    val hits: List<Int>,
) : ReadingExercise

/** Écouter, puis choisir ce qui est écrit. */
@Serializable
@SerialName("listen")
data class ListenScreen(override val id: String, val sound: String, val choices: List<String>, val explain: String? = null) : ReadingExercise {
    /** La bonne réponse est toujours la première ; l'app mélange. */
    val answer: String get() = choices.first()
}

/** Voir, puis choisir le son. */
@Serializable
@SerialName("see")
data class SeeScreen(override val id: String, val ar: String, val sounds: List<String>, val explain: String? = null) : ReadingExercise {
    val answer: String get() = sounds.first()
}

/** Deux sons : pareils ou différents ? */
@Serializable
@SerialName("same")
data class SameScreen(override val id: String, val first: String, val second: String, val explain: String? = null) : ReadingExercise {
    val same: Boolean get() = first == second
}

/** Écrire un mot entendu avec des lettres séparées, qui s'attachent toutes seules. */
@Serializable
@SerialName("build")
data class BuildScreen(
    override val id: String,
    val word: String,
    val parts: List<String>,
    val extra: List<String> = emptyList(),
    val fr: String? = null,
) : ReadingExercise

/** Relier deux à deux. */
@Serializable
@SerialName("match")
data class MatchScreen(override val id: String, val ask: String, val pairs: List<MatchPair>) : ReadingExercise

@Serializable
data class MatchPair(val left: String, val leftIpa: String? = null, val right: String, val rightIpa: String? = null)

/** Une question à choix ; la bonne réponse est la première, l'app mélange. */
@Serializable
@SerialName("ask")
data class AskScreen(
    override val id: String,
    val ask: String,
    val ar: String? = null,
    val sound: String? = null,
    /** La lettre dont on parle : on l'entend, et elle n'apparaît qu'une fois la réponse donnée. */
    val letter: String? = null,
    val choices: List<String>,
    /** La phonétique de chaque choix, dans le même ordre ; vide pour un choix qui n'est pas une lecture. */
    val ipa: List<String> = emptyList(),
    /** Les choix sont en arabe. */
    val arabic: Boolean = false,
    val explain: String? = null,
) : ReadingExercise {
    val answer: String get() = choices.first()

    fun ipaOf(choice: String): String? = ipa.getOrNull(choices.indexOf(choice))?.ifEmpty { null }
}

/** Remettre dans l'ordre (l'alphabet). */
@Serializable
@SerialName("order")
data class OrderScreen(override val id: String, val ask: String, val items: List<String>) : ReadingExercise
