package io.github.leroyjg.arabe.content

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Modèles des fichiers JSON décrits dans docs/content-format.md.
// Tout champ inconnu fait échouer la lecture : une faute de frappe n'est jamais ignorée.

const val SUPPORTED_FORMAT_VERSION = 1

@Serializable
data class CourseFile(
    val formatVersion: Int,
    val id: String,
    val title: String,
    val voices: Map<String, Voice>,
    val defaultVoice: String,
    val levels: List<String>,
)

@Serializable
data class Voice(val provider: String, val name: String, val rate: String)

@Serializable
data class LevelFile(
    val id: String,
    val title: String,
    val description: String? = null,
    val source: String? = null,
    val chapters: List<String>,
    /** Cours bonus (hors des tomes de Médine) : son examen final « valide le cours », pas « le tome ». */
    val bonus: Boolean = false,
)

@Serializable
data class ChapterFile(
    val id: String,
    val number: Int,
    val title: BiText,
    /** Libellé affiché à la place de « Chapitre N » (ex. « Révision 1 ») ; le numéro n'est alors pas contrôlé. */
    val label: String? = null,
    /** Une phrase qui dit à quoi sert le chapitre (fenêtre de présentation d'une leçon) ; obligatoire. */
    val summary: String? = null,
    val description: String? = null,
    val source: String? = null,
    /** Palier d'immersion en arabe des consignes (0 à 4, 0 = tout en français) ; voir [Immersion]. */
    val immersion: Int = 0,
    val sections: List<Section>,
)

@Serializable
data class BiText(val ar: String, val fr: String)

@Serializable
data class Section(
    val title: String,
    /** Le titre en arabe (immersion progressive) : affiché au-dessus du titre français. */
    val titleAr: String? = null,
    val activities: List<String>,
)

@Serializable
enum class ItemKind {
    @SerialName("word") WORD,
    @SerialName("phrase") PHRASE,
}

@Serializable
enum class Gender {
    @SerialName("m") MASCULINE,
    @SerialName("f") FEMININE,
}

@Serializable
data class Item(
    val id: String,
    val kind: ItemKind,
    val ar: String,
    val fr: String,
    val translit: String? = null,
    val plural: String? = null,
    /** Synonymes arabes (`مُرَادِف` du professeur), affichés sur la carte aux paliers 6 et 7 (voir [Immersion]). */
    val synonyms: List<String> = emptyList(),
    /** Contraires arabes (`ضِدّ` du professeur), affichés comme les synonymes. */
    val antonyms: List<String> = emptyList(),
    /**
     * Ids des mots voisins (`w:tabib` pour دُكْتُورٌ) : l'un pourrait passer pour l'autre, donc jamais dans les choix d'une
     * même question ; mais ils ne se valent pas : ni affichés comme synonymes, ni acceptés l'un pour l'autre.
     */
    val near: List<String> = emptyList(),
    val icon: String? = null,
    /**
     * L'image montre-t-elle exactement ce que dit le mot (un cheval pour « un cheval ») ? Faux quand elle l'évoque
     * seulement (un cheval pour « il a henni ») : elle illustre alors sa carte, mais l'app ne demande jamais « Qu'est-ce
     * que c'est ? » avec elle.
     */
    val iconExact: Boolean = true,
    val gender: Gender? = null,
    val note: String? = null,
    val example: BiText? = null,
    val voice: String? = null,
    val tts: String? = null,
    val audioFile: String? = null,
    val review: Boolean = true,
)

@Serializable
enum class ActivityType {
    @SerialName("vocabulary") VOCABULARY,
    @SerialName("grammar") GRAMMAR,

    /**
     * Exercices : une leçon qui fait pratiquer, sans règle nouvelle (les exercices du livre du professeur, ou
     * l'entraînement d'une règle déjà vue). Étiquette à part dans le parcours (demande de l'utilisateur, 16 décembre,
     * pour alterner les sortes de leçons) ; pour Réviser et les badges, elle compte comme une leçon de grammaire.
     */
    @SerialName("practice") PRACTICE,
    @SerialName("dialogue") DIALOGUE,
    @SerialName("review") REVIEW,
    @SerialName("quiz") QUIZ,

    /** Quiz noté du professeur : une seule tentative par question, note sur 20, réussi à 12/20. */
    @SerialName("test") TEST,

