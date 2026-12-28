package io.github.leroyjg.arabe

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Android lit les expressions régulières autrement que l'ordinateur : une accolade fermante qui n'est pas précédée de `\` y fait planter
 * l'app dès qu'elle est lue. Ici, sur l'ordinateur, elle passe sans rien dire (vu le 28 décembre sur le téléphone virtuel).
 */
class AndroidRegexTest {
    private val literal = Regex("""Regex\(\s*("{3}(.*?)"{3}|"((?:[^"\\]|\\.)*)")""", RegexOption.DOT_MATCHES_ALL)

    /** Une accolade seule, hors des classes `[…]`, des caractères protégés, de `\p{…}` et des répétitions `{2,3}`. */
    private fun bareBrace(pattern: String): Boolean = pattern
        .replace(Regex("""\\[pP]\{\w+\}"""), "")
        .replace(Regex("""\\."""), "")
        .replace(Regex("""\[[^\]]*\]"""), "")
        .replace(Regex("""\{(\d+,?\d*|\$\{[^}]*\})\}"""), "")
        .any { it == '{' || it == '}' }

    @Test
    fun `aucune accolade seule dans une expression régulière de l'app`() {
        val root = generateSequence(TestContent.dir) { it.parentFile }.first { File(it, "core/src/main/kotlin").isDirectory }
        val sources = listOf("app/src/main/java", "core/src/main/kotlin").flatMap { dir -> File(root, dir).walkTopDown().filter { it.extension == "kt" } }
        assertTrue(sources.size > 100, "${sources.size} fichiers lus")
        val wrong = sources.flatMap { file ->
            literal.findAll(file.readText()).mapNotNull { m ->
                val pattern = if (m.groups[2] != null) m.groupValues[2] else m.groupValues[3].replace("\\\\", "\\")
                "${file.name} : $pattern".takeIf { bareBrace(pattern) }
            }
        }
        assertEquals(emptyList(), wrong)
    }

    @Test
    fun `la faute se repère, les écritures justes passent`() {
        assertTrue(bareBrace("""\{ar\|([^}]*)}"""))
        assertEquals(emptyList(), listOf("""\{ar\|([^}]*)\}""", """\{(\d+)\}""", """[+-]\d{1,3}%""", """\p{Mn}+""", """[^)}]*""").filter(::bareBrace))
    }
}
