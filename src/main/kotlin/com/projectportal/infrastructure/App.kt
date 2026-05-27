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


package com.projectportal.infrastructure

import com.projectportal.infrastructure.config.ConfigLoader
import com.projectportal.infrastructure.stacks.ApplicationStack
import com.projectportal.infrastructure.stacks.CoreStack
import com.projectportal.infrastructure.stacks.OperationsStack
import software.amazon.awscdk.App
import software.amazon.awscdk.Environment
import software.amazon.awscdk.StackProps

fun main() {
    val app = App()

    val brand = app.node.tryGetContext("brand").toString()
    val environment = app.node.tryGetContext("environment").toString()

    val config = ConfigLoader.load(brand, environment)

    val awsAccount =
        System.getenv("CDK_DEFAULT_ACCOUNT")
            ?: error("CDK_DEFAULT_ACCOUNT environment variable must be set before synth/deploy")

    val awsRegion =
        System.getenv("CDK_DEFAULT_REGION")
            ?: config.region

    val stackProps =
        StackProps.builder()
            .env(
                Environment.builder()
                    .account(awsAccount)
                    .region(awsRegion)
                    .build(),
            )
            .build()

    val coreStack =
        CoreStack(
            app,
            "${config.brand}-${config.environment}-core",
            config,
            stackProps,
        )

    val applicationStack =
        ApplicationStack(
            app,
            "${config.brand}-${config.environment}-application",
            config,
            coreStack,
            stackProps,
        )

    OperationsStack(
        app,
        "${config.brand}-${config.environment}-operations",
        config,
        coreStack,
        applicationStack,
        stackProps,
    )

    app.synth()
}