    /** Examen final d'un tome : comme un quiz noté, et sa réussite valide le tome. */
    @SerialName("exam") EXAM,

    /** Compréhension orale : un document à écouter sans le texte, des questions, puis la transcription. */
    @SerialName("listening") LISTENING,
}

/** Quiz noté ou examen : voyelles toujours visibles, pas de reprise des erreurs, note sur 20. */
val ActivityType.isGraded: Boolean get() = this == ActivityType.TEST || this == ActivityType.EXAM

@Serializable
data class ActivityFile(
    val id: String,
    val type: ActivityType,
    val title: String,
    /** Image de la leçon dans le parcours (nom d'icône) ; sinon le symbole de son type. */
    val icon: String? = null,
    /** Mot arabe qui illustre la leçon dans le parcours, quand celui que l'app choisit seule ne convient pas ([LessonArt]). */
    val word: String? = null,
    /**
     * Les voyelles restent affichées dans toute l'activité, même si l'élève a choisi de les masquer : la leçon porte
     * sur elles (morphologie : `فَعِلَ` / `فَعُلَ`). Voir aussi [needsHarakat] (décision écran par écran).
     */
    val keepHarakat: Boolean = false,
    val screens: List<Screen>,
)

/** Support affiché au-dessus d'une question : exactement un des quatre champs. */
@Serializable
data class ScreenContext(
    val icon: String? = null,
    val item: String? = null,
    val dialogue: String? = null,
    /** Écoute ([ListeningScreen]) de la même activité : un lecteur permet de la réécouter, sans le texte. */
    val listening: String? = null,
)

/** Texte soit français, soit arabe (exactement un des deux). */
@Serializable
data class Txt(val fr: String? = null, val ar: String? = null)

@Serializable
sealed interface Screen {
    val id: String
}

/** Écran qui attend une réponse (tous sauf présentation, astuce et dialogue). */
sealed interface Exercise : Screen {
    val instruction: String?

    /**
     * La consigne en arabe (immersion progressive, voir [Immersion]) ; elle s'ajoute à [instruction], qui reste
     * la version française et sert d'aide (bouton « FR »). Sans [instruction], elle est refusée.
     */
    val instructionAr: String?
    val context: ScreenContext?
    val explain: String?
}

@Serializable
@SerialName("present")
data class PresentScreen(override val id: String, val item: String) : Screen

@Serializable
@SerialName("tip")
data class TipScreen(
    override val id: String,
    val title: String,
    val blocks: List<Block>,
    /** Faux : une présentation, pas une règle ; l'astuce reste dans sa leçon et ne revient jamais comme rappel dans Réviser. */
    val review: Boolean = true,
) : Screen

@Serializable
enum class McqMode {
    @SerialName("ar-fr") AR_FR,
    @SerialName("fr-ar") FR_AR,
    @SerialName("audio-ar") AUDIO_AR,
    @SerialName("icon-ar") ICON_AR,
}

@Serializable
@SerialName("mcq")
data class McqScreen(
    override val id: String,
    val mode: McqMode,
    val item: String,
    val distractors: List<String>? = null,
    override val instruction: String? = null,
    override val instructionAr: String? = null,
    override val context: ScreenContext? = null,
    override val explain: String? = null,
) : Exercise

@Serializable
enum class MatchMode {
    @SerialName("ar-fr") AR_FR,
    @SerialName("audio-ar") AUDIO_AR,
    @SerialName("sing-plur") SING_PLUR,
}

@Serializable
@SerialName("match")
data class MatchScreen(
    override val id: String,
    val mode: MatchMode,
    val items: List<String>,
    override val instruction: String? = null,
    override val instructionAr: String? = null,
    override val context: ScreenContext? = null,
    override val explain: String? = null,
) : Exercise

@Serializable
data class Gap(val answers: List<String>)

@Serializable
@SerialName("fill_gap")
data class FillGapScreen(
    override val id: String,
    val sentence: String,
    val fr: String,
    val gaps: List<Gap>,
    val options: List<String>,
    override val instruction: String? = null,
    override val instructionAr: String? = null,
    override val context: ScreenContext? = null,
    override val explain: String? = null,
) : Exercise

