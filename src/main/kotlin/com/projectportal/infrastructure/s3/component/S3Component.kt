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

package com.projectportal.infrastructure.s3.component

import com.projectportal.infrastructure.s3.context.S3Context
import software.amazon.awscdk.Duration
import software.amazon.awscdk.RemovalPolicy
import software.amazon.awscdk.Stack
import software.amazon.awscdk.Tags
import software.amazon.awscdk.services.s3.BlockPublicAccess
import software.amazon.awscdk.services.s3.Bucket
import software.amazon.awscdk.services.s3.BucketEncryption
import software.amazon.awscdk.services.s3.LifecycleRule
import software.amazon.awscdk.services.s3.EventType
import software.amazon.awscdk.services.s3.notifications.SqsDestination
import software.amazon.awscdk.services.sqs.IQueue

class S3Component(
    stack: Stack,
    id: String,
    context: S3Context,
    uploadQueue: IQueue,
) {
    val uploadBucket: Bucket =
        Bucket.Builder.create(stack, "${id}UploadBucket")
            .bucketName("${context.bucketNamePrefix}-${context.brand}-${context.environment}")
            .blockPublicAccess(BlockPublicAccess.BLOCK_ALL)
            .encryption(BucketEncryption.S3_MANAGED)
            .versioned(context.versioned)
            .enforceSsl(true)
            .removalPolicy(
                if (context.environment == "production") {
                    RemovalPolicy.RETAIN
                } else {
                    RemovalPolicy.DESTROY
                },
            )
            .autoDeleteObjects(context.environment != "production")
            .lifecycleRules(
                listOf(
                    LifecycleRule.builder()
                        .id("${context.brand}-${context.environment}-upload-expiration")
                        .enabled(true)
                        .expiration(Duration.days(context.lifecycleExpirationDays))
                        .build(),
                ),
            )
            .build()

    init {
        Tags.of(uploadBucket).add("Brand", context.brand)
        Tags.of(uploadBucket).add("Environment", context.environment)
        Tags.of(uploadBucket).add("ManagedBy", "CDK")
        Tags.of(uploadBucket).add("Project", "PortalInfrastructure")
        Tags.of(uploadBucket).add("MalwareScanningEnabled", context.enableMalwareScanning.toString())
        Tags.of(uploadBucket).add("UploadNotificationsEnabled", context.enableUploadNotifications.toString())
        if (context.enableUploadNotifications) {
            uploadBucket.addEventNotification(
                EventType.OBJECT_CREATED,
                SqsDestination(uploadQueue),
            )
        }
    }
}
