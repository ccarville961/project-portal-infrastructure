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

package com.projectportal.infrastructure.vpcendpoints.component

import com.projectportal.infrastructure.vpcendpoints.context.VpcEndpointsContext
import software.amazon.awscdk.Tags
import software.amazon.awscdk.services.ec2.GatewayVpcEndpointAwsService
import software.amazon.awscdk.services.ec2.InterfaceVpcEndpointAwsService
import software.amazon.awscdk.services.ec2.IVpc

class VpcEndpointsComponent(
    id: String,
    vpc: IVpc,
    context: VpcEndpointsContext,
) {
    init {
        if (context.enableS3Endpoint) {
            val s3Endpoint =
                vpc.addGatewayEndpoint(
                    "${id}S3Endpoint",
                    software.amazon.awscdk.services.ec2.GatewayVpcEndpointOptions.builder()
                        .service(GatewayVpcEndpointAwsService.S3)
                        .build(),
                )

            Tags.of(s3Endpoint).add("Brand", context.brand)
            Tags.of(s3Endpoint).add("Environment", context.environment)
            Tags.of(s3Endpoint).add("ManagedBy", "CDK")
            Tags.of(s3Endpoint).add("Project", "PortalInfrastructure")
        }

        if (context.enableCloudWatchLogsEndpoint) {
            vpc.addInterfaceEndpoint(
                "${id}CloudWatchLogsEndpoint",
                software.amazon.awscdk.services.ec2.InterfaceVpcEndpointOptions.builder()
                    .service(InterfaceVpcEndpointAwsService.CLOUDWATCH_LOGS)
                    .build(),
            )
        }

        if (context.enableSsmEndpoint) {
            vpc.addInterfaceEndpoint(
                "${id}SsmEndpoint",
                software.amazon.awscdk.services.ec2.InterfaceVpcEndpointOptions.builder()
                    .service(InterfaceVpcEndpointAwsService.SSM)
                    .build(),
            )

            vpc.addInterfaceEndpoint(
                "${id}SsmMessagesEndpoint",
                software.amazon.awscdk.services.ec2.InterfaceVpcEndpointOptions.builder()
                    .service(InterfaceVpcEndpointAwsService.SSM_MESSAGES)
                    .build(),
            )

            vpc.addInterfaceEndpoint(
                "${id}Ec2MessagesEndpoint",
                software.amazon.awscdk.services.ec2.InterfaceVpcEndpointOptions.builder()
                    .service(InterfaceVpcEndpointAwsService.EC2_MESSAGES)
                    .build(),
            )
        }

        if (context.enableSecretsManagerEndpoint) {
            vpc.addInterfaceEndpoint(
                "${id}SecretsManagerEndpoint",
                software.amazon.awscdk.services.ec2.InterfaceVpcEndpointOptions.builder()
                    .service(InterfaceVpcEndpointAwsService.SECRETS_MANAGER)
                    .build(),
            )
        }

        if (context.enableSqsEndpoint) {
            vpc.addInterfaceEndpoint(
                "${id}SqsEndpoint",
                software.amazon.awscdk.services.ec2.InterfaceVpcEndpointOptions.builder()
                    .service(InterfaceVpcEndpointAwsService.SQS)
                    .build(),
            )
        }
    }
}
