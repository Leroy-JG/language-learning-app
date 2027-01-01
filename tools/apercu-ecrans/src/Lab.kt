package lab

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.w3c.dom.Element

object Lab {
    val APP = File(System.getProperty("lab.dir"), "../..").canonicalPath
    private val res = File(APP, "app/src/main/res")
    private val names: Map<Int, Pair<String, String>> = File(System.getProperty("lab.dir"), "restable.tsv").readLines().filter { it.isNotBlank() }
        .associate { val (a, b, c) = it.split('\t'); a.toInt() to (b to c) }
    private val strings = mutableMapOf<String, String>()
    private val plurals = mutableMapOf<String, Map<String, String>>()
    private val arrays = mutableMapOf<String, List<String>>()

    init {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(File(res, "values/strings.xml"))
        val kids = doc.documentElement.childNodes
        for (i in 0 until kids.length) {
            val e = kids.item(i) as? Element ?: continue
            when (e.tagName) {
                "string" -> strings[e.getAttribute("name")] = unescape(e.textContent)
                "plurals" -> plurals[e.getAttribute("name")] = items(e).associate { it.getAttribute("quantity") to unescape(it.textContent) }
                "string-array" -> arrays[e.getAttribute("name")] = items(e).map { unescape(it.textContent) }
            }
        }
        // LAB_TEXTES="reading_title=Un autre nom|ok=D'accord" : essayer un texte sans toucher à strings.xml.
        System.getenv("LAB_TEXTES")?.split('|')?.forEach { strings[it.substringBefore('=')] = it.substringAfter('=') }
    }

    private fun items(e: Element): List<Element> = (0 until e.childNodes.length).mapNotNull { e.childNodes.item(it) as? Element }

    private fun unescape(raw: String): String {
        val sb = StringBuilder()
        var i = 0
        var quoted = false
        val s = raw.trim { it == ' ' || it == '\n' || it == '\t' }
        while (i < s.length) {
            val c = s[i]
            when {
                c == '\\' && i + 1 < s.length -> {
                    when (val d = s[i + 1]) {
                        'n' -> sb.append('\n')
                        't' -> sb.append('\t')
                        'u' -> { sb.append(s.substring(i + 2, i + 6).toInt(16).toChar()); i += 4 }
                        else -> sb.append(d)
                    }
                    i++
                }
                c == '"' -> quoted = !quoted
                !quoted && (c == ' ' || c == '\n' || c == '\t') -> { if (sb.isEmpty() || sb.last() != ' ') sb.append(' ') }
                else -> sb.append(c)
            }
            i++
        }
        return sb.toString()
    }

    private fun name(id: Int) = names.getValue(id).second

    fun string(id: Int, args: Array<out Any?>): String {
        if (id == 17039370) return "OK"
        val s = strings.getValue(name(id))
        return if (args.isEmpty()) s else String.format(java.util.Locale.FRANCE, s, *args)
    }

    fun plural(id: Int, count: Int, args: Array<out Any?>): String {
        val p = plurals.getValue(name(id))
        val s = (if (count in 0..1) p["one"] else p["other"]) ?: p.getValue("other")
        return if (args.isEmpty()) s else String.format(java.util.Locale.FRANCE, s, *args)
    }

    fun array(id: Int): Array<String> = arrays.getValue(name(id)).toTypedArray()

    fun drawable(id: Int): File = listOf("drawable/${name(id)}.xml", "drawable-nodpi/${name(id)}.png").map { File(res, it) }.first { it.exists() }

    /** Polices : celles de l'app, ou les polices réparées avec -Dlab.fonts=dossier. */
    fun font(id: Int): File {
        val n = name(id) + ".ttf"
        System.getProperty("lab.fonts")?.let { d -> File(d, n).takeIf { it.exists() }?.let { return it } }
        return File(res, "font/$n")
    }
}
