package com.projectportal.infrastructure.guardduty.component

import com.projectportal.infrastructure.guardduty.context.GuardDutyContext
import software.amazon.awscdk.CfnOutput
import software.amazon.awscdk.Stack
import software.amazon.awscdk.Tags
import software.amazon.awscdk.services.events.EventPattern
import software.amazon.awscdk.services.events.Rule
import software.amazon.awscdk.services.events.targets.LambdaFunction
import software.amazon.awscdk.services.guardduty.CfnMalwareProtectionPlan
import software.amazon.awscdk.services.iam.PolicyStatement
import software.amazon.awscdk.services.iam.Role
import software.amazon.awscdk.services.iam.ServicePrincipal
import software.amazon.awscdk.services.lambda.Function
import software.amazon.awscdk.services.s3.Bucket
import software.constructs.Construct

class GuardDutyComponent(
    scope: Construct,
    id: String,
    stack: Stack,
    context: GuardDutyContext,
    uploadProcessorFunction: Function,
    uploadBucket: Bucket,
) : Construct(scope, id) {
    init {
        Tags.of(this).add("Brand", context.brand)
        Tags.of(this).add("Environment", context.environment)
        Tags.of(this).add("ManagedBy", "CDK")
        Tags.of(this).add("Project", "PortalInfrastructure")

        if (context.enableS3MalwareProtection) {
            val malwareProtectionRole =
                Role.Builder.create(this, "${id}MalwareProtectionRole")
                    .roleName(context.malwareProtectionRoleName)
                    .assumedBy(ServicePrincipal("malware-protection-plan.guardduty.amazonaws.com"))
                    .build()

            malwareProtectionRole.addToPolicy(
                PolicyStatement.Builder.create()
                    .actions(
                        listOf(
                            "s3:GetObject",
                            "s3:GetObjectVersion",
                            "s3:PutObjectTagging",
                            "s3:GetObjectTagging",
                            "s3:ListBucket",
                        ),
                    )
                    .resources(
                        listOf(
                            uploadBucket.bucketArn,
                            "${uploadBucket.bucketArn}/*",
                        ),
                    )
                    .build(),
            )

            malwareProtectionRole.addToPolicy(
                PolicyStatement.Builder.create()
                    .actions(
                        listOf(
                            "events:PutRule",
                            "events:DeleteRule",
                            "events:PutTargets",
                            "events:RemoveTargets",
                        ),
                    )
                    .resources(listOf("*"))
                    .build(),
            )

            CfnMalwareProtectionPlan.Builder.create(this, "${id}MalwareProtectionPlan")
                .role(malwareProtectionRole.roleArn)
                .protectedResource(
                    CfnMalwareProtectionPlan.CFNProtectedResourceProperty.builder()
                        .s3Bucket(
                            CfnMalwareProtectionPlan.S3BucketProperty.builder()
                                .bucketName(uploadBucket.bucketName)
                                .objectPrefixes(listOf(context.uploadPrefix))
                                .build(),
                        )
                        .build(),
                )
                .actions(
                    CfnMalwareProtectionPlan.CFNActionsProperty.builder()
                        .tagging(
                            CfnMalwareProtectionPlan.CFNTaggingProperty.builder()
                                .status(
                                    if (context.enableObjectTagging) {
                                        "ENABLED"
                                    } else {
                                        "DISABLED"
                                    },
                                )
                                .build(),
                        )
                        .build(),
                )
                .build()
        }

        if (context.enableScanResultEvents) {
            Rule.Builder.create(this, "${id}MalwareScanResultRule")
                .ruleName("${context.brand}-${context.environment}-malware-scan-results")
                .eventPattern(
                    EventPattern.builder()
                        .source(listOf("aws.guardduty"))
                        .detailType(
                            listOf(
                                "GuardDuty Malware Protection Object Scan Result",
                            ),
                        )
                        .build(),
                )
                .targets(
                    listOf(
                        LambdaFunction(uploadProcessorFunction),
                    ),
                )
                .build()
        }

        CfnOutput.Builder.create(stack, "${id}GuardDutyState")
            .value(
                if (context.enableS3MalwareProtection) {
                    "GuardDuty Malware Protection enabled"
                } else {
                    "GuardDuty Malware Protection disabled"
                },
            )
            .description("GuardDuty malware protection state")
            .build()
    }
}
