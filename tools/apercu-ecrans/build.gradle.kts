import org.jetbrains.kotlin.gradle.dsl.JvmTarget
plugins {
    id("org.jetbrains.kotlin.jvm") version "2.2.21"
    id("org.jetbrains.kotlin.plugin.compose") version "2.2.21"
    id("org.jetbrains.kotlin.plugin.serialization") version "2.2.21"
}
val cv = "1.7.3"
configurations.all {
    exclude(group = "androidx.annotation")
    exclude(group = "androidx.lifecycle")
    exclude(group = "org.jetbrains.androidx.lifecycle")
    exclude(group = "androidx.collection")
    exclude(group = "org.jetbrains.compose.annotation-internal")
}
dependencies {
    implementation("org.jetbrains.compose.runtime:runtime-desktop:$cv")
    implementation("org.jetbrains.compose.ui:ui-desktop:$cv")
    implementation("org.jetbrains.compose.foundation:foundation-desktop:$cv")
    implementation("org.jetbrains.compose.animation:animation-desktop:$cv")
    implementation("org.jetbrains.compose.material:material-icons-core-desktop:$cv")
    implementation("org.jetbrains.compose.material3:material3-desktop:$cv")
    implementation("org.jetbrains.compose.ui:ui-test-desktop:$cv")
    implementation(files("libs/collection-desktop.jar"))
    implementation("org.jetbrains.skiko:skiko-awt-runtime-linux-x64:0.8.18")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.9.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
}
kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }
java { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
val depot = projectDir.resolve("../..").canonicalPath
sourceSets {
    main {
        kotlin.setSrcDirs(listOf("remplacants", "src", "gen", "$depot/app/src/main/java", "$depot/core/src/main/kotlin"))
        resources.setSrcDirs(listOf<String>())
    }
}
kotlin.sourceSets.main {
    kotlin.exclude(
        "io/github/leroyjg/arabe/MainActivity.kt",
        "io/github/leroyjg/arabe/reminder/**",
        "io/github/leroyjg/arabe/tools/ContentTool.kt",
        "io/github/leroyjg/arabe/audio/**",
    )
}
tasks.register("cp") {
    val rc = configurations.named("runtimeClasspath")
    val out = sourceSets.main.get().output
    doLast { file("cp.txt").writeText((out.files + rc.get().files).joinToString(":")) }
}
