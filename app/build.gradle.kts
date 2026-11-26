plugins {
    alias(libs.plugins.kotlin.jvm)
    application
}

application {
    mainClass.set("kfd.RepoAnalyzerCliKt")
}

kotlin {
    jvmToolchain(25)
}

dependencies {
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
}

tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
    }
}
