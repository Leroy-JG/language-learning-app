import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

// Numéro de version : fourni par la CI (numéro du build), 1 en local.
val buildNumber = (findProperty("versionCode") as String?)?.toIntOrNull() ?: 1

// Signature : la CI déchiffre la clé (signing/release.keystore.enc) et donne son chemin et son mot de passe.
// Sans eux, l'APK de release est signé avec la clé de debug (installation de test seulement).
val signingKeystore: String? = System.getenv("SIGNING_KEYSTORE")
val signingPassphrase: String? = System.getenv("SIGNING_PASSPHRASE")
val hasReleaseKey = !signingKeystore.isNullOrBlank() && !signingPassphrase.isNullOrBlank()

// « Loura essai » (tools/version_essai.py) : une version qui s'installe à côté de la vraie, sans toucher à sa progression, pour essayer
// une nouveauté quand GitHub ne peut pas compiler. La valeur est le dossier de ses fichiers (allégés). Jamais donné par la CI.
val trialAssets = findProperty("essai") as String?

android {
    namespace = "io.github.leroyjg.arabe"
    compileSdk = 35

    defaultConfig {
        applicationId = "io.github.leroyjg.arabe"
        minSdk = 26
        targetSdk = 35
        versionCode = buildNumber
        versionName = "0.1.$buildNumber"
        if (trialAssets != null) applicationIdSuffix = ".essai"
        manifestPlaceholders["appName"] = if (trialAssets != null) "Loura essai" else "@string/app_name"
    }

    // Les fichiers des sons et des cours sont lus par morceaux directement dans l'APK : ils ne doivent pas y être compressés
    // (contrôlé par la CI, tâche checkApk).
    androidResources {
        noCompress += listOf("sons", "cours")
        // L'app est en français : les textes des bibliothèques (lus par l'aide vocale du téléphone) ne sont gardés qu'en
        // français et en arabe, avec l'anglais par défaut, au lieu de 75 langues.
        localeFilters += listOf("fr", "ar")
    }

    // Les fichiers embarqués ne viennent plus directement de src/main/assets : voir PrepareAssets, plus bas.
    sourceSets.getByName("main").assets.setSrcDirs(emptyList<File>())

    signingConfigs {
        if (hasReleaseKey) {
            create("release") {
                storeFile = file(signingKeystore!!)
                storePassword = signingPassphrase
                keyAlias = "arabe"
                keyPassword = signingPassphrase
            }
        }
    }

    buildTypes {
        release {
            // Retire du paquet le code des bibliothèques dont l'app ne se sert jamais (docs/poids.md).
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android.txt"), "proguard-rules.pro")
            signingConfig = if (hasReleaseKey) signingConfigs.getByName("release") else signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

/**
 * Prépare les fichiers embarqués dans l'APK : ceux de src/main/assets, les 28 501 sons étant rangés dans un seul fichier, sans
 * leur emballage répété (docs/poids.md). L'outil relit chaque son rangé et arrête la compilation si un seul a changé.
 */
abstract class PrepareAssets @Inject constructor(private val processes: ExecOperations) : DefaultTask() {
    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val source: DirectoryProperty

    @get:Classpath
    abstract val tools: ConfigurableFileCollection

    @get:OutputDirectory
    abstract val output: DirectoryProperty

    @TaskAction
    fun prepare() {
        processes.javaexec {
            classpath = tools
            mainClass.set("io.github.leroyjg.arabe.tools.ContentToolKt")
            jvmArgs("-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8")
            args("app-assets", source.get().asFile.path, output.get().asFile.path)
        }
    }
}

// Les outils de core/, lancés pendant la compilation.
val contentTools: Configuration by configurations.creating {
    isCanBeConsumed = false
    attributes { attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME)) }
}

val prepareAssets = tasks.register<PrepareAssets>("prepareAssets") {
    description = "Prépare les fichiers embarqués dans l'APK (docs/poids.md)."
    source.set(trialAssets?.let { file(it) } ?: file("src/main/assets"))
    tools.from(contentTools)
}

androidComponents {
    onVariants { variant -> variant.sources.assets?.addGeneratedSourceDirectory(prepareAssets, PrepareAssets::output) }
}

// Schéma de la base exporté à chaque build : il sert à écrire et tester les migrations.
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation("io.github.leroyjg.arabe:core:1.0")
    contentTools("io.github.leroyjg.arabe:core:1.0")

    implementation(libs.androidx.core.ktx)
    // Installe le profil de démarrage (src/main/baseline-prof.txt) même quand l'APK est installé à la main.
    implementation(libs.androidx.profileinstaller)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(kotlin("test"))
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)

    // Captures d'écran de l'app (Robolectric + Roborazzi, tests JUnit 4) : voir CapturesTest.
    testImplementation(libs.junit4)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testRuntimeOnly(libs.junit.vintage.engine)
}

// Les captures d'écran (lentes : elles lancent l'app entière) ne tournent qu'avec -Pcaptures=true.
val captures = providers.gradleProperty("captures").map { it == "true" }.getOrElse(false)

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    testLogging {
        events("failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
    if (captures) {
        systemProperty("roborazzi.test.record", "true")
        // Les messages du test (une capture qui échoue dit pourquoi) s'affichent dans le journal de la CI.
        testLogging.setShowStandardStreams(true)
        maxHeapSize = "3g"
    } else {
        exclude("**/CapturesTest*")
    }
}
