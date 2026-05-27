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

package com.projectportal.infrastructure.securitygroup.component

import com.projectportal.infrastructure.securitygroup.context.SecurityGroupContext
import software.amazon.awscdk.Stack
import software.amazon.awscdk.Tags
import software.amazon.awscdk.services.ec2.IVpc
import software.amazon.awscdk.services.ec2.Peer
import software.amazon.awscdk.services.ec2.Port
import software.amazon.awscdk.services.ec2.SecurityGroup

class SecurityGroupComponent(
    stack: Stack,
    id: String,
    vpc: IVpc,
    context: SecurityGroupContext,
) {
    val albSecurityGroup: SecurityGroup =
        SecurityGroup.Builder.create(stack, "${id}AlbSecurityGroup")
            .securityGroupName("${context.brand}-${context.environment}-alb-sg")
            .description("Controls inbound traffic to the application load balancer")
            .vpc(vpc)
            .allowAllOutbound(true)
            .build()

    val applicationSecurityGroup: SecurityGroup =
        SecurityGroup.Builder.create(stack, "${id}ApplicationSecurityGroup")
            .securityGroupName("${context.brand}-${context.environment}-application-sg")
            .description("Controls traffic to the application EC2 instances")
            .vpc(vpc)
            .allowAllOutbound(true)
            .build()

    val databaseSecurityGroup: SecurityGroup =
        SecurityGroup.Builder.create(stack, "${id}DatabaseSecurityGroup")
            .securityGroupName("${context.brand}-${context.environment}-database-sg")
            .description("Controls traffic to the RDS PostgreSQL database")
            .vpc(vpc)
            .allowAllOutbound(false)
            .build()

    val lambdaSecurityGroup: SecurityGroup =
        SecurityGroup.Builder.create(stack, "${id}LambdaSecurityGroup")
            .securityGroupName("${context.brand}-${context.environment}-lambda-sg")
            .description("Controls traffic from Lambda functions")
            .vpc(vpc)
            .allowAllOutbound(true)
            .build()

    init {
        albSecurityGroup.addIngressRule(
            Peer.anyIpv4(),
            Port.tcp(443),
            "Allow HTTPS traffic from the internet",
        )

        applicationSecurityGroup.addIngressRule(
            albSecurityGroup,
            Port.tcp(context.applicationPort),
            "Allow application traffic from ALB",
        )

        databaseSecurityGroup.addIngressRule(
            applicationSecurityGroup,
            Port.tcp(context.databasePort),
            "Allow PostgreSQL traffic from application instances",
        )

        databaseSecurityGroup.addIngressRule(
            lambdaSecurityGroup,
            Port.tcp(context.databasePort),
            "Allow PostgreSQL traffic from Lambda upload processor",
        )

        listOf(
            albSecurityGroup,
            applicationSecurityGroup,
            databaseSecurityGroup,
            lambdaSecurityGroup,
        ).forEach {
            Tags.of(it).add("Brand", context.brand)
            Tags.of(it).add("Environment", context.environment)
            Tags.of(it).add("ManagedBy", "CDK")
            Tags.of(it).add("Project", "PortalInfrastructure")
        }
    }
}
