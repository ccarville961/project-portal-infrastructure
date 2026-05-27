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

package com.projectportal.infrastructure.dns.component

import com.projectportal.infrastructure.dns.context.DnsContext
import software.amazon.awscdk.CfnOutput
import software.amazon.awscdk.Stack
import software.amazon.awscdk.Tags
import software.amazon.awscdk.services.elasticloadbalancingv2.ApplicationLoadBalancer
import software.amazon.awscdk.services.route53.ARecord
import software.amazon.awscdk.services.route53.HostedZone
import software.amazon.awscdk.services.route53.HostedZoneAttributes
import software.amazon.awscdk.services.route53.RecordTarget
import software.amazon.awscdk.services.route53.targets.LoadBalancerTarget
import software.constructs.Construct

class DnsComponent(
    scope: Construct,
    id: String,
    stack: Stack,
    context: DnsContext,
    loadBalancer: ApplicationLoadBalancer,
) : Construct(scope, id) {
    init {
        Tags.of(this).add("Brand", context.brand)
        Tags.of(this).add("Environment", context.environment)
        Tags.of(this).add("ManagedBy", "CDK")
        Tags.of(this).add("Project", "PortalInfrastructure")

        if (context.enableRoute53Record) {
            require(context.hostedZoneId != "PLACEHOLDER") {
                "dns.hostedZoneId must be set when dns.enableRoute53Record=true"
            }

            val hostedZone =
                HostedZone.fromHostedZoneAttributes(
                    this,
                    "${id}HostedZone",
                    HostedZoneAttributes.builder()
                        .hostedZoneId(context.hostedZoneId)
                        .zoneName(context.hostedZoneDomainName)
                        .build(),
                )

            ARecord.Builder.create(this, "${id}AliasRecord")
                .zone(hostedZone)
                .recordName(context.recordName)
                .target(
                    RecordTarget.fromAlias(
                        LoadBalancerTarget(loadBalancer),
                    ),
                )
                .build()
        }

        CfnOutput.Builder.create(stack, "${id}DnsState")
            .value(
                if (context.enableRoute53Record) {
                    "${context.recordName}.${context.hostedZoneDomainName}"
                } else {
                    "Route53 record creation disabled"
                },
            )
            .description("Route53 DNS state")
            .build()
    }
}
