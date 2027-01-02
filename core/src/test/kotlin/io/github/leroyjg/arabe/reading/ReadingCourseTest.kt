package io.github.leroyjg.arabe.reading

import io.github.leroyjg.arabe.TestContent
import io.github.leroyjg.arabe.arabic.ArabicScript
import io.github.leroyjg.arabe.content.Audio
import io.github.leroyjg.arabe.content.AudioNeed
import io.github.leroyjg.arabe.content.FileContentSource
import java.io.File
import kotlin.math.hypot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Le cours « L'alphabet arabe » tel qu'il est dans l'app. */
internal val readingCourse: ReadingCourse by lazy {
    val loader = ReadingLoader(FileContentSource(TestContent.dir))
    val course = loader.load()
    assertEquals(emptyList(), loader.issues)
    assertNotNull(course)
}

class ReadingCourseTest {
    private val course get() = readingCourse
    private val sounds = File(TestContent.dir.parentFile, "audio")

    @Test
    fun `le cours est complet et sans faute de structure`() {
        val words = TestContent.course
        val issues = ReadingValidator(
            course,
            hasAudio = { File(TestContent.dir.parentFile, it).isFile },
            wordAudio = { text -> Audio.variants(Audio.path(words, AudioNeed(ArabicScript.nfc(text), words.file.defaultVoice))).any { File(TestContent.dir.parentFile, it).isFile } },
        ).validate()
        assertEquals(emptyList(), issues.map { "${it.where} : ${it.message}" })
        assertEquals(10, course.chapters.size)
        assertEquals(28, course.letters.count { it.id !in ReadingCourse.EXTRA_LETTERS })
    }

    @Test
    fun `chaque son découpé existe et chaque fichier sert`() {
        // `ى` se dit comme `ا`, et `ة` comme `ت` : le même enregistrement.
        val twins = mapOf("◌َى" to "◌َا", "ةٌ" to "تٌ")
        twins.forEach { (one, other) -> assertEquals(course.sounds[other], course.sounds[one], one) }
        val used = (course.sounds - twins.keys).values.flatten()
        assertEquals(used.size, used.toSet().size, "un fichier sert deux fois")
        val files = File(sounds, ReadingCourse.DIR).listFiles()!!.map { it.nameWithoutExtension }.toSet()
        assertEquals(files, used.toSet())
    }

    @Test
    fun `une question d'écoute n'a jamais deux choix qui s'entendent pareil`() {
        // `ا` et `ى` se disent « ā », `ة` et `ت` se disent « t » : jamais l'un contre l'autre.
        val same = mapOf('ى' to 'ا', 'ة' to 'ت', 'أ' to 'ء', 'إ' to 'ء', 'ؤ' to 'ء', 'ئ' to 'ء')
        fun heard(ar: String) = ArabicScript.nfc(ar).map { same[it] ?: it }.joinToString("")
        course.lessons.flatMap { it.screens }.forEach { s ->
            val options = when (s) {
                is ListenScreen -> s.choices
                is SeeScreen -> s.sounds
                else -> return@forEach
            }
            assertEquals(options.size, options.map(::heard).toSet().size, "${s.id} : $options")
        }
    }

    @Test
    fun `la bonne réponse d'une leçon est bien ce qu'on entend`() {
        course.lessons.flatMap { it.screens }.forEach { s ->
            if (s is ListenScreen) assertEquals(ArabicScript.nfc(s.sound), ArabicScript.nfc(s.answer), s.id)
            if (s is SeeScreen) assertEquals(ArabicScript.nfc(s.ar), ArabicScript.nfc(s.answer), s.id)
            if (s is BuildScreen) s.extra.forEach { assertFalse(it in s.parts, "${s.id} : $it est à la fois utile et en trop") }
        }
    }

