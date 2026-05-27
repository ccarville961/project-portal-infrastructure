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

package com.projectportal.infrastructure.rds.context

import com.projectportal.infrastructure.config.PortalConfig

data class RdsContext(
    val brand: String,
    val environment: String,
    val databaseName: String,
    val allocatedStorageGb: Int,
    val backupRetentionDays: Int,
    val multiAz: Boolean,
    val deletionProtection: Boolean,
    val postgresVersion: String,
    val instanceType: String,
) {
    companion object {
        fun from(config: PortalConfig): RdsContext {
            return RdsContext(
                brand = config.brand,
                environment = config.environment,
                databaseName = config.rds.databaseName,
                allocatedStorageGb = config.rds.allocatedStorageGb,
                backupRetentionDays = config.rds.backupRetentionDays,
                multiAz = config.rds.multiAz,
                deletionProtection = config.rds.deletionProtection,
                postgresVersion = config.rds.postgresVersion,
                instanceType = config.rds.instanceType,
            )
        }
    }
}
