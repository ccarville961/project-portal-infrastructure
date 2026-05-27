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

package com.projectportal.infrastructure.sqs.component

import com.projectportal.infrastructure.sqs.context.SqsContext
import software.amazon.awscdk.Duration
import software.amazon.awscdk.RemovalPolicy
import software.amazon.awscdk.Stack
import software.amazon.awscdk.Tags
import software.amazon.awscdk.services.sqs.DeadLetterQueue
import software.amazon.awscdk.services.sqs.Queue

class SqsComponent(
    stack: Stack,
    id: String,
    context: SqsContext,
) {
    val deadLetterQueue: Queue =
        Queue.Builder.create(stack, "${id}UploadDeadLetterQueue")
            .queueName("${context.brand}-${context.environment}-upload-dlq")
            .retentionPeriod(Duration.days(14))
            .removalPolicy(
                if (context.environment == "production") {
                    RemovalPolicy.RETAIN
                } else {
                    RemovalPolicy.DESTROY
                },
            )
            .build()

    val uploadQueue: Queue =
        Queue.Builder.create(stack, "${id}UploadQueue")
            .queueName("${context.brand}-${context.environment}-upload-events")
            .visibilityTimeout(Duration.seconds(context.visibilityTimeoutSeconds))
            .retentionPeriod(Duration.days(context.retentionDays))
            .deadLetterQueue(
                DeadLetterQueue.builder()
                    .queue(deadLetterQueue)
                    .maxReceiveCount(context.maxReceiveCount)
                    .build(),
            )
            .removalPolicy(
                if (context.environment == "production") {
                    RemovalPolicy.RETAIN
                } else {
                    RemovalPolicy.DESTROY
                },
            )
            .build()

    init {
        listOf(uploadQueue, deadLetterQueue).forEach {
            Tags.of(it).add("Brand", context.brand)
            Tags.of(it).add("Environment", context.environment)
            Tags.of(it).add("ManagedBy", "CDK")
            Tags.of(it).add("Project", "PortalInfrastructure")
        }
    }
}