    @Test
    fun `chaque lettre apprise a sa fiche, et chacune de ses formes se trace au moins une fois`() {
        val traced = course.lessons.flatMap { it.screens }.filterIsInstance<TraceScreen>().filter { !it.memory }.flatMap { it.forms }.toSet()
        val forms = course.letters.flatMap { l -> l.forms.map { it.trace } }
        assertEquals(112, forms.toSet().size)
        assertEquals(emptyList(), forms.filter { it !in traced }, "formes jamais tracées dans une leçon")
        // `لا` se montre dans la leçon de l'alif, sans fiche à part.
        for (letter in course.letters.filter { it.id != "lamalif" }) {
            val first = course.lessons.indexOfFirst { letter.id in it.introduces }
            val screens = course.lessons.drop(first).take(2).flatMap { it.screens }
            assertTrue(screens.any { it is LetterScreen && it.letter == letter.id }, "pas de fiche pour ${letter.ar}")
            assertTrue(screens.any { it is TraceScreen && it.letter == letter.id }, "pas de tracé pour ${letter.ar}")
        }
    }

    @Test
    fun `une leçon tient en quelques minutes`() {
        // Dix minutes au plus, quand on écrit cinq fois chacune des formes de la lettre.
        course.lessons.filter { it.round == null }.forEach { assertTrue(it.minutes() in 2..10, "${it.id} : ${it.minutes()} min") }
        course.lessons.filter { it.round != null }.forEach { assertEquals(1, it.minutes(), it.id) }
    }

    // ------------------------------------------------------------ les manches de 60 secondes (demande de l'utilisateur, 31 décembre)

    private val rounds get() = course.chapters.flatMap { c -> c.lessons.filter { it.round != null }.map { c.number to it } }

    @Test
    fun `des manches dès le chapitre 3, des mots dès le 4, et de plus en plus à la fin`() {
        assertEquals(3, rounds.minOf { it.first })
        assertEquals(4, rounds.filter { it.second.round!!.game == SpeedGame.WORD }.minOf { it.first })
        val count = rounds.groupBy { it.first }.mapValues { it.value.size }
        assertTrue((8..10).all { late -> (3..7).all { count.getValue(late) > count.getValue(it) } }, "$count")
        for (chapter in 4..10) assertEquals(SpeedGame.entries.toSet(), rounds.filter { it.first == chapter }.map { it.second.round!!.game }.toSet(), "chapitre $chapter")
        // Jamais la dernière leçon d'un chapitre : le bilan le reste, et une manche ne vient qu'après de quoi jouer.
        course.chapters.forEach { c ->
            assertEquals(LessonKind.REVIEW, c.lessons.last().kind, c.id)
            c.lessons.zipWithNext { a, b -> assertFalse(a.round != null && b.round != null, "${a.id} et ${b.id}") }
        }
    }

    /** « Il faut vraiment que la personne soit testée sur tous les caractères à la fin, plusieurs fois. » */
    @Test
    fun `les manches reviennent plusieurs fois sur chaque lettre, chaque forme et chaque signe`() {
        val asked = rounds.flatMap { (_, l) -> l.round!!.questions.map { l.round!!.game to it.right } }
        val needs = asked.map { (_, a) -> ReadingScript.needs(a.ar!!) }
        for (letter in course.letters) {
            // À l'oreille et à l'œil : jamais seulement dans un mot.
            val alone = asked.filter { (game, a) -> game != SpeedGame.WORD && letter.forms.any { it.show == a.ar } }
            if (letter.id != "lamalif") assertTrue(needs.count { letter.id in it } >= 10, "${letter.ar} : ${needs.count { letter.id in it }}")
            assertTrue(alone.count { it.first == SpeedGame.LETTER } >= 3 && alone.count { it.first == SpeedGame.SOUND } >= 3, "${letter.ar} : ${alone.map { it.first }}")
            for (form in letter.forms) assertTrue(asked.any { (_, a) -> a.ar == form.show }, "${letter.ar} ${form.id} n'est jamais demandée")
        }
        for (sign in listOf("fatha", "kasra", "damma", "a_long", "i_long", "ou_long", "tanwin_oun", "tanwin_an", "tanwin_in", "sukun")) {
            assertTrue(needs.count { sign in it } >= 10, "$sign : ${needs.count { sign in it }}")
        }
    }

