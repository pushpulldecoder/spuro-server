import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

application {
    mainClass = "sh.recompile.spuro.ApplicationKt"
}

group = "sh.recompile"
version = "0.0.1"

plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.ktor)
    alias(libs.plugins.kotlin.plugin.serialization)
//    alias(libs.plugins.kotlinx.rpc.plugin)
    alias(libs.plugins.com.gradleup.shadow)
    alias(libs.plugins.org.flywaydb)
    alias(libs.plugins.di.metro)
//    alias(libs.plugins.io.kotest)
}

ktor {
    docker {
        jreVersion.set(JavaVersion.VERSION_22)
        localImageName.set("spuro-server")
        imageTag.set("0.0.1-preview")

        portMappings.set(
            listOf(
                io.ktor.plugin.features.DockerPortMapping(
                    80,
                    8080,
                    io.ktor.plugin.features.DockerPortMappingProtocol.TCP
                )
            )
        )
    }
}

//kotlin {
//    compilerOptions {
//        freeCompilerArgs.add("-Xexplicit-context-arguments")
//    }
//}

dependencies {
//    implementation(project(":core"))
//    implementation(libs.ktor.server.task.scheduling.core)
//    implementation(libs.ktor.server.task.scheduling.redis)
//    implementation(libs.ktor.server.task.scheduling.mongodb)
//    implementation(libs.ktor.server.task.scheduling.jdbc)

//    api(libs.kotlinx.rpc.krpc.serialization.json)
//    api(libs.kotlinx.rpc.core)


//    Coroutine
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.reactor)

//    Arrow kt
//    implementation(libs.arrow.core)
//    implementation(libs.arrow.fx.coroutines)

//    Ktor
    implementation(libs.ktor.server.core)
    implementation(libs.ktor.server.netty)
    implementation(libs.ktor.server.websockets)
    implementation(libs.ktor.serialization.kotlinx.json)
    implementation(libs.ktor.server.content.negotiation)
    implementation(libs.ktor.server.metrics)
    implementation(libs.ktor.server.call.logging)
    implementation(libs.ktor.server.host.common)
    implementation(libs.ktor.server.status.pages)
    implementation(libs.ktor.server.auth)
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.apache)
    implementation(libs.ktor.server.auth.jwt)
    implementation(libs.ktor.server.auth.api.key)
    implementation(libs.ktor.server.caching.headers)
    implementation(libs.ktor.server.default.headers)
    implementation(libs.ktor.server.forwarded.headers)
    implementation(libs.ktor.server.cors)
    implementation(libs.ktor.server.conditional.headers)
    implementation(libs.ktor.server.compression)
    implementation(libs.ktor.server.compression.zstd)
    implementation(libs.ktor.server.resources)
    implementation(libs.ktor.server.request.validation)
    implementation(libs.ktor.server.swagger)
    implementation(libs.ktor.server.openapi)
    implementation(libs.ktor.server.routing.openapi)
    implementation(libs.ktor.server.swagger.codegen.generators)

    implementation(libs.ktor.client)
    implementation(libs.ktor.client.content.negotiation)

//    Exposed
    implementation(libs.postgresql)
    implementation(libs.h2)
    implementation(libs.postgis.postgis)
    implementation(libs.net.postgis.jdbc)

//    Database
    implementation(libs.exposed.core)
    implementation(libs.exposed.jdbc)
    implementation(libs.exposed.dao)
    implementation(libs.exposed.migration.core)
    implementation(libs.exposed.migration.jdbc)
    implementation(libs.exposed.kotlin.datetime)
    implementation(libs.hikari)
    implementation(libs.org.flyway)

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.junit.jupiter.api)
    testImplementation(libs.junit.jupiter.params)
    testImplementation(libs.junit.jupiter.engine)
    testImplementation(libs.junit.platform.launcher)
    testImplementation(libs.mockk)
//    testImplementation(libs.assertj.arrow.core)


    runtimeOnly(libs.org.flyway.postgresql)

    implementation(libs.locationtech.jts)

//    Logging
    implementation(libs.io.klogging)
    implementation(libs.io.klogging.slf4j)

//    STD
    implementation(libs.com.google.guava)

//    Scheduler
    implementation(libs.quartz.scheduler)
    implementation(libs.org.jobrunr)
    implementation(libs.org.jobrunr.kotlin)

//    Email
    implementation(libs.apache.email.parent)
    implementation(libs.apache.email.javax)

//    Gpx
    implementation(libs.jenetics.jpx)
    implementation(libs.spatialk.geojson)
    implementation(libs.spatialk.turf)
//    implementation(libs.geojson4j)

    implementation(libs.clikt.parser)

//    Image manipulation
    implementation(libs.image.scrimage)
    implementation(libs.image.kim)

//    Xml parser
    implementation(libs.parser.ksoup)

//    implementation(libs.kotlinx.rpc.krpc.ktor.client)
//    implementation(libs.kotlinx.rpc.krpc.ktor.server)

//    implementation(libs.logback.classic)
    implementation(libs.ktor.server.config.yaml)
    testImplementation(libs.ktor.server.test.host)
//    testImplementation(libs.kotlin.test.junit)
    testImplementation(libs.kotlin.test)

//    testImplementation(libs.io.kotest.assertions)
//    testImplementation(libs.io.kotest.property)
//    testImplementation(libs.io.kotest.runner.junit5)
}

configurations.all {
    exclude("ch.qos.logback")
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}

// TODO: Gradle doesn't generate accessors for this use case, so we can't call `tasks.shadowJar` directly like the other examples.
tasks.named<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar>("shadowJar") {
    manifest {
        // Optionally, set the main class for the shadowed JAR.
        attributes["Main-Class"] = "sh.recompile.spuro.application.ApplicationKt"
        mergeServiceFiles {
            include("META-INF/services/**")
            duplicatesStrategy = DuplicatesStrategy.INCLUDE
        }
    }
}
val compileKotlin: KotlinCompile by tasks
compileKotlin.compilerOptions {
    freeCompilerArgs.set(listOf("-XXLanguage:+ContextParameters"))
}