package com.projectportal.infrastructure.logging.component

import com.projectportal.infrastructure.logging.context.LoggingContext
import software.amazon.awscdk.Duration
import software.amazon.awscdk.RemovalPolicy
import software.amazon.awscdk.Stack
import software.amazon.awscdk.Tags
import software.amazon.awscdk.services.s3.Bucket
import software.amazon.awscdk.services.s3.BucketEncryption
import software.amazon.awscdk.services.s3.BlockPublicAccess
import software.amazon.awscdk.services.s3.LifecycleRule

class LoggingComponent(
    stack: Stack,
    id: String,
    context: LoggingContext,
) {
    val logsBucket: Bucket =
        Bucket.Builder.create(stack, "${id}Bucket")
            .bucketName("${context.bucketNamePrefix}-${context.brand}-${context.environment}")
            .encryption(BucketEncryption.S3_MANAGED)
            .blockPublicAccess(BlockPublicAccess.BLOCK_ALL)
            .enforceSsl(true)
            .versioned(false)
            .lifecycleRules(
                listOf(
                    LifecycleRule.builder()
                        .enabled(true)
                        .expiration(Duration.days(context.lifecycleExpirationDays))
                        .build(),
                ),
            )
            .removalPolicy(RemovalPolicy.RETAIN)
            .build()

    init {
        Tags.of(logsBucket).add("Brand", context.brand)
        Tags.of(logsBucket).add("Environment", context.environment)
        Tags.of(logsBucket).add("ManagedBy", "CDK")
        Tags.of(logsBucket).add("Project", "PortalInfrastructure")
    }
}