    @Test
    fun `dans une manche, une seule réponse est juste`() {
        // Ce qui se dit pareil ne s'oppose jamais : ni `ا` et `ى`, ni `ة` et `ت` ; et `لا` montre un lām et un alif.
        val pairs = listOf(setOf("alif", "maqsura"), setOf("ta", "tamarbuta"), setOf("alif", "lamalif"), setOf("lam", "lamalif"))
        fun letterOf(ar: String) = course.letters.firstOrNull { l -> l.forms.any { it.show == ar } || l.ar == ar }?.id
        for ((_, lesson) in rounds) for (q in lesson.round!!.questions) {
            val right = q.right
            assertTrue(right !in q.others, q.id)
            if (lesson.round!!.game == SpeedGame.SOUND) {
                assertTrue(q.others.none { it.sound == right.sound || it.latin == right.latin || it.ipa == right.ipa }, q.id)
                // Ni un autre son que cette lettre fait aussi : `و` est « wa » et « ouou ».
                val letter = letterOf(right.ar!!)?.let { course.letter(it) } ?: continue
                assertTrue(q.others.none { it.sound == letter.vowel || it.sound in letter.syllables && letter.id != "hamza" }, q.id)
            } else {
                val mine = letterOf(right.ar!!) ?: continue
                q.others.forEach { o -> assertTrue(pairs.none { mine in it && letterOf(o.ar!!) in it }, "${q.id} : ${o.ar}") }
            }
        }
    }

    /** « La différence se joue à deux lettres, voire une. » */
    @Test
    fun `les mots d'une manche se ressemblent`() {
        fun letters(ar: String) = ArabicScript.lettersOnly(ar)
        fun distance(a: String, b: String): Int {
            var row = IntArray(b.length + 1) { it }
            a.forEachIndexed { i, x -> row = IntArray(b.length + 1).also { n -> n[0] = i + 1; b.forEachIndexed { j, y -> n[j + 1] = minOf(row[j + 1] + 1, n[j] + 1, row[j] + if (x == y) 0 else 1) } } }
            return row.last()
        }
        for ((_, lesson) in rounds) if (lesson.round!!.game == SpeedGame.WORD) for (q in lesson.round!!.questions) {
            q.others.forEach { assertTrue(distance(letters(q.right.ar!!), letters(it.ar!!)) <= 2, "${q.id} : ${q.right.ar} et ${it.ar}") }
        }
    }

    @Test
    fun `une manche laissée derrière soi ne ramène pas en arrière`() {
        val lessons = course.lessons
        val at = lessons.indexOfFirst { it.round != null }
        val before = lessons.take(at).map { it.id }.toSet()
        assertEquals(lessons[at], course.next(before), "juste après la leçon, la manche est la prochaine étape")
        assertEquals(lessons[at + 1], course.next(before + lessons[at].id))
        assertEquals(lessons[at + 2], course.next(before + lessons[at + 1].id), "sautée, elle ne revient pas")
        assertEquals(at + 1, course.lessonsDone(before + lessons[at + 1].id))
        val real = lessons.filter { it.round == null }.map { it.id }.toSet()
        assertEquals(null, course.next(real))
        assertTrue(course.chapters.all { course.finished(it, real) })
        assertFalse(course.finished(course.chapters.first { c -> lessons[at] in c.lessons }, before + lessons[at].id))
    }

    /** Demande de l'utilisateur, 1er janvier : « la prochaine leçon, c'est toujours la prochaine à partir de celle qui est la plus avancée dans le cursus ». */
    @Test
    fun `les leçons sautées restent sautées`() {
        val lessons = course.lessons
        fun ids(vararg at: Int) = at.map { lessons[it].id }.toSet()
        assertEquals(lessons[0], course.next(emptySet()))
        assertEquals(lessons[31], course.next(ids(0, 1, 30)), "trois leçons faites, dont une bien plus loin")
        assertEquals(lessons[31], course.next(ids(0, 1, 2, 30)), "revenir faire une leçon sautée ne change pas la suite")
        val round = lessons.indices.last { lessons[it].round != null && it < lessons.lastIndex }
        assertEquals(lessons[round + 1], course.next(ids(0, round)), "une manche validée compte comme une étape")
        assertEquals(null, course.next(ids(0, lessons.lastIndex)), "la dernière leçon faite, il n'y a plus de suite")
    }

