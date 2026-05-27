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

package com.projectportal.infrastructure.sns.component

import com.projectportal.infrastructure.sns.context.SnsContext
import software.amazon.awscdk.Stack
import software.amazon.awscdk.Tags
import software.amazon.awscdk.services.sns.Topic
import software.amazon.awscdk.services.sns.subscriptions.EmailSubscription

class SnsComponent(
    stack: Stack,
    id: String,
    context: SnsContext,
) {
    val alertTopic: Topic =
        Topic.Builder.create(stack, "${id}AlertTopic")
            .topicName("${context.brand}-${context.environment}-alerts")
            .displayName("${context.brand}-${context.environment}-infrastructure-alerts")
            .build()

    init {
        if (context.enableEmailAlerts) {
            alertTopic.addSubscription(
                EmailSubscription(context.alertEmail),
            )
        }

        Tags.of(alertTopic).add("Brand", context.brand)
        Tags.of(alertTopic).add("Environment", context.environment)
        Tags.of(alertTopic).add("ManagedBy", "CDK")
        Tags.of(alertTopic).add("Project", "PortalInfrastructure")
    }
}