@Serializable
@SerialName("order")
data class OrderScreen(
    override val id: String,
    val fr: String,
    val answers: List<List<String>>,
    val punctuation: String? = null,
    val distractors: List<String>? = null,
    override val instruction: String? = null,
    override val instructionAr: String? = null,
    override val context: ScreenContext? = null,
    override val explain: String? = null,
) : Exercise

@Serializable
enum class TypingAsk {
    @SerialName("fr") FR,
    @SerialName("audio") AUDIO,
    @SerialName("question") QUESTION,

    /** Phrase arabe à trou (`sentence`, un seul `{0}`) : l'élève écrit ce qui manque (mot, fin de mot, verbe…). */
    @SerialName("gap") GAP,
}

@Serializable
@SerialName("typing")
data class TypingScreen(
    override val id: String,
    val ask: TypingAsk,
    val item: String? = null,
    val answers: List<String>? = null,
    val fr: String? = null,
    val question: String? = null,
    /** Avec `ask: gap` : la phrase arabe, où `{0}` marque ce que l'élève doit écrire. */
    val sentence: String? = null,
    /** Voyelles obligatoires : la réponse n'est juste que si ses harakat sont toutes là et justes. */
    val harakat: Boolean = false,
    /** Aide affichée sous la question (français, balisage `{ar|…}` permis). */
    val hint: String? = null,
    override val instruction: String? = null,
    override val instructionAr: String? = null,
    override val context: ScreenContext? = null,
    override val explain: String? = null,
) : Exercise {
    /** La phrase complète, le trou rempli par [answer] (écrans `gap`). */
    fun filled(answer: String): String = sentence?.replace("{0}", answer) ?: answer
}

/**
 * Une case d'un tableau à remplir : soit un mot déjà écrit ([given]), soit un mot à écrire ([answers] : toutes les
 * réponses justes, la première est celle qu'on montre à la correction). Exactement un des deux.
 */
@Serializable
data class TableCell(
    val given: String? = null,
    val answers: List<String>? = null,
)

/** Une ligne d'un tableau à remplir : une case par colonne, et la traduction éventuelle de la ligne. */
@Serializable
data class TableRow(
    val cells: List<TableCell>,
    /** Sens de la ligne (français, balisage `{ar|…}` permis), affiché sous le tableau à la correction. */
    val fr: String? = null,
)

/**
 * Tableau à remplir (cours de sarf) : des lignes (un verbe ou un nom par ligne) et des colonnes (le passé, le présent,
 * l'impératif, le nom d'action, la mesure…). Certaines cases sont données, les autres sont à écrire avec le clavier
 * arabe. L'écran est juste seulement si **toutes** les cases à écrire sont justes ; la correction montre case par case.
 */
@Serializable
@SerialName("fill_table")
data class FillTableScreen(
    override val id: String,
    /** En-têtes des colonnes (arabe vocalisé), la première colonne s'affichant à droite comme sur la feuille du professeur. */
    val columns: List<String>,
    val rows: List<TableRow>,
    /** Voyelles obligatoires dans chaque case à écrire (comme pour `typing`). */
    val harakat: Boolean = false,
    /** Aide affichée sous le tableau (français, balisage `{ar|…}` permis). */
    val hint: String? = null,
    override val instruction: String? = null,
    override val instructionAr: String? = null,
    override val context: ScreenContext? = null,
    override val explain: String? = null,
) : Exercise {
    /** Nombre de cases à écrire. */
    val writableCount: Int get() = rows.sumOf { r -> r.cells.count { it.answers != null } }
}

/**
 * Une pastille de l'écran d'analyse : le mot arabe vocalisé (fonction, cas, marque, cause…) et, en petit dessous, son
 * français (facultatif, mais alors donné à toutes les pastilles de l'étape).
 */
@Serializable
data class AnalysisChip(val ar: String, val fr: String? = null)

/**
 * Une étape de l'analyse d'un mot : une question ([ask], arabe vocalisé, français facultatif) et des pastilles
 * ([choices], 2 à 5, une seule juste : [answer]). [lead] est le bout de formule qui précède la réponse dans la formule
 * du professeur (`وَعَلَامَةُ رَفْعِهِ` avant la marque).
 */
@Serializable
data class AnalysisStep(
    val ask: AnalysisChip,
    val choices: List<AnalysisChip>,
    val answer: Int,
    val lead: String? = null,
)