    /** Demande de l'utilisateur, 2 janvier : la fenêtre « J'avais bon » ne s'ouvre que là, « la toute première fois dans le cursus ». */
    @Test
    fun `le premier tracé de mémoire du cursus est dans la première leçon`() {
        val first = course.lessons.first().screens.first { it is TraceScreen && it.memory }
        assertEquals(first.id, course.firstMemoryTrace)
        assertEquals(1, course.lessons.flatMap { it.screens }.count { it.id == course.firstMemoryTrace }, "un seul écran porte cet id")
    }

    /** Choix de l'utilisateur, 1er janvier : une manche est validée, ou non. */
    @Test
    fun `une manche n'est faite qu'une fois validée, et ne retient personne`() {
        val lessons = course.lessons
        val at = lessons.indexOfFirst { it.round != null }
        val round = lessons[at]
        val toPass = round.round!!.game.toPass
        val before = lessons.take(at).map { it.id }.toSet()
        fun done(best: Int?, vararg more: String) = course.done(before + round.id + more, before.associateWith { 1 } + listOfNotNull(best?.let { round.id to it }))
        assertEquals(before, done(toPass - 1))
        assertEquals(before, done(null))
        assertEquals(round, course.next(done(toPass - 1)), "jouée, pas encore validée : elle reste la prochaine étape")
        assertEquals(before + round.id, done(toPass))
        assertEquals(lessons[at + 1], course.next(done(toPass)))
        assertEquals(lessons[at + 2], course.next(done(toPass - 1, lessons[at + 1].id)), "la leçon d'après faite, on continue")
    }

    /** Demande de l'utilisateur, 30 décembre : s'entraîner à écrire la lettre sous toutes ses formes, à différents moments. */
    @Test
    fun `chaque forme s'écrit cinq fois, dans la leçon de sa lettre ou peu après, et jamais deux lignes à la suite`() {
        val lines = course.lessons.flatMapIndexed { n, l -> l.screens.filterIsInstance<WriteScreen>().map { Triple(it.form, n, it.times) } }
        assertEquals(112, lines.map { it.first }.toSet().size)
        assertEquals(112, lines.size, "une forme écrite deux fois cinq fois")
        assertTrue(lines.all { it.third == 5 })
        for (letter in course.letters) {
            val first = course.lessons.indexOfFirst { letter.id in it.introduces }
            letter.forms.forEach { f -> assertTrue(lines.first { it.first == f.trace }.second - first in 0..4, "${f.trace} s'écrit trop tard") }
        }
        course.lessons.forEach { l -> l.screens.zipWithNext { a, b -> assertFalse(a is WriteScreen && b is WriteScreen, "${a.id} et ${b.id}") } }
    }

    /** « Pour n'importe quelle orpheline », dire si la lettre d'après prend sa forme du début ou s'écrit seule. */
    @Test
    fun `chaque orpheline dit ce que devient la lettre suivante`() {
        for (orphan in "ادذرزو") {
            val lesson = course.lessons.first { l -> course.letters.first { it.ar == "$orphan" }.id in l.introduces }
            val figures = lesson.screens.filterIsInstance<NoteScreen>().flatMap { it.blocks }.filterIsInstance<FigureBlock>()
            assertTrue(figures.any { it.name == "suite" && it.ar.orEmpty().startsWith("$orphan ") }, "$orphan : ${lesson.id}")
        }
    }

    @Test
    fun `le bilan de chaque chapitre s'ouvre sur un petit mot`() {
        course.chapters.forEach { c ->
            val first = c.lessons.last().screens.first() as NoteScreen
            assertTrue(first.blocks.filterIsInstance<TextBlock>().any { "Il est temps de vérifier" in it.text }, first.id)
        }
    }

    /** « Il faut qu'à la fin de ce cursus il connaisse les noms arabes » : chacun se lit en lettres latines, puis en arabe, et s'entend. */
    @Test
    fun `chaque signe qui a un nom arabe est appelé par lui dans les leçons`() {
        val texts = course.lessons.flatMap { it.screens }.filterIsInstance<NoteScreen>().flatMap { it.blocks }.filterIsInstance<TextBlock>().joinToString("\n") { it.text }
        for (name in listOf("fatḥa", "kasra", "ḍamma", "soukoūn", "chadda", "ḍammatayn", "fatḥatayn", "kasratayn", "tanwīn", "madd", "madda", "khandjariyya", "qamariyya", "chamsiyya", "hamzat al-waṣl")) {
            assertTrue(Regex("(?i)(?<![\\p{L}])$name(?![\\p{L}])").containsMatchIn(texts), name)
        }
        for (script in listOf("شَدَّة", "سُكُون", "تَنْوِين", "مَدَّة", "حَرَكَات", "هَمْزَةُ الْوَصْل", "لَام قَمَرِيَّة", "لَام شَمْسِيَّة")) assertTrue(script in texts, script)
    }

