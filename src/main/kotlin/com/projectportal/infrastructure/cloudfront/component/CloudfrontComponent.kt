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

package com.projectportal.infrastructure.cloudfront.component

import com.projectportal.infrastructure.cloudfront.context.CloudFrontContext
import software.amazon.awscdk.CfnOutput
import software.amazon.awscdk.Duration
import software.amazon.awscdk.Stack
import software.amazon.awscdk.Tags
import software.amazon.awscdk.services.cloudfront.AllowedMethods
import software.amazon.awscdk.services.cloudfront.BehaviorOptions
import software.amazon.awscdk.services.cloudfront.CachePolicy
import software.amazon.awscdk.services.cloudfront.Distribution
import software.amazon.awscdk.services.cloudfront.OriginProtocolPolicy
import software.amazon.awscdk.services.cloudfront.PriceClass
import software.amazon.awscdk.services.cloudfront.ViewerProtocolPolicy
import software.amazon.awscdk.services.cloudfront.origins.LoadBalancerV2Origin
import software.amazon.awscdk.services.elasticloadbalancingv2.ApplicationLoadBalancer
import software.amazon.awscdk.services.s3.Bucket
import software.constructs.Construct

class CloudFrontComponent(
    scope: Construct,
    id: String,
    stack: Stack,
    context: CloudFrontContext,
    loadBalancer: ApplicationLoadBalancer,
    logsBucket: Bucket,
) : Construct(scope, id) {
    val distribution: Distribution? =
        if (context.enableCloudFront) {
            Distribution.Builder.create(this, "${id}Distribution")
                .enableLogging(context.enableCloudFront)
                .logBucket(logsBucket)
                .logFilePrefix("cloudfront/")
                .comment("${context.brand}-${context.environment}-cloudfront")
                .priceClass(resolvePriceClass(context.priceClass))
                .defaultBehavior(
                    BehaviorOptions.builder()
                        .origin(
                            LoadBalancerV2Origin.Builder.create(loadBalancer)
                                .protocolPolicy(OriginProtocolPolicy.HTTP_ONLY)
                                .build(),
                        )
                        .allowedMethods(AllowedMethods.ALLOW_ALL)
                        .cachePolicy(
                            CachePolicy.Builder.create(this, "${id}CachePolicy")
                                .cachePolicyName("${context.brand}-${context.environment}-default-cache-policy")
                                .defaultTtl(Duration.seconds(context.defaultTtlSeconds))
                                .minTtl(Duration.seconds(0))
                                .maxTtl(Duration.days(1))
                                .enableAcceptEncodingGzip(context.enableCompression)
                                .enableAcceptEncodingBrotli(context.enableCompression)
                                .build(),
                        )
                        .viewerProtocolPolicy(ViewerProtocolPolicy.REDIRECT_TO_HTTPS)
                        .build(),
                )
                .build()
        } else {
            null
        }

    init {
        Tags.of(this).add("Brand", context.brand)
        Tags.of(this).add("Environment", context.environment)
        Tags.of(this).add("ManagedBy", "CDK")
        Tags.of(this).add("Project", "PortalInfrastructure")

        CfnOutput.Builder.create(stack, "${id}CloudFrontState")
            .value(
                if (context.enableCloudFront) {
                    "CloudFront enabled"
                } else {
                    "CloudFront creation disabled"
                },
            )
            .description("CloudFront state")
            .build()

        if (distribution != null) {
            CfnOutput.Builder.create(stack, "${id}DistributionDomainName")
                .value(distribution.distributionDomainName)
                .description("CloudFront distribution domain name")
                .build()
        }
    }

    private fun resolvePriceClass(priceClass: String): PriceClass {
        return when (priceClass) {
            "PriceClass_100" -> PriceClass.PRICE_CLASS_100
            "PriceClass_200" -> PriceClass.PRICE_CLASS_200
            "PriceClass_All" -> PriceClass.PRICE_CLASS_ALL
            else -> PriceClass.PRICE_CLASS_100
        }
    }
}
