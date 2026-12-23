package lab

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import java.io.File

/** Les variantes de design à l'essai (atelier seulement, pas dans l'app). Réglées par « v.clé=valeur » dans le nom de la scène. */
object Essai {
    var texte = ""; var titre = ""; var couleurs = ""; var bouton = ""; var barre = ""; var images = ""; var correction = ""; var blocs = ""; var medaillon = ""
    fun raz() { texte = ""; titre = ""; couleurs = ""; bouton = ""; barre = ""; images = ""; correction = ""; blocs = ""; medaillon = "" }
    fun regle(o: String) {
        val (k, v) = o.removePrefix("v.").split('=')
        when (k) {
            "texte" -> texte = v; "titre" -> titre = v; "couleurs" -> couleurs = v; "bouton" -> bouton = v; "barre" -> barre = v
            "images" -> images = v; "correction" -> correction = v; "blocs" -> blocs = v; "medaillon" -> medaillon = v
            else -> error("variante inconnue : $k")
        }
    }
    private const val P = "/tmp/claude-0/s/371909457787/scratchpad/polices/ttf"
    private fun f(n: String, w: FontWeight) = Font(File("$P/$n.ttf"), w)
    private val demi by lazy { FontFamily(f("noto-naskh-arabic-600", FontWeight.Normal), f("noto-naskh-arabic-700", FontWeight.Bold)) }
    private val moyen by lazy { FontFamily(f("noto-naskh-arabic-500", FontWeight.Normal), f("noto-naskh-arabic-700", FontWeight.Bold)) }
    private val sche by lazy { FontFamily(f("scheherazade-new-500", FontWeight.Normal), f("scheherazade-new-700", FontWeight.Bold)) }
    private val bhai by lazy { FontFamily(f("baloo-bhaijaan-2-500", FontWeight.Normal), f("baloo-bhaijaan-2-700", FontWeight.Bold)) }
    private val amiri by lazy { FontFamily(f("amiri-400", FontWeight.Normal), f("amiri-700", FontWeight.Bold)) }
    private fun famille(n: String): FontFamily? = when (n) { "demi" -> demi; "moyen" -> moyen; "sche" -> sche; "bhai" -> bhai; "amiri" -> amiri; else -> null }
    fun texteFamille(): FontFamily? = famille(texte)
    fun titreFamille(): FontFamily? = famille(titre) ?: famille(texte)
    /** Corps apparent : chaque écriture est réglée pour paraître de la même taille que celle d'aujourd'hui. */
    private fun k(n: String) = when (n) { "sche" -> 1.12f; "bhai" -> 0.90f; "amiri" -> 1.06f; else -> 1f }
    fun texteEchelle() = k(texte)
    fun titreEchelle() = if (titre.isNotEmpty()) k(titre) else k(texte)
}
