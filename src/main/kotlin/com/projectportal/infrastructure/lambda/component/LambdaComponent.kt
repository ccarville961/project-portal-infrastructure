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

package com.projectportal.infrastructure.lambda.component

import com.projectportal.infrastructure.lambda.context.LambdaContext
import com.projectportal.infrastructure.uploadlifecycle.context.UploadLifecycleContext
import software.amazon.awscdk.services.s3.Bucket
import software.amazon.awscdk.services.secretsmanager.ISecret
import software.amazon.awscdk.Duration
import software.amazon.awscdk.Stack
import software.amazon.awscdk.Tags
import software.amazon.awscdk.services.ec2.IVpc
import software.amazon.awscdk.services.ec2.SubnetSelection
import software.amazon.awscdk.services.ec2.SubnetType
import software.amazon.awscdk.services.ec2.ISecurityGroup
import software.amazon.awscdk.services.iam.ManagedPolicy
import software.amazon.awscdk.services.iam.Role
import software.amazon.awscdk.services.iam.ServicePrincipal
import software.amazon.awscdk.services.lambda.Code
import software.amazon.awscdk.services.lambda.Function
import software.amazon.awscdk.services.lambda.Runtime
import software.amazon.awscdk.services.lambda.eventsources.SqsEventSource
import software.amazon.awscdk.services.logs.RetentionDays
import software.amazon.awscdk.services.sqs.Queue

class LambdaComponent(
    stack: Stack,
    id: String,
    uploadQueue: Queue,
    uploadBucket: Bucket,
    uploadLifecycleContext: UploadLifecycleContext,
    databaseSecret: ISecret,
    vpc: IVpc,
    lambdaSecurityGroup: ISecurityGroup,
    context: LambdaContext,
) {
    val role: Role =
        Role.Builder.create(stack, "${id}UploadProcessorRole")
            .roleName("${context.brand}-${context.environment}-upload-processor-role")
            .assumedBy(ServicePrincipal("lambda.amazonaws.com"))
            .managedPolicies(
                listOf(
                    ManagedPolicy.fromAwsManagedPolicyName(
                        "service-role/AWSLambdaBasicExecutionRole",
                    ),
                ),
            )
            .build()

    val uploadProcessorFunction: Function =
        Function.Builder.create(stack, "${id}UploadProcessorFunction")
            .functionName("${context.brand}-${context.environment}-upload-processor")
            .runtime(Runtime.NODEJS_22_X)
            .handler("index.handler")
            .environment(
                mapOf(
                    "UPLOAD_PREFIX" to uploadLifecycleContext.uploadPrefix,
                    "CLEAN_PREFIX" to uploadLifecycleContext.cleanPrefix,
                    "QUARANTINE_PREFIX" to uploadLifecycleContext.quarantinePrefix,
                    "AUDIT_TABLE_NAME" to uploadLifecycleContext.auditTableName,
                    "ENABLE_AUDIT_RECORDS" to uploadLifecycleContext.enableAuditRecords.toString(),
                    "UPLOAD_BUCKET_NAME" to uploadBucket.bucketName,
                    "DATABASE_SECRET_ARN" to databaseSecret.secretArn,
                ),
            )
            .vpc(vpc)
            .securityGroups(listOf(lambdaSecurityGroup))
            .vpcSubnets(
                SubnetSelection.builder()
                    .subnetType(SubnetType.PRIVATE_WITH_EGRESS)
                    .build(),
            )
            .memorySize(context.uploadProcessorMemoryMb)
            .timeout(Duration.seconds(context.uploadProcessorTimeoutSeconds.toDouble()))
            .reservedConcurrentExecutions(context.reservedConcurrentExecutions)
            .role(role)
            .logRetention(RetentionDays.ONE_MONTH)
            .code(
                Code.fromAsset("lambda/upload-processor"),
            )
            .build()

    init {
        if (context.enableUploadProcessor) {
            uploadProcessorFunction.addEventSource(
                SqsEventSource(uploadQueue),
            )
        }

        databaseSecret.grantRead(uploadProcessorFunction)

        Tags.of(uploadProcessorFunction).add("Brand", context.brand)
        Tags.of(uploadProcessorFunction).add("Environment", context.environment)
        Tags.of(uploadProcessorFunction).add("ManagedBy", "CDK")
        Tags.of(uploadProcessorFunction).add("Project", "PortalInfrastructure")

        uploadBucket.grantRead(uploadProcessorFunction, "${uploadLifecycleContext.uploadPrefix}*")
        uploadBucket.grantPut(uploadProcessorFunction, "${uploadLifecycleContext.cleanPrefix}*")
        uploadBucket.grantPut(uploadProcessorFunction, "${uploadLifecycleContext.quarantinePrefix}*")
        uploadBucket.grantDelete(uploadProcessorFunction, "${uploadLifecycleContext.uploadPrefix}*")
    }
}