/**
 * Un mot à analyser : son indice dans [AnalysisScreen.words], ses [steps] (dans l'ordre de la formule) et la
 * traduction française de la formule complète ([fr], montrée sur le bouton « Traduire »).
 */
@Serializable
data class AnalysisTarget(
    val word: Int,
    val steps: List<AnalysisStep>,
    val fr: String,
)

/**
 * Analyse d'une phrase (`إِعْرَابٌ`, cours Al-Ajroumiya) : la phrase s'affiche mot par mot et l'élève analyse 1 à 4 de
 * ses mots, étape par étape (fonction, cas, marque, apparente ou sous-entendue, cause), en touchant des pastilles. Chaque
 * étape se corrige aussitôt (une seule tentative) et la formule du professeur se construit sous la phrase :
 * `مُوسَى : فَاعِلٌ مَرْفُوعٌ وَعَلَامَةُ رَفْعِهِ الضَّمَّةُ الْمُقَدَّرَةُ …`.
 */
@Serializable
@SerialName("analysis")
data class AnalysisScreen(
    override val id: String,
    /** Les mots de la phrase (arabe vocalisé), dans l'ordre de lecture. */
    val words: List<String>,
    /** Traduction française de la phrase. */
    val fr: String,
    val targets: List<AnalysisTarget>,
    /** Pastilles mélangées à chaque passage (vrai par défaut) ; faux pour garder l'ordre écrit (les quatre cas, par exemple). */
    val shuffle: Boolean = true,
    override val instruction: String? = null,
    override val instructionAr: String? = null,
    override val context: ScreenContext? = null,
    override val explain: String? = null,
) : Exercise {
    /** La phrase entière. */
    val sentence: String get() = words.joinToString(" ")

    /** Nombre d'étapes de tous les mots. */
    val stepCount: Int get() = targets.sumOf { it.steps.size }

    /** La formule d'un mot (la bonne), dans la forme du professeur : `mot : fonction cas وَعَلَامَةُ … marque…`. */
    fun formula(target: AnalysisTarget): String = formula(target, target.steps.size)

    /** Le début de la formule d'un mot : seulement les [done] premières étapes (celles déjà répondues). */
    fun formula(target: AnalysisTarget, done: Int): String =
        (listOf("${words.getOrElse(target.word) { "" }} :") + target.steps.take(done).flatMap { s -> listOfNotNull(s.lead, s.choices.getOrNull(s.answer)?.ar) })
            .joinToString(" ")
}

@Serializable
data class Statement(val fr: String, val ar: String? = null)

@Serializable
@SerialName("true_false")
data class TrueFalseScreen(
    override val id: String,
    val statement: Statement,
    val answer: Boolean,
    override val instruction: String? = null,
    override val instructionAr: String? = null,
    override val context: ScreenContext? = null,
    override val explain: String? = null,
) : Exercise

@Serializable
@SerialName("question")
data class QuestionScreen(
    override val id: String,
    val prompt: Txt,
    val choices: List<Txt>,
    val answer: Int,
    val shuffle: Boolean = true,
    /** Poids de la question dans un quiz noté (ignoré ailleurs). */
    val points: Int = 1,
    /** Traduction française de l'énoncé quand il est en arabe ; s'ouvre sur un appui (bouton « FR »). */
    val hint: String? = null,
    /** Énoncé arabe à écouter, pas affiché (entraînement de conjugaison seulement, docs/conjugaison.md § 4). */
    val listen: Boolean = false,
    override val instruction: String? = null,
    override val instructionAr: String? = null,
    override val context: ScreenContext? = null,
    override val explain: String? = null,
) : Exercise

/** Question « coche toutes les bonnes réponses » : juste seulement si la sélection est exactement [answers]. */
@Serializable
@SerialName("multi")
data class MultiScreen(
    override val id: String,
    val prompt: Txt,
    val choices: List<Txt>,
    val answers: List<Int>,
    val shuffle: Boolean = true,
    val points: Int = 1,
    /** Traduction française de l'énoncé quand il est en arabe ; s'ouvre sur un appui (bouton « FR »). */
    val hint: String? = null,
    override val instruction: String? = null,
    override val instructionAr: String? = null,
    override val context: ScreenContext? = null,
    override val explain: String? = null,
) : Exercise

