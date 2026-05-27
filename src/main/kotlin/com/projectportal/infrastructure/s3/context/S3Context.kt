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

package com.projectportal.infrastructure.s3.context

import com.projectportal.infrastructure.config.PortalConfig

data class S3Context(
    val brand: String,
    val environment: String,
    val bucketNamePrefix: String,
    val versioned: Boolean,
    val lifecycleExpirationDays: Int,
    val enableUploadNotifications: Boolean,
    val enableMalwareScanning: Boolean,
    val enableScanResultTagging: Boolean,
) {
    companion object {
        fun from(config: PortalConfig): S3Context {
            return S3Context(
                brand = config.brand,
                environment = config.environment,
                bucketNamePrefix = config.s3.bucketNamePrefix,
                versioned = config.s3.versioned,
                lifecycleExpirationDays = config.s3.lifecycleExpirationDays,
                enableUploadNotifications = config.s3.enableUploadNotifications,
                enableMalwareScanning = config.s3.enableMalwareScanning,
                enableScanResultTagging = config.s3.enableScanResultTagging,
            )
        }
    }
}