    /** « On ne questionne pas assez sur les lettres dans une forme » : chaque forme est au moins une fois à reconnaître, ou à choisir, hors de son simple tracé. */
    @Test
    fun `chaque forme se demande plusieurs fois`() {
        val exercises = course.lessons.flatMap { it.screens }.filterIsInstance<ReadingExercise>()
        for (letter in course.letters.filter { it.id !in ReadingCourse.EXTRA_LETTERS }) for (form in letter.forms) {
            val asked = exercises.count { s ->
                when (s) {
                    is FindScreen -> s.hits.any { s.cells[it] == form.show }
                    is AskScreen -> s.ar == form.show || form.show in s.choices
                    is MatchScreen -> s.pairs.any { it.left == form.show || it.right == form.show }
                    else -> false
                }
            }
            assertTrue(asked >= 2, "${form.trace} : $asked")
        }
        // Et chaque lettre se cherche dans de vrais mots.
        for (letter in course.letters.filter { it.id !in ReadingCourse.EXTRA_LETTERS }) {
            assertTrue(exercises.any { s -> s is FindScreen && s.letter == letter.id && s.cells.all { c -> ReadingScript.needs(c).size > 2 } }, "pas de chasse dans des mots pour ${letter.ar}")
        }
    }

    @Test
    fun `un tracé reste dans l'encre de la lettre et finit au bout`() {
        for (key in course.letters.flatMap { l -> l.forms.map { it.trace } }) {
            val shape = course.shapes.getValue(key)
            val (left, top, width, height) = shape.frame
            shape.strokes.forEach { stroke ->
                assertTrue(stroke.size >= 2, key)
                stroke.forEach { (x, y, r) ->
                    assertTrue(x in left - 2..left + width + 2 && y in top - 2..top + height + 2, "$key : $x,$y hors du cadre")
                    assertTrue(r in 10..90, "$key : largeur $r")
                }
                // Pas de saut : la plume ne se lève pas au milieu d'un trait.
                stroke.zipWithNext { a, b -> assertTrue(hypot((a[0] - b[0]).toDouble(), (a[1] - b[1]).toDouble()) < 60, "$key : saut entre $a et $b") }
            }
        }
    }

    @Test
    fun `les points d'une lettre sont ceux de l'écriture`() {
        val dots = mapOf(
            "ب" to 1, "ت" to 2, "ث" to 3, "ج" to 1, "خ" to 1, "ذ" to 1, "ز" to 1, "ش" to 3, "ض" to 1, "ظ" to 1, "غ" to 1, "ف" to 1, "ق" to 2, "ن" to 1, "ي" to 2, "ة" to 2,
        )
        for (letter in course.letters.filter { it.id != "hamza" && it.id != "lamalif" }) for (form in letter.forms) {
            val shape = course.shapes.getValue(form.trace)
            assertEquals(dots[letter.ar] ?: 0, shape.dots.size, "${letter.ar} ${form.id}")
        }
    }

    @Test
    fun `le schéma de la bouche existe pour les quatorze lettres qui en ont besoin`() {
        val expected = "ث ذ ر خ غ ق ح ع ه ء ص ض ط ظ".split(' ').toSet()
        assertEquals(expected, course.letters.mapNotNull { it.mouth }.toSet())
        for ((ar, position) in course.mouth.letters) {
            assertTrue(position.tongue in course.mouth.tongues, "$ar : langue ${position.tongue}")
            assertTrue(position.air in course.mouth.air, "$ar : air ${position.air}")
            assertTrue(position.zones.isNotEmpty(), "$ar : aucun repère")
        }
        val points = course.mouth.tongues.values.map { it.size }.toSet()
        assertEquals(1, points.size, "toutes les langues doivent avoir autant de points, pour passer de l'une à l'autre")
    }
}
