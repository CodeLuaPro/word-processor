plugins {
    id("java")
    pmd
    java
    // application? do plugins need to be applications?
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

group = "edu.curtin"

repositories {
    mavenCentral()
}

pmd {
    setConsoleOutput(true)
    toolVersion = "7.26.0"
    rulesMinimumPriority = 5
    ruleSets = listOf()
    ruleSetFiles = files("saed-pmd-rules.xml")
}

dependencies {
    implementation(project(":API"))
}

tasks.withType<JavaCompile> {
    options.compilerArgs.add("-Xlint:all,-serial")
}

tasks.withType<Jar> {
    manifest {
        attributes(
            "Texteditor-Plugin-Main-Class" to "edu.curtin.PluginMain"
        )
    }
}
