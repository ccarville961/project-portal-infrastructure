/*
 * Copyright (c) 2026 Callum Carville Portal Infrastructure Template
 * This project provides a reusable, modular, and extensible AWS CDK v2 infrastructure platform designed for secure multi-brand portal deployments.
 *
 * The platform is intended to support isolated staging and production environments, infrastructure standardisation, environment configuration
 * management, scalable network architecture, secure database provisioning, application hosting, object storage integrations, event-driven processing,
 * and CI/CD deployment automation through GitHub Actions.
 *
 * This repository is licensed under the MIT License and is intended for open-source usage, modification, extension, and redistribution.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS
 * OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE, AND NON-INFRINGEMENT.
 */

plugins {
    kotlin("jvm") version "1.9.24"
    id("application")
}

group = "com.projectportal.infrastructure"
version = "1.0.0"

repositories {
    mavenCentral()
}

val cdkVersion = "2.196.0"

dependencies {
    implementation("software.amazon.awscdk:aws-cdk-lib:$cdkVersion")
    implementation("software.constructs:constructs:10.4.2")
    implementation("org.yaml:snakeyaml:2.2")

    implementation(kotlin("stdlib"))

    testImplementation(kotlin("test"))
}

application {
    mainClass.set("com.projectportal.infrastructure.AppKt")
}

val kotlinBanner = file("build-config/banner.txt").readText().trimEnd() + "\n\n"
val yamlBanner = file("build-config/banner-hash.txt").readText().trimEnd() + "\n\n"

fun applyBannerToFile(file: File, banner: String) {
    val original = file.readText()

    val withoutExistingBanner = original.replaceFirst(
        Regex("""(?s)^\s*(/\*.*?\*/|# Copyright.*?(?:\R\R|\z))\s*"""),
        "",
    )

    file.writeText(banner + withoutExistingBanner.trimStart())
}

tasks.register("applyCopyrightBanners") {
    group = "formatting"
    description = "Applies copyright banners to Kotlin, Gradle Kotlin, and YAML files."

    doLast {
        fileTree("src/main/kotlin") {
            include("**/*.kt")
        }.forEach {
            applyBannerToFile(it, kotlinBanner)
        }

        fileTree(".") {
            include("*.gradle.kts")
        }.forEach {
            applyBannerToFile(it, kotlinBanner)
        }

        fileTree("brands") {
            include("**/*.yml", "**/*.yaml")
        }.forEach {
            applyBannerToFile(it, yamlBanner)
        }
    }
}

tasks.test {
    useJUnitPlatform()
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}
