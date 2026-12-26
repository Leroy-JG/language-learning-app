import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.kotlin.serialization)
}

group = "io.github.leroyjg.arabe"
version = "1.0"

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        allWarningsAsErrors.set(true)
    }
}

dependencies {
    api(libs.kotlinx.serialization.json)
    // Chargement du cours en parallèle (ContentLoader.loadConcurrently).
    implementation(libs.kotlinx.coroutines.core)
    testImplementation(kotlin("test"))
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}

val contentDir = layout.projectDirectory.dir("../app/src/main/assets/content")

tasks.test {
    useJUnitPlatform()
    maxHeapSize = "1g"   // les tests chargent tout le cours plusieurs fois : les 512 Mo par défaut ne suffisent plus toujours
    systemProperty("contentDir", contentDir.asFile.absolutePath)
    inputs.dir(contentDir).withPropertyName("content")
    testLogging {
        events("failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}

// Valide tout le contenu des cours (le même code que celui qu'utilise l'app).
tasks.register<JavaExec>("validateContent") {
    group = "verification"
    description = "Valide le contenu des cours selon docs/content-format.md."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("io.github.leroyjg.arabe.tools.ContentToolKt")
    jvmArgs("-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8")
    args("validate", contentDir.asFile.absolutePath)
}

// Liste les audios attendus (texte, voix, fichier) pour tools/generate_audio.py.
tasks.register<JavaExec>("audioManifest") {
    group = "content"
    description = "Écrit build/audio-manifest.json : les audios que le contenu attend."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("io.github.leroyjg.arabe.tools.ContentToolKt")
    jvmArgs("-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8")
    args("audio-manifest", contentDir.asFile.absolutePath, layout.buildDirectory.file("audio-manifest.json").get().asFile.absolutePath)
}

// Contrôle l'APK qu'on s'apprête à publier : tous les sons et tous les textes y sont, identiques à ceux du dépôt.
// ./gradlew -p core checkApk -Papk=/chemin/loura.apk
tasks.register<JavaExec>("checkApk") {
    group = "verification"
    description = "Vérifie qu'un APK contient exactement les fichiers de app/src/main/assets (docs/poids.md)."
    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("io.github.leroyjg.arabe.tools.ContentToolKt")
    jvmArgs("-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8")
    args("check-apk", providers.gradleProperty("apk").getOrElse("loura.apk"), contentDir.asFile.parentFile.absolutePath)
}
