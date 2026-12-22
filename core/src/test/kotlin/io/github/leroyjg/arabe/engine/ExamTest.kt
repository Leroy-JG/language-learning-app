package io.github.leroyjg.arabe.engine

import io.github.leroyjg.arabe.TestContent
import io.github.leroyjg.arabe.arabic.Markup
import io.github.leroyjg.arabe.content.Activity
import io.github.leroyjg.arabe.content.ActivityType
import io.github.leroyjg.arabe.content.CourseIndex
import io.github.leroyjg.arabe.content.MultiScreen
import io.github.leroyjg.arabe.content.QuestionScreen
import io.github.leroyjg.arabe.content.Screen
import io.github.leroyjg.arabe.content.Txt
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

/** Les examens finaux, passés en entier : les questions mélangées à chaque démarrage, la note inchangée. */
class ExamTest {
    private val course = TestContent.course
    private val exams: List<Activity> = course.activities.filter { it.file.type == ActivityType.EXAM }

    /** Passe l'examen ; [right] : répond-on juste à cette question ? Renvoie la séance et l'ordre des questions vues. */
    private fun play(exam: Activity, random: Random, right: (Screen) -> Boolean): Pair<ActivitySession, List<String>> {
        val factory = ExerciseFactory(course, CourseIndex(course), random)
        val session = ActivitySession(sessionOrder(exam.file.type, exam.screens, random), retryMissed = false)
        val seen = mutableListOf<String>()
        while (true) {
            val screen = session.current ?: break
            seen += screen.id
            val good = right(screen)
            val ok = when (screen) {
                is QuestionScreen -> {
                    val p = factory.question(screen)
                    p.check(p.order.indices.first { (p.order[it] == screen.answer) == good })
                }
                is MultiScreen -> {
                    val p = factory.multi(screen)
                    p.check(if (good) p.correctPositions.toList() else p.correctPositions.drop(1) + p.order.indices.filter { it !in p.correctPositions })
                }
                else -> error("${screen.id} : un examen ne contient que des questions")
            }
            assertEquals(good, ok, screen.id)
            session.advance(if (ok) Outcome.CORRECT else Outcome.WRONG)
        }
        return session to seen
    }

    @Test
    fun `il y a sept examens`() {
        assertEquals(7, exams.size)
        assertEquals(463, exams.sumOf { it.screens.size })
    }

    @Test
    fun `chaque examen pose toutes ses questions une seule fois dans un ordre nouveau`() {
        for (exam in exams) {
            val file = exam.screens.map { it.id }
            val orders = (1..20).map { seed -> play(exam, Random(seed)) { true }.second }
            for (order in orders) {
                assertEquals(file.size, order.size, exam.id)
                assertEquals(file.toSet(), order.toSet(), exam.id)
                assertNotEquals(file, order, exam.id)
            }
            assertEquals(orders.size, orders.toSet().size, "${exam.id} : deux fois le même ordre")
        }
    }

    @Test
    fun `la note ne dépend pas de l'ordre`() {
        for (exam in exams) {
            val total = TestScoring.totalPoints(exam.screens)
            fun mark(session: ActivitySession) = TestScoring.mark(TestScoring.earnedPoints(exam.screens, session.missedScreens), total)
            for (seed in 1..5) {
                assertEquals(20.0, mark(play(exam, Random(seed)) { true }.first), 1e-9, exam.id)
                assertEquals(0.0, mark(play(exam, Random(seed)) { false }.first), 1e-9, exam.id)
                // Les mêmes questions ratées donnent la même note, quel que soit l'ordre.
                val missed = exam.screens.filterIndexed { i, _ -> i % 3 == 0 }.mapTo(mutableSetOf()) { it.id }
                val session = play(exam, Random(seed)) { it.id !in missed }.first
                assertEquals(missed, session.missedScreens, exam.id)
                assertEquals(TestScoring.mark(TestScoring.earnedPoints(exam.screens, missed), total), mark(session), 1e-9, exam.id)
                assertEquals(exam.screens.size, session.exerciseCount)
                assertEquals(1f, session.progress)
            }
        }
    }

    @Test
    fun `une question d'examen ne renvoie jamais à une autre`() {
        val reference = Regex("""(première|seconde|deuxième|autre) (partie|liste|question)|question (précédente|suivante|\d)|même (phrase|liste|texte|question)|ci-dessus|plus haut""")
        for (exam in exams) for (screen in exam.screens) {
            val (prompt, hint) = when (screen) {
                is QuestionScreen -> screen.prompt to screen.hint
                is MultiScreen -> screen.prompt to screen.hint
                else -> Txt() to null
            }
            for (text in listOfNotNull(prompt.fr, hint)) {
                assertTrue(reference.find(Markup.plainText(text)) == null, "${screen.id} : « $text »")
            }
            assertTrue("الْجُزْءُ" !in prompt.ar.orEmpty(), screen.id)
        }
    }

    @Test
    fun `les leçons et les défis gardent leur ordre`() {
        for (activity in course.activities) {
            if (activity.file.type != ActivityType.EXAM) assertSame(activity.screens, sessionOrder(activity.file.type, activity.screens))
        }
        assertSame(exams[0].screens, sessionOrder(null, exams[0].screens), "une révision n'est pas un examen")
    }
}
