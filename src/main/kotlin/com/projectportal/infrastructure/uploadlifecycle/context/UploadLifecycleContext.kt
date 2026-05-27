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

package com.projectportal.infrastructure.uploadlifecycle.context

import com.projectportal.infrastructure.config.PortalConfig

data class UploadLifecycleContext(
    val brand: String,
    val environment: String,
    val uploadPrefix: String,
    val cleanPrefix: String,
    val quarantinePrefix: String,
    val auditTableName: String,
    val enableAuditRecords: Boolean,
) {
    companion object {
        fun from(config: PortalConfig): UploadLifecycleContext {
            return UploadLifecycleContext(
                brand = config.brand,
                environment = config.environment,
                uploadPrefix = config.uploadLifecycle.uploadPrefix,
                cleanPrefix = config.uploadLifecycle.cleanPrefix,
                quarantinePrefix = config.uploadLifecycle.quarantinePrefix,
                auditTableName = config.uploadLifecycle.auditTableName,
                enableAuditRecords = config.uploadLifecycle.enableAuditRecords,
            )
        }
    }
}
