package io.github.leroyjg.arabe.tools

import io.github.leroyjg.arabe.conjugation.Conjugations
import io.github.leroyjg.arabe.content.Audio
import io.github.leroyjg.arabe.content.AudioNeed
import io.github.leroyjg.arabe.content.ContentIssue
import io.github.leroyjg.arabe.content.ContentLoader
import io.github.leroyjg.arabe.content.Course
import io.github.leroyjg.arabe.content.FileContentSource
import io.github.leroyjg.arabe.content.Validator
import io.github.leroyjg.arabe.reading.ReadingCourse
import io.github.leroyjg.arabe.reading.ReadingLoader
import io.github.leroyjg.arabe.reading.ReadingValidator
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.system.exitProcess

/**
 * Outil en ligne de commande sur le contenu (utilisé par Gradle et la CI) :
 *   validate <dossier content>               valide tous les cours
 *   audio-manifest <dossier content> <sortie> liste les audios attendus (pour tools/generate_audio.py)
 *   app-assets <dossier assets> <sortie>     prépare les fichiers embarqués dans l'APK (sons rangés)
 *   check-apk <fichier apk> <dossier assets> vérifie qu'un APK contient exactement ces fichiers
 */
fun main(args: Array<String>) {
    when (args.firstOrNull()) {
        "validate" -> exitProcess(validate(File(args[1])))
        "audio-manifest" -> exitProcess(audioManifest(File(args[1]), File(args[2])))
        "app-assets" -> AppAssets.prepare(File(args[1]), File(args[2]))
        "check-apk" -> {
            val problems = AppAssets.check(File(args[1]), File(args[2]))
            problems.take(20).forEach { println("ERREUR $it") }
            if (problems.isNotEmpty()) println("${problems.size} erreur(s) dans ${args[1]}")
            exitProcess(if (problems.isEmpty()) 0 else 1)
        }
        else -> {
            System.err.println("usage : validate <content> | audio-manifest <content> <sortie.json> | app-assets <assets> <sortie> | check-apk <apk> <assets>")
            exitProcess(2)
        }
    }
}

/** Dossiers des cours : ceux qui contiennent un course.json. */
private fun courseDirs(content: File): List<String> =
    content.listFiles().orEmpty().filter { File(it, "course.json").isFile }.map { it.name }.sorted()

private fun audioRoot(content: File): File = File(content.parentFile, Audio.DIR)

private fun validate(content: File): Int {
    val audioRoot = audioRoot(content)
    val audioExists: ((String) -> Boolean)? =
        if (audioRoot.isDirectory) { path -> File(content.parentFile, path).isFile } else null
    var failed = false
    val courses = courseDirs(content)
    if (courses.isEmpty()) {
        println("ERREUR aucun cours dans $content")
        return 1
    }
    for (dir in courses) {
        val report = Validator(FileContentSource(content), audioExists).validate(dir)
        println("Cours « $dir » : ${report.itemCount} éléments, ${report.screenCount} écrans, ${report.audioNeeds} audios attendus")
        println("  écrans par type : ${report.screensByType}")
        report.warnings.forEach { println("  AVERTISSEMENT $it") }
        report.errors.forEach { println("  ERREUR $it") }
        println(if (report.ok) "  OK" else "  ${report.errors.size} erreur(s)")
        failed = failed || !report.ok
        failed = validateConjugations(content, dir, audioExists) || failed
        failed = validateReading(content, dir, audioExists) || failed
    }
    // Les audios qui ne servent plus (mot corrigé ou retiré) alourdissent l'APK : on les signale.
    val files = audioRoot.listFiles()?.filter { it.isFile }?.map { it.name }.orEmpty()
    if (files.isNotEmpty()) {
        val expected = courses.flatMap { dir ->
            val course = ContentLoader(FileContentSource(content)).load(dir).course ?: return@flatMap emptyList()
            recorded(content, dir, course).map { Audio.stem(Audio.path(course, it).removePrefix("${Audio.DIR}/")) }
        }.toSet()
        val extra = files.filterNot { Audio.stem(it) in expected }.sorted()
        if (extra.isNotEmpty()) println("  AVERTISSEMENT ${extra.size} audio(s) qui ne servent plus (tools/generate_audio.py --nettoyer), ex. ${extra.take(3)}")
    }
    return if (failed) 1 else 0
}

