plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.compose") version "1.10.2"
    id("org.jetbrains.kotlin.plugin.compose")
}
dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material)
    implementation(compose.material3)
    implementation(compose.materialIconsExtended)
}
kotlin { jvmToolchain(17) }
compose.desktop {
    application {
        mainClass = "com.promptyar.desktop.MainKt"
        nativeDistributions {
            targetFormats(org.jetbrains.compose.desktop.application.dsl.TargetFormat.Exe, org.jetbrains.compose.desktop.application.dsl.TargetFormat.Msi)
            packageName = "PROMPTYAR"
            packageVersion = "1.0.0"
            description = "Professional prompt creation and management assistant"
            vendor = "PROMPTYAR"
        }
    }
}
