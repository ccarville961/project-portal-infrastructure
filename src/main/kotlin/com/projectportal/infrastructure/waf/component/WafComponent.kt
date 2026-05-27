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

package com.projectportal.infrastructure.waf.component

import com.projectportal.infrastructure.waf.context.WafContext
import software.amazon.awscdk.CfnOutput
import software.amazon.awscdk.Stack
import software.amazon.awscdk.Tags
import software.amazon.awscdk.services.elasticloadbalancingv2.ApplicationLoadBalancer
import software.amazon.awscdk.services.wafv2.CfnWebACL
import software.amazon.awscdk.services.wafv2.CfnWebACLAssociation
import software.constructs.Construct

class WafComponent(
    scope: Construct,
    id: String,
    stack: Stack,
    context: WafContext,
    loadBalancer: ApplicationLoadBalancer,
) : Construct(scope, id) {
    init {
        Tags.of(this).add("Brand", context.brand)
        Tags.of(this).add("Environment", context.environment)
        Tags.of(this).add("ManagedBy", "CDK")
        Tags.of(this).add("Project", "PortalInfrastructure")

        if (context.enableWaf) {
            val webAcl =
                CfnWebACL.Builder.create(this, "${id}WebAcl")
                    .name("${context.brand}-${context.environment}-web-acl")
                    .scope("REGIONAL")
                    .defaultAction(defaultAllowAction())
                    .visibilityConfig(visibilityConfig("${context.brand}-${context.environment}-web-acl"))
                    .rules(buildRules(context))
                    .build()

            CfnWebACLAssociation.Builder.create(this, "${id}AlbAssociation")
                .resourceArn(loadBalancer.loadBalancerArn)
                .webAclArn(webAcl.attrArn)
                .build()

            CfnOutput.Builder.create(stack, "${id}WebAclArn")
                .value(webAcl.attrArn)
                .description("WAF Web ACL ARN")
                .build()
        }

        CfnOutput.Builder.create(stack, "${id}WafState")
            .value(
                if (context.enableWaf) {
                    "WAF enabled"
                } else {
                    "WAF creation disabled"
                },
            )
            .description("WAF state")
            .build()
    }

    private fun buildRules(context: WafContext): List<CfnWebACL.RuleProperty> {
        val rules =
            mutableListOf(
                rateLimitRule(context),
            )

        if (context.enableAwsManagedRules) {
            rules.add(awsManagedCommonRuleSet(context))
        }

        return rules
    }

    private fun rateLimitRule(context: WafContext): CfnWebACL.RuleProperty {
        return CfnWebACL.RuleProperty.builder()
            .name("RateLimitRule")
            .priority(1)
            .statement(
                CfnWebACL.StatementProperty.builder()
                    .rateBasedStatement(
                        CfnWebACL.RateBasedStatementProperty.builder()
                            .limit(context.rateLimit)
                            .aggregateKeyType("IP")
                            .build(),
                    )
                    .build(),
            )
            .action(blockAction())
            .visibilityConfig(visibilityConfig("${context.brand}-${context.environment}-rate-limit"))
            .build()
    }

    private fun awsManagedCommonRuleSet(context: WafContext): CfnWebACL.RuleProperty {
        return CfnWebACL.RuleProperty.builder()
            .name("AwsManagedCommonRuleSet")
            .priority(2)
            .statement(
                CfnWebACL.StatementProperty.builder()
                    .managedRuleGroupStatement(
                        CfnWebACL.ManagedRuleGroupStatementProperty.builder()
                            .vendorName("AWS")
                            .name("AWSManagedRulesCommonRuleSet")
                            .build(),
                    )
                    .build(),
            )
            .overrideAction(
                CfnWebACL.OverrideActionProperty.builder()
                    .none(CfnWebACL.RuleActionOverrideProperty.builder().build())
                    .build(),
            )
            .visibilityConfig(visibilityConfig("${context.brand}-${context.environment}-common-rules"))
            .build()
    }

    private fun defaultAllowAction(): CfnWebACL.DefaultActionProperty {
        return CfnWebACL.DefaultActionProperty.builder()
            .allow(CfnWebACL.AllowActionProperty.builder().build())
            .build()
    }

    private fun blockAction(): CfnWebACL.RuleActionProperty {
        return CfnWebACL.RuleActionProperty.builder()
            .block(CfnWebACL.BlockActionProperty.builder().build())
            .build()
    }

    private fun visibilityConfig(metricName: String): CfnWebACL.VisibilityConfigProperty {
        return CfnWebACL.VisibilityConfigProperty.builder()
            .cloudWatchMetricsEnabled(true)
            .metricName(metricName)
            .sampledRequestsEnabled(true)
            .build()
    }
}
