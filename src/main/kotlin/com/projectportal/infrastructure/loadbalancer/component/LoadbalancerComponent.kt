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

package com.projectportal.infrastructure.loadbalancer.component

import com.projectportal.infrastructure.loadbalancer.context.LoadBalancerContext
import software.amazon.awscdk.CfnOutput
import software.amazon.awscdk.Duration
import software.amazon.awscdk.Stack
import software.amazon.awscdk.Tags
import software.amazon.awscdk.services.autoscaling.AutoScalingGroup
import software.amazon.awscdk.services.certificatemanager.ICertificate
import software.amazon.awscdk.services.ec2.ISecurityGroup
import software.amazon.awscdk.services.ec2.IVpc
import software.amazon.awscdk.services.ec2.SubnetSelection
import software.amazon.awscdk.services.ec2.SubnetType
import software.amazon.awscdk.services.elasticloadbalancingv2.ApplicationLoadBalancer
import software.amazon.awscdk.services.elasticloadbalancingv2.ApplicationProtocol
import software.amazon.awscdk.services.elasticloadbalancingv2.ApplicationTargetGroup
import software.amazon.awscdk.services.elasticloadbalancingv2.HealthCheck
import software.amazon.awscdk.services.elasticloadbalancingv2.ListenerAction
import software.amazon.awscdk.services.elasticloadbalancingv2.ListenerCertificate
import software.amazon.awscdk.services.s3.Bucket

class LoadBalancerComponent(
    stack: Stack,
    id: String,
    vpc: IVpc,
    albSecurityGroup: ISecurityGroup,
    autoScalingGroup: AutoScalingGroup,
    context: LoadBalancerContext,
    certificate: ICertificate?,
    uploadBucket: Bucket,
) {
    val loadBalancer: ApplicationLoadBalancer =
        ApplicationLoadBalancer.Builder.create(stack, "${id}ApplicationLoadBalancer")
            .loadBalancerName("${context.brand}-${context.environment}-alb")
            .vpc(vpc)
            .internetFacing(context.internetFacing)
            .securityGroup(albSecurityGroup)
            .vpcSubnets(
                SubnetSelection.builder()
                    .subnetType(SubnetType.PUBLIC)
                    .build(),
            )
            .build()

    val targetGroup: ApplicationTargetGroup =
        ApplicationTargetGroup.Builder.create(stack, "${id}TargetGroup")
            .targetGroupName("${context.brand}-${context.environment}-tg")
            .vpc(vpc)
            .protocol(ApplicationProtocol.HTTP)
            .port(context.applicationPort)
            .targets(listOf(autoScalingGroup))
            .healthCheck(
                HealthCheck.builder()
                    .enabled(true)
                    .path(context.healthCheckPath)
                    .port(context.applicationPort.toString())
                    .healthyHttpCodes("200")
                    .interval(Duration.seconds(30))
                    .timeout(Duration.seconds(5))
                    .healthyThresholdCount(2)
                    .unhealthyThresholdCount(3)
                    .build(),
            )
            .build()

    init {
        if (context.enableAccessLogs) {
            loadBalancer.logAccessLogs(
                uploadBucket,
                context.accessLogsPrefix,
            )
        }

        if (context.enableHttps && certificate != null) {
            loadBalancer.addListener(
                "${id}HttpsListener",
                software.amazon.awscdk.services.elasticloadbalancingv2.BaseApplicationListenerProps.builder()
                    .port(context.httpsListenerPort)
                    .protocol(ApplicationProtocol.HTTPS)
                    .certificates(
                        listOf(
                            ListenerCertificate.fromCertificateManager(certificate),
                        ),
                    )
                    .defaultAction(ListenerAction.forward(listOf(targetGroup)))
                    .build(),
            )

            if (context.redirectHttpToHttps) {
                loadBalancer.addRedirect(
                    software.amazon.awscdk.services.elasticloadbalancingv2.ApplicationLoadBalancerRedirectConfig.builder()
                        .sourcePort(context.listenerPort)
                        .sourceProtocol(ApplicationProtocol.HTTP)
                        .targetPort(context.httpsListenerPort)
                        .targetProtocol(ApplicationProtocol.HTTPS)
                        .build(),
                )
            }
        } else {
            loadBalancer.addListener(
                "${id}HttpListener",
                software.amazon.awscdk.services.elasticloadbalancingv2.BaseApplicationListenerProps.builder()
                    .port(context.listenerPort)
                    .protocol(ApplicationProtocol.HTTP)
                    .defaultAction(ListenerAction.forward(listOf(targetGroup)))
                    .build(),
            )
        }

        Tags.of(loadBalancer).add("Brand", context.brand)
        Tags.of(loadBalancer).add("Environment", context.environment)
        Tags.of(loadBalancer).add("ManagedBy", "CDK")
        Tags.of(loadBalancer).add("Project", "PortalInfrastructure")

        Tags.of(targetGroup).add("Brand", context.brand)
        Tags.of(targetGroup).add("Environment", context.environment)
        Tags.of(targetGroup).add("ManagedBy", "CDK")
        Tags.of(targetGroup).add("Project", "PortalInfrastructure")

        CfnOutput.Builder.create(stack, "${id}DnsName")
            .value(loadBalancer.loadBalancerDnsName)
            .description("Application Load Balancer DNS name")
            .build()
    }
}
