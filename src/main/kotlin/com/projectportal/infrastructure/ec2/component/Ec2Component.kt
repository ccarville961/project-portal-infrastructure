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

package com.projectportal.infrastructure.ec2.component

import com.projectportal.infrastructure.ec2.context.Ec2Context
import software.amazon.awscdk.Stack
import software.amazon.awscdk.Tags
import software.amazon.awscdk.services.autoscaling.AutoScalingGroup
import software.amazon.awscdk.services.ec2.IMachineImage
import software.amazon.awscdk.services.ec2.ISecurityGroup
import software.amazon.awscdk.services.ec2.IVpc
import software.amazon.awscdk.services.ec2.InstanceClass
import software.amazon.awscdk.services.ec2.InstanceSize
import software.amazon.awscdk.services.ec2.InstanceType
import software.amazon.awscdk.services.ec2.MachineImage
import software.amazon.awscdk.services.ec2.SubnetSelection
import software.amazon.awscdk.services.ec2.SubnetType
import software.amazon.awscdk.services.ec2.UserData
import software.amazon.awscdk.services.iam.ManagedPolicy
import software.amazon.awscdk.services.iam.Role
import software.amazon.awscdk.services.iam.ServicePrincipal

class Ec2Component(
    stack: Stack,
    id: String,
    vpc: IVpc,
    applicationSecurityGroup: ISecurityGroup,
    context: Ec2Context,
) {
    val role: Role =
        Role.Builder.create(stack, "${id}Role")
            .roleName("${context.brand}-${context.environment}-ec2-role")
            .assumedBy(ServicePrincipal("ec2.amazonaws.com"))
            .managedPolicies(
                listOf(
                    ManagedPolicy.fromAwsManagedPolicyName("AmazonSSMManagedInstanceCore"),
                    ManagedPolicy.fromAwsManagedPolicyName("CloudWatchAgentServerPolicy"),
                ),
            )
            .build()

    val userData: UserData =
        UserData.forLinux().apply {
            addCommands(
                "dnf update -y",
                "dnf install -y amazon-cloudwatch-agent",
                "echo 'Portal EC2 instance bootstrapped' > /var/log/portal-bootstrap.log",
            )
        }

    val autoScalingGroup: AutoScalingGroup =
        AutoScalingGroup.Builder.create(stack, "${id}AutoScalingGroup")
            .autoScalingGroupName("${context.brand}-${context.environment}-app-asg")
            .vpc(vpc)
            .vpcSubnets(
                SubnetSelection.builder()
                    .subnetType(SubnetType.PRIVATE_WITH_EGRESS)
                    .build(),
            )
            .instanceType(resolveInstanceType(context.instanceType))
            .machineImage(resolveMachineImage(context.machineImageType))
            .securityGroup(applicationSecurityGroup)
            .role(role)
            .userData(userData)
            .minCapacity(context.minCapacity)
            .maxCapacity(context.maxCapacity)
            .build()

    init {
        if (context.enableCpuScaling) {
            autoScalingGroup.scaleOnCpuUtilization(
                "${id}CpuScalingPolicy",
                software.amazon.awscdk.services.autoscaling.CpuUtilizationScalingProps.builder()
                    .targetUtilizationPercent(context.targetCpuUtilizationPercent)
                    .build(),
            )
        }
        Tags.of(autoScalingGroup).add("Brand", context.brand)
        Tags.of(autoScalingGroup).add("Environment", context.environment)
        Tags.of(autoScalingGroup).add("ManagedBy", "CDK")
        Tags.of(autoScalingGroup).add("Project", "PortalInfrastructure")
    }

    private fun resolveMachineImage(machineImageType: String) =
        when (machineImageType) {
            "amazonLinux2023" -> MachineImage.latestAmazonLinux2023()
            else -> MachineImage.latestAmazonLinux2023()
        }

    private fun resolveInstanceType(instanceType: String): InstanceType {
        return when (instanceType) {
            "t4g.nano" -> InstanceType.of(InstanceClass.T4G, InstanceSize.NANO)
            "t4g.micro" -> InstanceType.of(InstanceClass.T4G, InstanceSize.MICRO)
            "t4g.small" -> InstanceType.of(InstanceClass.T4G, InstanceSize.SMALL)
            "t4g.medium" -> InstanceType.of(InstanceClass.T4G, InstanceSize.MEDIUM)
            else -> InstanceType.of(InstanceClass.T4G, InstanceSize.MICRO)
        }
    }
}
