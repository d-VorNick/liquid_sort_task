plugins {
    java
    application
}

group = "org.task"
version = "1.0"

repositories {
    mavenCentral()
}

application {
    mainClass.set("org.task.Main")
}

tasks.withType<JavaExec> {
    environment["SOLVER_MAX_DEPTH"] = "50"
    environment["SOLVER_LOG_LEVEL"] = "FINE"
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}
