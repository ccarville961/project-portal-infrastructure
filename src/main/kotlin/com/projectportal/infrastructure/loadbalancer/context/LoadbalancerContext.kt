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

package com.projectportal.infrastructure.loadbalancer.context

import com.projectportal.infrastructure.config.PortalConfig

data class LoadBalancerContext(
    val brand: String,
    val environment: String,
    val internetFacing: Boolean,
    val listenerPort: Int,
    val enableHttps: Boolean,
    val httpsListenerPort: Int,
    val redirectHttpToHttps: Boolean,
    val healthCheckPath: String,
    val applicationPort: Int,
    val enableAccessLogs: Boolean,
    val accessLogsPrefix: String
) {
    companion object {
        fun from(config: PortalConfig): LoadBalancerContext {
            return LoadBalancerContext(
                brand = config.brand,
                environment = config.environment,
                internetFacing = config.loadBalancer.internetFacing,
                listenerPort = config.loadBalancer.listenerPort,
                enableHttps = config.loadBalancer.enableHttps,
                httpsListenerPort = config.loadBalancer.httpsListenerPort,
                redirectHttpToHttps = config.loadBalancer.redirectHttpToHttps,
                healthCheckPath = config.loadBalancer.healthCheckPath,
                applicationPort = config.ec2.applicationPort,
                enableAccessLogs = config.loadBalancer.enableAccessLogs,
                accessLogsPrefix = config.loadBalancer.accessLogsPrefix
            )
        }
    }
}
