package com.projectportal.infrastructure.stacks

import com.projectportal.infrastructure.cloudfront.component.CloudFrontComponent
import com.projectportal.infrastructure.cloudfront.context.CloudFrontContext
import com.projectportal.infrastructure.cloudwatch.component.CloudWatchComponent
import com.projectportal.infrastructure.cloudwatch.context.CloudWatchContext
import com.projectportal.infrastructure.config.PortalConfig
import com.projectportal.infrastructure.dns.component.DnsComponent
import com.projectportal.infrastructure.dns.context.DnsContext
import com.projectportal.infrastructure.guardduty.component.GuardDutyComponent
import com.projectportal.infrastructure.guardduty.context.GuardDutyContext
import com.projectportal.infrastructure.sns.component.SnsComponent
import com.projectportal.infrastructure.sns.context.SnsContext
import com.projectportal.infrastructure.waf.component.WafComponent
import com.projectportal.infrastructure.waf.context.WafContext
import software.amazon.awscdk.App
import software.amazon.awscdk.Stack
import software.amazon.awscdk.StackProps

class OperationsStack(
    app: App,
    id: String,
    private val config: PortalConfig,
    private val coreStack: CoreStack,
    private val applicationStack: ApplicationStack,
    props: StackProps,
) : Stack(app, id, props) {
    init {
        val snsComponent =
            SnsComponent(
                this,
                "Sns",
                SnsContext.from(config),
            )

        CloudWatchComponent(
            this,
            "CloudWatch",
            applicationStack.ec2Component.autoScalingGroup,
            applicationStack.sqsComponent.uploadQueue,
            applicationStack.sqsComponent.deadLetterQueue,
            coreStack.rdsComponent.database,
            snsComponent.alertTopic,
            applicationStack.loadBalancerComponent.targetGroup,
            applicationStack.loadBalancerComponent.loadBalancer,
            applicationStack.lambdaComponent.uploadProcessorFunction,
            CloudWatchContext.from(config),
        )

        GuardDutyComponent(
            this,
            "GuardDuty",
            this,
            GuardDutyContext.from(config),
            applicationStack.lambdaComponent.uploadProcessorFunction,
            applicationStack.s3Component.uploadBucket,
        )

        DnsComponent(
            this,
            "Dns",
            this,
            DnsContext.from(config),
            applicationStack.loadBalancerComponent.loadBalancer,
        )

        WafComponent(
            this,
            "Waf",
            this,
            WafContext.from(config),
            applicationStack.loadBalancerComponent.loadBalancer,
        )

        CloudFrontComponent(
            this,
            "CloudFront",
            this,
            CloudFrontContext.from(config),
            applicationStack.loadBalancerComponent.loadBalancer,
            applicationStack.loggingComponent.logsBucket,
        )

        this.addDependency(coreStack)
        this.addDependency(applicationStack)
    }
}
