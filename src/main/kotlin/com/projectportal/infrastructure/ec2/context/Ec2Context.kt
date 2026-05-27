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

package com.projectportal.infrastructure.ec2.context

import com.projectportal.infrastructure.config.PortalConfig

data class Ec2Context(
    val brand: String,
    val environment: String,
    val instanceType: String,
    val desiredCapacity: Int,
    val minCapacity: Int,
    val maxCapacity: Int,
    val machineImageType: String,
    val applicationPort: Int,
    val enableCpuScaling: Boolean,
    val targetCpuUtilizationPercent: Int,
) {
    companion object {
        fun from(config: PortalConfig): Ec2Context {
            return Ec2Context(
                brand = config.brand,
                environment = config.environment,
                instanceType = config.ec2.instanceType,
                desiredCapacity = config.ec2.desiredCapacity,
                minCapacity = config.ec2.minCapacity,
                maxCapacity = config.ec2.maxCapacity,
                machineImageType = config.ec2.machineImageType,
                applicationPort = config.ec2.applicationPort,
                enableCpuScaling = config.ec2.enableCpuScaling,
                targetCpuUtilizationPercent = config.ec2.targetCpuUtilizationPercent,
            )
        }
    }
}
