plugins {
    `java-library`
    `maven-publish`
}

group = rootProject.group
version = rootProject.version

repositories {
    mavenLocal()
    mavenCentral()
    if (System.getenv("JITPACK") == "true") maven { url = uri("https://jitpack.io") }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
    withSourcesJar()
}

dependencies {
    val jitpackBuild = System.getenv("JITPACK") == "true"
    api(if (jitpackBuild)
        "com.github.eliezer-dev-software-enginner.megalodonte-android:megalodonte-base-android:0.1.1"
        else "megalodonte:megalodonte-base-android:1.0.0-beta")
    implementation(if (jitpackBuild) "com.github.eliezer-dev-software-enginner.pack-utilities:pack-formatters:v1.0.2"
        else "pack.utilities:pack-formatters:1.0.0")

    // Android API stubs for android.os.Handler; the device provides the real classes.
    compileOnly("com.google.android:android:4.1.1.4") { isTransitive = false }

    testImplementation(if (jitpackBuild) "com.github.eliezer-dev-software-enginner:megalodonte-theme:0.0.1"
        else "megalodonte:megalodonte-theme:1.0.0-beta")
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