/** Carte à ranger : exactement un des trois champs, et l'indice de sa catégorie. */
@Serializable
data class SortCard(
    val category: Int,
    val item: String? = null,
    val ar: String? = null,
    val fr: String? = null,
)

/** Ranger des cartes dans 2 ou 3 catégories (lunaire / solaire, chose / personne…). */
@Serializable
@SerialName("sort")
data class SortScreen(
    override val id: String,
    val categories: List<Txt>,
    val cards: List<SortCard>,
    override val instruction: String? = null,
    override val instructionAr: String? = null,
    override val context: ScreenContext? = null,
    override val explain: String? = null,
) : Exercise

/** Toucher, dans une phrase arabe, le ou les mots qui répondent à la consigne. */
@Serializable
@SerialName("spot")
data class SpotScreen(
    override val id: String,
    override val instruction: String,
    override val instructionAr: String? = null,
    val words: List<String>,
    val answers: List<Int>,
    val fr: String? = null,
    /** Une étiquette par mot : l'écran devient un tableau, une ligne par mot (entraînement de conjugaison seulement). */
    val labels: List<String>? = null,
    override val context: ScreenContext? = null,
    override val explain: String? = null,
) : Exercise

/** Écrire un mot en touchant ses lettres dans l'ordre (lettres sans harakat). */
@Serializable
@SerialName("build")
data class BuildScreen(
    override val id: String,
    val item: String,
    val extra: List<String> = emptyList(),
    /** Morceaux vocalisés du mot (début, radical, fin) au lieu de ses lettres (entraînement de conjugaison seulement). */
    val parts: List<String>? = null,
    override val instruction: String? = null,
    override val instructionAr: String? = null,
    override val context: ScreenContext? = null,
    override val explain: String? = null,
) : Exercise

@Serializable
enum class MemoryMode {
    @SerialName("ar-fr") AR_FR,
    @SerialName("icon-ar") ICON_AR,
}

/** Jeu de mémoire : retourner les cartes deux par deux pour retrouver les paires. */
@Serializable
@SerialName("memory")
data class MemoryScreen(
    override val id: String,
    val mode: MemoryMode,
    val items: List<String>,
    override val instruction: String? = null,
    override val instructionAr: String? = null,
    override val context: ScreenContext? = null,
    override val explain: String? = null,
) : Exercise

@Serializable
data class Speaker(val name: String, val voice: String)

/**
 * Une réplique. [fr] est sa traduction entière (affichée au tome 1 seulement, case « Traduction ») ; [glosses] sont
 * ses mots cliquables (docs/dialogues.md § 5).
 */
@Serializable
data class DialogueLine(
    val speaker: String,
    val ar: String,
    val fr: String,
    val glosses: List<Gloss> = emptyList(),
) {
    /** Les mots de la réplique, tels qu'affichés (coupés aux espaces, ponctuation comprise). */
    val words: List<String> get() = ar.split(' ')
}

/**
 * Un mot cliquable d'une réplique : le mot n° [w] (à partir de 0) de [DialogueLine.words]. [fr] est son sens dans la
 * phrase ; [tags] son analyse en codes (`GlossTag`, par exemple `n m acc` ou `v passe 1 sg`) ; [note] une précision
 * facultative (forme de base, pluriel…).
 */
@Serializable
data class Gloss(val w: Int, val fr: String, val tags: String, val note: String? = null)

@Serializable
@SerialName("dialogue")
data class DialogueScreen(
    override val id: String,
    val title: String,
    val intro: String? = null,
    val speakers: Map<String, Speaker>,
    val lines: List<DialogueLine>,
    /**
     * Faux : pas de case « Traduction » (à partir du tome 2, une fois les mots cliquables écrits : on comprend par
     * les mots, pas par la traduction entière ; décision de l'utilisateur du 15 décembre, docs/dialogues.md).
     */
    val translation: Boolean = true,
) : Screen

/** Le genre d'un document sonore : il donne l'emoji et le libellé de l'écran d'écoute. */
@Serializable
enum class ListeningFormat {
    @SerialName("voice_message") VOICE_MESSAGE,
    @SerialName("phone_call") PHONE_CALL,
    @SerialName("conversation") CONVERSATION,
    @SerialName("podcast") PODCAST,
    @SerialName("radio") RADIO,
    @SerialName("announcement") ANNOUNCEMENT,
    @SerialName("guided_tour") GUIDED_TOUR,
}

