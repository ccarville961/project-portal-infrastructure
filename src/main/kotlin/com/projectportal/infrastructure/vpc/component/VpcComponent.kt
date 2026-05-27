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

package com.projectportal.infrastructure.vpc.component

import com.projectportal.infrastructure.vpc.context.VpcContext
import software.amazon.awscdk.CfnOutput
import software.amazon.awscdk.Stack
import software.amazon.awscdk.Tags
import software.amazon.awscdk.services.ec2.IpAddresses
import software.amazon.awscdk.services.ec2.SubnetConfiguration
import software.amazon.awscdk.services.ec2.SubnetType
import software.amazon.awscdk.services.ec2.Vpc

class VpcComponent(
    stack: Stack,
    id: String,
    context: VpcContext,
) {
    val vpc: Vpc = Vpc.Builder.create(stack, id)
        .vpcName("${context.brand}-${context.environment}-vpc")
        .ipAddresses(IpAddresses.cidr(context.cidr))
        .maxAzs(context.maxAzs)
        .natGateways(context.natGateways)
        .subnetConfiguration(
            listOf(
                SubnetConfiguration.builder()
                    .name("public")
                    .subnetType(SubnetType.PUBLIC)
                    .cidrMask(24)
                    .build(),
                SubnetConfiguration.builder()
                    .name("private-app")
                    .subnetType(SubnetType.PRIVATE_WITH_EGRESS)
                    .cidrMask(24)
                    .build(),
                SubnetConfiguration.builder()
                    .name("private-db")
                    .subnetType(SubnetType.PRIVATE_ISOLATED)
                    .cidrMask(24)
                    .build(),
            ),
        )
        .build()

    init {
        Tags.of(vpc).add("Brand", context.brand)
        Tags.of(vpc).add("Environment", context.environment)
        Tags.of(vpc).add("ManagedBy", "CDK")
        Tags.of(vpc).add("Project", "PortalInfrastructure")

        CfnOutput.Builder.create(stack, "${id}Id")
            .value(vpc.vpcId)
            .description("VPC ID")
            .build()
    }
}
