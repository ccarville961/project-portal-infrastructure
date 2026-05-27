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

package com.projectportal.infrastructure.waf.context

import com.projectportal.infrastructure.config.PortalConfig

data class WafContext(
    val brand: String,
    val environment: String,
    val enableWaf: Boolean,
    val rateLimit: Int,
    val enableAwsManagedRules: Boolean,
) {
    companion object {
        fun from(config: PortalConfig): WafContext {
            return WafContext(
                brand = config.brand,
                environment = config.environment,
                enableWaf = config.waf.enableWaf,
                rateLimit = config.waf.rateLimit,
                enableAwsManagedRules = config.waf.enableAwsManagedRules,
            )
        }
    }
}
