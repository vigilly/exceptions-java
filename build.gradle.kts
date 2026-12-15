import com.vanniktech.maven.publish.JavaLibrary
import com.vanniktech.maven.publish.JavadocJar
import com.vanniktech.maven.publish.SourcesJar

plugins {
    `java-library`
    // Publishes to Maven Central through the Sonatype Central Portal, with signing.
    id("com.vanniktech.maven.publish") version "0.37.0"
}

group = "dev.vigilly"
// release-please owns version.txt and bumps it in its release PR.
version = file("version.txt").readText().trim()
description = "Vigilly exceptions client for Java — a branded wrapper around the MIT-licensed sentry-java SDK."

repositories {
    mavenCentral()
}

val sentryVersion = "8.46.0"
val junitVersion = "5.11.3"

dependencies {
    // We wrap (depend on) the MIT-licensed Sentry Java SDK and expose a branded dev.vigilly API.
    api("io.sentry:sentry:$sentryVersion")

    testImplementation(platform("org.junit:junit-bom:$junitVersion"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<JavaCompile>().configureEach {
    // Compile to Java 17 bytecode using whatever JDK runs Gradle (>= 17).
    options.release.set(17)
    options.encoding = "UTF-8"
}

tasks.withType<Javadoc>().configureEach {
    options.encoding = "UTF-8"
}

tasks.test {
    useJUnitPlatform()
    // Lets a test check that Vigilly.VERSION matches the published version.
    systemProperty("vigilly.buildVersion", project.version.toString())
}

mavenPublishing {
    configure(
        JavaLibrary(
            javadocJar = JavadocJar.Javadoc(),
            sourcesJar = SourcesJar.Sources(),
        )
    )

    // Uploads to the Central Portal. The publish workflow runs
    // `publishAndReleaseToMavenCentral`, which also releases the validated deployment.
    publishToMavenCentral()

    // Maven Central requires signed artifacts. The key is read from the
    // signingInMemoryKey / signingInMemoryKeyPassword Gradle properties
    // (ORG_GRADLE_PROJECT_* env vars in CI). Plain `build` never signs.
    signAllPublications()

    coordinates("dev.vigilly", "exceptions-java", version.toString())

    pom {
        name.set("Vigilly Exceptions Client for Java")
        description.set(project.description)
        inceptionYear.set("2026")
        url.set("https://github.com/vigilly/exceptions-java")
        licenses {
            license {
                name.set("MIT License")
                url.set("https://opensource.org/licenses/MIT")
                distribution.set("repo")
            }
        }
        developers {
            developer {
                id.set("vigilly")
                name.set("Vigilly")
                url.set("https://vigilly.dev")
            }
        }
        scm {
            url.set("https://github.com/vigilly/exceptions-java")
            connection.set("scm:git:https://github.com/vigilly/exceptions-java.git")
            developerConnection.set("scm:git:ssh://git@github.com/vigilly/exceptions-java.git")
        }
    }
}