/** Tous les audios à enregistrer d'un cours : ceux des leçons et les formes des tableaux de conjugaison. */
private fun recorded(content: File, dir: String, course: Course): Set<AudioNeed> {
    val conjugations = Conjugations.load(FileContentSource(content), dir, mutableListOf())
    return Audio.recorded(course) + conjugations?.let { Conjugations.recorded(it, course) }.orEmpty()
}

/** Les tableaux du module de conjugaison (`<cours>/conjugaison.json`), s'il y en a : renvoie true en cas d'erreur. */
private fun validateConjugations(content: File, dir: String, audioExists: ((String) -> Boolean)?): Boolean {
    val issues = mutableListOf<ContentIssue>()
    val file = Conjugations.load(FileContentSource(content), dir, issues) ?: return issues.isNotEmpty().also { issues.forEach { println("  ERREUR $it") } }
    val course = ContentLoader(FileContentSource(content)).load(dir).course ?: return true
    issues += Conjugations.validate(file, course)
    println("  Conjugaison : ${file.verbs.size} verbes")
    issues.forEach { println("  ERREUR $it") }
    if (audioExists != null) {
        val missing = Conjugations.recorded(file, course).filterNot { need -> Audio.variants(Audio.path(course, need)).any(audioExists) }
        if (missing.isNotEmpty()) {
            println("  AVERTISSEMENT ${missing.size} forme(s) sans audio, lues par la voix du téléphone (tools/generate_audio.py), ex. ${missing.take(3).map { it.text }}")
        }
    }
    return issues.isNotEmpty()
}

/** Le cours « L'alphabet arabe », qui emprunte ses mots au cours [dir] : renvoie true en cas d'erreur. */
private fun validateReading(content: File, dir: String, audioExists: ((String) -> Boolean)?): Boolean {
    if (!File(content, ReadingCourse.DIR).isDirectory) return false
    val loader = ReadingLoader(FileContentSource(content))
    val reading = loader.load()
    val words = ContentLoader(FileContentSource(content)).load(dir).course ?: return true
    val exists = audioExists ?: { true }
    val wordAudio: (String) -> Boolean = { text -> Audio.variants(Audio.path(words, AudioNeed(text, words.file.defaultVoice))).any(exists) }
    val issues = loader.issues + reading?.let { ReadingValidator(it, exists, wordAudio).validate() }.orEmpty()
    println("Cours « L'alphabet arabe » : ${reading?.lessons?.size ?: 0} leçons, ${reading?.lessons?.sumOf { it.screens.size } ?: 0} écrans, ${reading?.deck?.cards?.size ?: 0} cartes")
    issues.forEach { println("  ERREUR $it") }
    println(if (issues.isEmpty() && reading != null) "  OK" else "  ${issues.size} erreur(s)")
    return issues.isNotEmpty() || reading == null
}

@Serializable
private data class ManifestEntry(
    val file: String,
    val provider: String,
    val voice: String,
    val rate: String,
    val text: String,
)

private fun audioManifest(content: File, out: File): Int {
    val entries = mutableListOf<ManifestEntry>()
    for (dir in courseDirs(content)) {
        val load = ContentLoader(FileContentSource(content)).load(dir)
        val course = load.course
        if (course == null || load.issues.isNotEmpty()) {
            load.issues.forEach { System.err.println("ERREUR $it") }
            return 1
        }
        for (need in recorded(content, dir, course)) {
            val voice = course.voice(need.voiceKey)
            entries += ManifestEntry(Audio.path(course, need), voice.provider, voice.name, voice.rate, need.text)
        }
    }
    out.parentFile?.mkdirs()
    val json = Json { prettyPrint = true }
    out.writeText(json.encodeToString(entries.distinctBy { it.file }.sortedBy { it.file }) + "\n")
    println("${entries.size} audios listés dans $out")
    return 0
}
