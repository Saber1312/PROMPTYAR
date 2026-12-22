plugins {
    kotlin("jvm") version "2.4.21"
    id("org.jetbrains.compose") version "1.10.2"
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21"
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
            description = "دستیار حرفه‌ای ساخت و مدیریت پرامپت"
            vendor = "PROMPTYAR"
        }
    }
}
