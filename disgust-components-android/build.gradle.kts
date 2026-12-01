plugins {
    `java-library`
    `maven-publish`
}

group = "disgust"
version = rootProject.version

repositories {
    mavenLocal()
    mavenCentral()
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
    withSourcesJar()
}

dependencies {
    api("megalodonte:megalodonte-base-android:1.0.0-beta")
    implementation("pack.utilities:pack-formatters:1.0.0")

    testImplementation("megalodonte:megalodonte-theme:1.0.0-beta")
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

val verifyAndroidDependencies = tasks.register("verifyAndroidDependencies") {
    doLast {
        configurations.runtimeClasspath.get().incoming.resolutionResult.allComponents.forEach { component ->
            val module = component.moduleVersion ?: return@forEach
            check(module.group != "org.openjfx") { "JavaFX must not be packaged in Android: $module" }
            check(!module.name.endsWith("-desktop")) { "Desktop artifact must not be packaged in Android: $module" }
        }
    }
}

tasks.named("check") {
    dependsOn(verifyAndroidDependencies)
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
            artifactId = "disgust-components-android"
        }
    }
}
