plugins {
    base
}

group = "disgust"
version = "1.0.0-beta"

val libraryProjects = listOf(":desktop", ":desktop:icons", ":android")

tasks.named("assemble") {
    dependsOn(libraryProjects.map { "$it:assemble" })
}

tasks.named("check") {
    dependsOn(libraryProjects.map { "$it:check" })
}

tasks.register("test") {
    group = "verification"
    description = "Runs the Desktop and Android library tests."
    dependsOn(libraryProjects.map { "$it:test" })
}

tasks.register("publishToMavenLocal") {
    group = "publishing"
    description = "Publishes all Disgust platform libraries to Maven Local."
    dependsOn(libraryProjects.map { "$it:publishToMavenLocal" })
}