/**
 * Document sonore d'une compréhension orale (docs/comprehension-orale.md) : il s'écoute **sans le texte** ;
 * [intro] situe l'écoute sans rien dire de son contenu. Le texte n'apparaît qu'à la fin, sur la [TranscriptScreen].
 */
@Serializable
@SerialName("listening")
data class ListeningScreen(
    override val id: String,
    val format: ListeningFormat,
    val title: String,
    val intro: String,
    val speakers: Map<String, Speaker>,
    val lines: List<DialogueLine>,
) : Screen

/** Fin d'une compréhension orale : le texte de l'écoute [listening], sa traduction et ses mots nouveaux. */
@Serializable
@SerialName("transcript")
data class TranscriptScreen(
    override val id: String,
    val listening: String,
    /** Les mots de l'écoute pas encore enseignés à ce point du parcours (6 au plus). */
    val glossary: List<BiText> = emptyList(),
) : Screen

@Serializable
sealed interface Block

@Serializable
@SerialName("paragraph")
data class ParagraphBlock(val text: String) : Block

@Serializable
@SerialName("example")
data class ExampleBlock(val ar: String, val fr: String) : Block

@Serializable
@SerialName("table")
data class TableBlock(val header: List<String>, val rows: List<List<String>>) : Block

@Serializable
enum class NoteTone {
    /** Encadré neutre (par défaut). */
    @SerialName("info") INFO,

    /** « Attention » : piège, exception, confusion fréquente. */
    @SerialName("warning") WARNING,

    /** « Pour retenir » : moyen mnémotechnique, résumé. */
    @SerialName("memo") MEMO,

    /** « Le savais-tu ? » : culture, sens d'un mot, curiosité (toujours vérifiée). */
    @SerialName("culture") CULTURE,
}

@Serializable
@SerialName("note")
data class NoteBlock(val text: String, val tone: NoteTone = NoteTone.INFO) : Block

/** Une forme et sa transformation : `from` → `to` (ex. indéfini → défini, singulier → pluriel). */
@Serializable
data class CompareRow(val from: BiText, val to: BiText, val label: String? = null)

@Serializable
@SerialName("compare")
data class CompareBlock(val rows: List<CompareRow>, val title: String? = null) : Block

/** Un morceau d'un mot ou d'une phrase décomposé. */
@Serializable
data class Part(val ar: String, val fr: String)

/** Décomposition d'un mot ou d'une phrase en morceaux (article + nom, particule + mot…). */
@Serializable
@SerialName("breakdown")
data class BreakdownBlock(val ar: String, val fr: String, val parts: List<Part>) : Block

/**
 * Résumé arabe de fin d'astuce (immersion, palier 3 et plus) : la règle en une phrase simple, en arabe,
 * avec sa traduction française sur un appui (bouton « FR »). Il n'emploie que des termes déjà enseignés.
 */
@Serializable
@SerialName("resume")
data class ResumeBlock(val ar: String, val fr: String) : Block

/**
 * Rappel de règle bilingue (immersion, palier 5 et plus) : un paragraphe d'astuce de **rappel** écrit en
 * arabe (de préférence les mots du professeur), avec sa traduction française sur un appui (bouton « FR »).
 * Quand les rappels ne s'ouvrent pas en arabe (palier plus bas, ou réglage « Français »), seule la
 * traduction [fr] s'affiche, comme un paragraphe. Il n'emploie que des termes déjà enseignés.
 */
@Serializable
@SerialName("rappel")
data class RappelBlock(val ar: String, val fr: String) : Block

/** Galerie d'éléments déjà présentés (icône, arabe, traduction), à écouter : rappel visuel. */
@Serializable
@SerialName("gallery")
data class GalleryBlock(val items: List<String>, val title: String? = null) : Block

/** Dessin fait pour une astuce, centré ([Icons.ILLUSTRATIONS]) : il accompagne le texte et ne dit rien de plus que lui. */
@Serializable
@SerialName("illustration")
data class IllustrationBlock(val image: String) : Block
