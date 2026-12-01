rootProject.name = "disgust-components"
include(":desktop", ":desktop:icons", ":android")

// The showcase is opt-in: ordinary build/test/publication never configure it.
if (gradle.startParameter.taskNames.any {
        it.startsWith(":desktop:showcase:") || it.startsWith("desktop:showcase:")
    } || providers.gradleProperty("withUi").orNull == "true") {
    include(":desktop:showcase")
}
