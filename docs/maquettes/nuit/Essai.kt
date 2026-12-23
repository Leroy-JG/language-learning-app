package lab

/** Les variantes des petits choix (atelier seulement). Réglées par « v.clé=valeur » dans le nom de la scène. */
object Essai {
    private val v = mutableMapOf<String, String>()
    fun raz() = v.clear()
    fun regle(o: String) { val (k, x) = o.removePrefix("v.").split('='); v[k] = x }
    operator fun get(k: String) = v[k] ?: ""
}
