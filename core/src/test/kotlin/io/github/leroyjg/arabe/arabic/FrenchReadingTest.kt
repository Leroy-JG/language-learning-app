package io.github.leroyjg.arabe.arabic

import kotlin.test.Test
import kotlin.test.assertEquals

class FrenchReadingTest {
    private fun check(vararg pairs: Pair<String, String>) = pairs.forEach { (translit, french) -> assertEquals(french, FrenchReading.of(translit)) }

    @Test
    fun `la damma se lit ou, et le tanwin s'entend`() = check(
        "kitābun" to "kitâboune", "kutubun" to "koutouboune", "kitāban" to "kitâbane", "kitābin" to "kitâbine", "man" to "mane", "ʿan" to "ʿane", "min" to "mine",
        "mudarrisūna" to "moudarrissoûna", "ibnun" to "ibnoune",
    )

    @Test
    fun `un n qui ferme une syllabe s'entend, un n doublé suffit`() = check(
        "bintun" to "bine-toune", "anta" to "ane-ta", "minhu" to "mine-hou", "ʿinda" to "ʿine-da", "insānun" to "ine-sânoune", "ẓanantu" to "ẓanane-tou",
        "kuntu" to "kountou", "inna" to "inna", "jannatun" to "djannatoune", "an-najmu" to "ane-nadjmou", "al-anʿāmu" to "al-ane-ʿâmou",
    )

    @Test
    fun `un t s'entend au bout d'un mot`() = check(
        "laysat" to "laïssate", "kharajat" to "kharadjate", "at-tīnu" to "at-tînou", "qultum" to "qoultoum",
    )

    @Test
    fun `un s seul entre deux voyelles se lirait z`() = check(
        "madrasatun" to "madrassatoune", "mudarrisun" to "moudarrissoune", "rasūlun" to "rassoûloune", "qaysun" to "qaïssoune", "qawsun" to "qaoussoune",
        "qamīṣun" to "qamîṣṣoune", "Yūsuf" to "Yoûssouf", "ʿĪsā" to "ʿÎssâ", "Idrīs" to "Idrîss", "aswadu" to "aswadou", "nafsun" to "nafsoune",
        "sukkarun" to "soukkaroune", "as-salāmu" to "as-salâmou", "wa-samiʿtu" to "wa-samiʿtou", "iswadda" to "iswadda",
    )

    @Test
    fun `un s doublé s'entend des deux côtés`() = check(
        "kasara" to "kassara", "kassara" to "kas-sara", "qiṣṣatun" to "qiṣ-ṣatoune", "liṣṣun" to "liṣ-ṣoune", "tajassasa" to "tadjas-sassa", "massa" to "mas-sa",
    )

    @Test
    fun `sh, j et leurs doubles`() = check(
        "ash-shamsu" to "ach-chamsou", "jamalun" to "djamaloune", "ḥājjun" to "ḥâddjoune", "as·halu" to "as·halou", "Jamīl" to "Djamîl", "Shams" to "Chams",
    )

    @Test
    fun `ay et aw ferment une syllabe`() = check(
        "baytun" to "baïtoune", "yawmun" to "yaoumoune", "shayʾun" to "chaïʾoune", "aw" to "aou", "kay" to "kaï", "ayyāmun" to "aïyâmoune", "awwalu" to "awwalou",
        "ṭāwilatun" to "ṭâwilatoune", "ghāyatun" to "ghâyatoune", "sayyāratun" to "saïyâratoune",
    )

    @Test
    fun `une phrase garde ses tirets et sa ponctuation`() = check(
        "hādhā kitābun." to "hâdhâ kitâboune.", "wa-min ʿinda l-mudīri" to "wa-mine ʿine-da l-moudîri", "anta, antumā" to "ane-ta, ane-toumâ",
        "naḥwu « ghulāmu zaydin »" to "naḥwou « ghoulâmou zaïdine »", "Ājurrūm" to "Âdjourroûm", "" to "",
    )
}
