package io.github.leroyjg.arabe.data

import io.github.leroyjg.arabe.review.CardKind
import java.io.InputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/** Un fichier de sauvegarde vient de l'extérieur : seul un fichier valable est accepté. */
class BackupReaderTest {
    private fun backup(result: String = RESULT, card: String = CARD, log: String = LOG, saved: String = SAVED): String =
        """{"format":"loura-progression","version":1,"exportedAt":"2026-12-12T10:00:00Z",""" +
            """"results":[$result],"cards":[$card],"logs":[$log],"saved":[$saved]}"""

    private fun read(text: String) = BackupReader.read(text.byteInputStream())

    @Test
    fun `une sauvegarde normale est lue`() {
        assertNotNull(read(backup()))
    }

    @Test
    fun `un fichier qui n'est pas une sauvegarde est refuse`() {
        assertNull(read("bonjour"))
        assertNull(read(backup().replace("loura-progression", "autre-chose")))
    }

    @Test
    fun `des valeurs impossibles sont refusees`() {
        assertNull(read(backup(result = RESULT.replace("\"score\":0.8", "\"score\":7.0"))))
        assertNull(read(backup(result = RESULT.replace("2026-12-01", "pas une date"))))
        assertNull(read(backup(result = RESULT.replace("\"xp\":12", "\"xp\":-5"))))
        assertNull(read(backup(card = CARD.replace("\"kind\":0", "\"kind\":9"))))
        assertNull(read(backup(card = CARD.replace("\"difficulty\":5.0", "\"difficulty\":500.0"))))
        assertNull(read(backup(card = CARD.replace("\"lastGrade\":3", "\"lastGrade\":0"))))
        assertNull(read(backup(log = LOG.replace("\"source\":1", "\"source\":7"))))
        assertNull(read(backup(saved = SAVED.replace("w:kitab", ""))))
        assertNull(read(backup(card = CARD + "," + CARD)))
    }

    @Test
    fun `les lettres et leur temps d'etude sont gardes`() {
        val letters = backup(
            result = RESULT.replace("medine-t1.l01.vocab-1", "lire.c01.l01") + "," + RESULT.replace("medine-t1.l01.vocab-1", "revision:lire"),
            card = CARD.replace("w:kitab", "lire:voir:ba.debut").replace("\"kind\":0", "\"kind\":3"),
            log = LOG.replace("w:kitab", "lire:ouir:ba"),
        )
        val days = """"studyTime":[{"localDate":"2026-12-28","lessonsMillis":1000,"vocabularyMillis":0,"grammarMillis":0,"lettersMillis":2000},""" +
            """{"localDate":"2026-12-27","lessonsMillis":1000,"vocabularyMillis":0,"grammarMillis":0}]}"""
        val file = assertNotNull(read(letters.dropLast(1) + "," + days))
        assertEquals(CardKind.READING, CardKind.of(file.cards.single().kind))
        assertEquals(listOf(2000L, 0L), file.studyTime.map { it.lettersMillis })
        assertNull(read(letters.dropLast(1) + "," + days.replace("2000", "-1")))
    }

    @Test
    fun `un fichier trop gros est refuse sans tout charger`() {
        assertNull(BackupReader.read(Endless()))
    }

    /** Un flux sans fin : la lecture doit s'arrêter d'elle-même à la taille maximale. */
    private class Endless : InputStream() {
        override fun read(): Int = ' '.code
        override fun read(b: ByteArray, off: Int, len: Int): Int {
            b.fill(' '.code.toByte(), off, off + len)
            return len
        }
    }

    private companion object {
        const val RESULT = """{"activityId":"medine-t1.l01.vocab-1","finishedAt":1765000000000,"localDate":"2026-12-01",""" +
            """"score":0.8,"firstTryCorrect":8,"exerciseCount":10,"xp":12,"passed":true}"""
        const val CARD = """{"key":"w:kitab","kind":0,"stability":3.5,"difficulty":5.0,"lastReviewDay":20430,"dueDay":20434,""" +
            """"reps":2,"lapses":0,"lastGrade":3}"""
        const val LOG = """{"cardKey":"w:kitab","reviewedAt":1765000000000,"day":20430,"grade":3,"source":1}"""
        const val SAVED = """{"itemId":"w:kitab","savedAt":1765000000000}"""
    }
}
