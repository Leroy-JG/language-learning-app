package io.github.leroyjg.arabe.data

import java.io.InputStream
import kotlin.test.Test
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
