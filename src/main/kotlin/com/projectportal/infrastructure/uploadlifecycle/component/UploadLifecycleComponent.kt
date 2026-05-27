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

package com.projectportal.infrastructure.uploadlifecycle.component

import com.projectportal.infrastructure.uploadlifecycle.context.UploadLifecycleContext
import software.amazon.awscdk.CfnOutput
import software.amazon.awscdk.Stack
import software.amazon.awscdk.Tags
import software.constructs.Construct

class UploadLifecycleComponent(
    scope: Construct,
    id: String,
    stack: Stack,
    context: UploadLifecycleContext,
) : Construct(scope, id) {
    init {
        Tags.of(this).add("Brand", context.brand)
        Tags.of(this).add("Environment", context.environment)
        Tags.of(this).add("ManagedBy", "CDK")
        Tags.of(this).add("Project", "PortalInfrastructure")

        CfnOutput.Builder.create(stack, "${id}UploadPrefix")
            .value(context.uploadPrefix)
            .description("Untrusted upload prefix")
            .build()

        CfnOutput.Builder.create(stack, "${id}CleanPrefix")
            .value(context.cleanPrefix)
            .description("Clean/approved file prefix")
            .build()

        CfnOutput.Builder.create(stack, "${id}QuarantinePrefix")
            .value(context.quarantinePrefix)
            .description("Quarantined file prefix")
            .build()

        CfnOutput.Builder.create(stack, "${id}AuditTableName")
            .value(context.auditTableName)
            .description("Upload audit table name")
            .build()
    }
}
