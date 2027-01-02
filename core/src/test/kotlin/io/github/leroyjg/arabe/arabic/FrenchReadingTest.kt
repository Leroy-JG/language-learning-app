package io.github.leroyjg.arabe.arabic

import kotlin.test.Test
import kotlin.test.assertEquals

class FrenchReadingTest {
    private fun check(vararg pairs: Pair<String, String>) = pairs.forEach { (translit, french) -> assertEquals(french, FrenchReading.of(translit)) }

    @Test
    fun `la damma se lit ou, et le tanwin s'entend`() = check(
        "kitābun" to "kitāboune", "kutubun" to "koutouboune", "kitāban" to "kitābane", "kitābin" to "kitābine", "man" to "mane", "ʿan" to "ʿane", "min" to "mine",
        "mudarrisūna" to "moudarrissoūna", "ibnun" to "ibnoune",
    )

    @Test
    fun `un n qui ferme une syllabe s'entend, un n doublé suffit`() = check(
        "bintun" to "bine-toune", "anta" to "ane-ta", "minhu" to "mine-hou", "ʿinda" to "ʿine-da", "insānun" to "ine-sānoune", "ẓanantu" to "ḍḥanane-tou",
        "kuntu" to "kountou", "inna" to "inna", "jannatun" to "djannatoune", "an-najmu" to "ane-nadjmou", "al-anʿāmu" to "al-ane-ʿāmou",
    )

    @Test
    fun `un t s'entend au bout d'un mot`() = check(
        "laysat" to "laïssate", "kharajat" to "kharadjate", "at-tīnu" to "at-tīnou", "qultum" to "qoultoum",
    )

    @Test
    fun `un s seul entre deux voyelles se lirait z`() = check(
        "madrasatun" to "madrassatoune", "mudarrisun" to "moudarrissoune", "rasūlun" to "rassoūloune", "qaysun" to "qaïssoune", "qawsun" to "qaoussoune",
        "qamīṣun" to "qamīṣṣoune", "Yūsuf" to "Yoūssouf", "ʿĪsā" to "ʿĪssā", "Idrīs" to "Idrīss", "aswadu" to "aswadou", "nafsun" to "nafsoune",
        "sukkarun" to "soukkaroune", "as-salāmu" to "as-salāmou", "wa-samiʿtu" to "wa-samiʿtou", "iswadda" to "iswadda",
    )

    @Test
    fun `un s doublé s'entend des deux côtés`() = check(
        "kasara" to "kassara", "kassara" to "kas-sara", "qiṣṣatun" to "qiṣ-ṣatoune", "liṣṣun" to "liṣ-ṣoune", "tajassasa" to "tadjas-sassa", "massa" to "mas-sa",
    )

    @Test
    fun `sh, j et leurs doubles`() = check(
        "ash-shamsu" to "ach-chamsou", "jamalun" to "djamaloune", "ḥājjun" to "ḥāddjoune", "as·halu" to "as·halou", "Jamīl" to "Djamīl", "Shams" to "Chams",
    )

    @Test
    fun `les lettres lourdes portent un point, sous chaque lettre de leur son`() = check(
        "ṣadīqun" to "ṣadīqoune", "ṭālibun" to "ṭāliboune", "ḍayfun" to "ḍaïfoune", "ẓahrun" to "ḍḥahroune", "aẓ-ẓuhru" to "aḍḥ-ḍḥouhrou", "Ẓāfir" to "Ḍḥāfir",
        "yaḍḥaku" to "yaḍ·ḥakou", "dhahabun" to "dhahaboune",
    )

    @Test
    fun `ay et aw ferment une syllabe`() = check(
        "baytun" to "baïtoune", "yawmun" to "yaoumoune", "shayʾun" to "chaïʾoune", "aw" to "aou", "kay" to "kaï", "ayyāmun" to "aïyāmoune", "awwalu" to "awwalou",
        "ṭāwilatun" to "ṭāwilatoune", "ghāyatun" to "ghāyatoune", "sayyāratun" to "saïyāratoune",
    )

    @Test
    fun `une phrase garde ses tirets et sa ponctuation`() = check(
        "hādhā kitābun." to "hādhā kitāboune.", "wa-min ʿinda l-mudīri" to "wa-mine ʿine-da l-moudīri", "anta, antumā" to "ane-ta, ane-toumā",
        "naḥwu « ghulāmu zaydin »" to "naḥwou « ghoulāmou zaïdine »", "Ājurrūm" to "Ādjourroūm", "" to "",
    )
}
