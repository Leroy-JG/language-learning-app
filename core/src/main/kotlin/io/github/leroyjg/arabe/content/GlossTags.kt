package io.github.leroyjg.arabe.content

/** La partie du discours, comme dans les leçons : nom (اِسْمٌ), verbe (فِعْلٌ) ou particule (حَرْفٌ). */
enum class WordClass { NOUN, VERB, PARTICLE }

/** Ce que décrit un code d'analyse d'un mot cliquable. */
enum class GlossKind { NATURE, TENSE, VOICE, PERSON, GENDER, NUMBER, CASE }

/**
 * Les codes d'analyse des mots cliquables des dialogues (`Gloss.tags`, docs/dialogues.md § 5). L'app affiche leur
 * abréviation et, dans la légende, leur nom entier (chaînes `gloss_tag_*` et `gloss_name_*`).
 */
enum class GlossTag(val code: String, val kind: GlossKind) {
    NOUN("n", GlossKind.NATURE),
    PROPER_NOUN("npr", GlossKind.NATURE),
    ADJECTIVE("adj", GlossKind.NATURE),
    VERBAL_NOUN("nact", GlossKind.NATURE),
    ACTIVE_PARTICIPLE("pa", GlossKind.NATURE),
    PASSIVE_PARTICIPLE("pp", GlossKind.NATURE),
    VERB("v", GlossKind.NATURE),
    PRONOUN("pron", GlossKind.NATURE),
    DEMONSTRATIVE("dem", GlossKind.NATURE),
    RELATIVE("rel", GlossKind.NATURE),
    INTERROGATIVE("interr", GlossKind.NATURE),
    ADVERB("adv", GlossKind.NATURE),
    PREPOSITION("prep", GlossKind.NATURE),
    PARTICLE("part", GlossKind.NATURE),
    EXPRESSION("expr", GlossKind.NATURE),

    PAST("passe", GlossKind.TENSE),
    PRESENT("present", GlossKind.TENSE),
    IMPERATIVE("imp", GlossKind.TENSE),
    PASSIVE("passif", GlossKind.VOICE),

    FIRST("1", GlossKind.PERSON),
    SECOND("2", GlossKind.PERSON),
    THIRD("3", GlossKind.PERSON),

    MASCULINE("m", GlossKind.GENDER),
    FEMININE("f", GlossKind.GENDER),

    SINGULAR("sg", GlossKind.NUMBER),
    DUAL("du", GlossKind.NUMBER),
    PLURAL("pl", GlossKind.NUMBER),

    NOMINATIVE("nom", GlossKind.CASE),
    ACCUSATIVE("acc", GlossKind.CASE),
    GENITIVE("gen", GlossKind.CASE),
    INVARIABLE("inv", GlossKind.CASE),
    /** Le cas du présent, comme dans les leçons : nominatif, accusatif ou jussif (pas « indicatif », « subjonctif »). */
    JUSSIVE("jus", GlossKind.CASE),
    ;

    companion object {
        private val byCode = entries.associateBy { it.code }

        fun of(code: String): GlossTag? = byCode[code]

        /** Les codes de [tags] (séparés par des espaces) ; null si l'un d'eux est inconnu. */
        fun parse(tags: String): List<GlossTag>? =
            tags.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.map { of(it) ?: return null }

        /** Les problèmes d'une analyse : codes inconnus, nature absente ou pas en tête, deux codes d'une même sorte… */
        fun problems(tags: String): List<String> {
            val parsed = parse(tags) ?: return listOf(
                "code inconnu : " + tags.split(Regex("\\s+")).filter { of(it) == null }.joinToString(),
            )
            val out = mutableListOf<String>()
            if (parsed.firstOrNull()?.kind != GlossKind.NATURE) out += "l'analyse commence par la nature du mot (n, v, adj…)"
            parsed.groupBy { it.kind }.filterValues { it.size > 1 }.keys.forEach { out += "deux codes de la sorte $it" }
            val kinds = parsed.map { it.kind }.toSet()
            val verb = parsed.firstOrNull() == VERB
            if (verb) {
                if (GlossKind.TENSE !in kinds) out += "verbe sans temps (passe, present ou imp)"
                if (GlossKind.PERSON !in kinds || GlossKind.NUMBER !in kinds) out += "verbe sans personne ou sans nombre"
                val case = parsed.firstOrNull { it.kind == GlossKind.CASE }
                if (case != null && PRESENT !in parsed) out += "seul le présent a un cas (nom, acc ou jus)"
                if (case == GENITIVE || case == INVARIABLE) out += "un verbe n'est pas au génitif (nom, acc ou jus)"
            } else {
                if (GlossKind.TENSE in kinds || GlossKind.VOICE in kinds) out += "temps ou voix pour un mot qui n'est pas un verbe"
                if (JUSSIVE in parsed) out += "seul un verbe est au jussif"
                if (GlossKind.PERSON in kinds && parsed.first() != PRONOUN) out += "personne pour un mot qui n'est ni verbe ni pronom"
            }
            return out
        }

        /**
         * La partie du discours d'un mot cliquable, d'après la nature en tête de son analyse : la couleur de sa bulle.
         * Le pronom, le démonstratif, le relatif et l'adverbe (ظَرْفٌ) sont des noms ; l'interrogatif est un nom
         * (مَا، مَنْ، كَمْ، أَيْنَ…) sauf `هَلْ`, qui est une particule. Null pour une expression (`expr`) : elle peut
         * mêler plusieurs mots, on ne la colore pas.
         */
        fun wordClass(tags: List<GlossTag>, word: String): WordClass? = when (tags.firstOrNull()) {
            VERB -> WordClass.VERB
            PREPOSITION, PARTICLE -> WordClass.PARTICLE
            NOUN, PROPER_NOUN, ADJECTIVE, VERBAL_NOUN, ACTIVE_PARTICIPLE, PASSIVE_PARTICIPLE,
            PRONOUN, DEMONSTRATIVE, RELATIVE, ADVERB -> WordClass.NOUN
            INTERROGATIVE -> {
                val letters = word.filter { it in '\u0621'..'\u064A' }.removePrefix("و").removePrefix("ف")
                if (letters == "هل") WordClass.PARTICLE else WordClass.NOUN
            }
            else -> null
        }

        /** Le mot tel qu'il se prononce seul : sans la ponctuation collée (« نَعَمْ، » → « نَعَمْ »). */
        fun spoken(word: String): String = word.trim { it in PUNCTUATION || it.isWhitespace() }

        private const val PUNCTUATION = "،.؟!:؛«»\"()…-"
    }
}
