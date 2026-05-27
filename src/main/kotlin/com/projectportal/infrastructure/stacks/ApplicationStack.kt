package com.projectportal.infrastructure.stacks

import com.projectportal.infrastructure.certificate.component.CertificateComponent
import com.projectportal.infrastructure.certificate.context.CertificateContext
import com.projectportal.infrastructure.config.PortalConfig
import com.projectportal.infrastructure.ec2.component.Ec2Component
import com.projectportal.infrastructure.ec2.context.Ec2Context
import com.projectportal.infrastructure.lambda.component.LambdaComponent
import com.projectportal.infrastructure.lambda.context.LambdaContext
import com.projectportal.infrastructure.loadbalancer.component.LoadBalancerComponent
import com.projectportal.infrastructure.loadbalancer.context.LoadBalancerContext
import com.projectportal.infrastructure.s3.component.S3Component
import com.projectportal.infrastructure.s3.context.S3Context
import com.projectportal.infrastructure.sqs.component.SqsComponent
import com.projectportal.infrastructure.sqs.context.SqsContext
import com.projectportal.infrastructure.uploadlifecycle.component.UploadLifecycleComponent
import com.projectportal.infrastructure.uploadlifecycle.context.UploadLifecycleContext
import com.projectportal.infrastructure.logging.component.LoggingComponent
import com.projectportal.infrastructure.logging.context.LoggingContext
import software.amazon.awscdk.App
import software.amazon.awscdk.Stack
import software.amazon.awscdk.StackProps

class ApplicationStack(
    app: App,
    id: String,
    private val config: PortalConfig,
    private val coreStack: CoreStack,
    props: StackProps,
) : Stack(app, id, props) {
    val sqsComponent: SqsComponent
    val s3Component: S3Component
    val ec2Component: Ec2Component
    val loadBalancerComponent: LoadBalancerComponent
    val lambdaComponent: LambdaComponent
    val loggingComponent: LoggingComponent

    init {
        sqsComponent =
            SqsComponent(
                this,
                "Sqs",
                SqsContext.from(config),
            )

        s3Component =
            S3Component(
                this,
                "S3",
                S3Context.from(config),
                sqsComponent.uploadQueue,
            )

        loggingComponent =
            LoggingComponent(
                this,
                "Logging",
                LoggingContext.from(config),
            )

        UploadLifecycleComponent(
            this,
            "UploadLifecycle",
            this,
            UploadLifecycleContext.from(config),
        )

        ec2Component =
            Ec2Component(
                this,
                "Ec2",
                coreStack.vpcComponent.vpc,
                coreStack.securityGroupComponent.applicationSecurityGroup,
                Ec2Context.from(config),
            )

        val certificateComponent =
            CertificateComponent(
                this,
                "Certificate",
                this,
                CertificateContext.from(config),
            )

        loadBalancerComponent =
            LoadBalancerComponent(
                this,
                "LoadBalancer",
                coreStack.vpcComponent.vpc,
                coreStack.securityGroupComponent.albSecurityGroup,
                ec2Component.autoScalingGroup,
                LoadBalancerContext.from(config),
                certificateComponent.certificate,
                loggingComponent.logsBucket,
            )

        lambdaComponent =
            LambdaComponent(
                this,
                "Lambda",
                sqsComponent.uploadQueue,
                s3Component.uploadBucket,
                UploadLifecycleContext.from(config),
                coreStack.rdsComponent.database.secret!!,
                coreStack.vpcComponent.vpc,
                coreStack.securityGroupComponent.lambdaSecurityGroup,
                LambdaContext.from(config),
            )

        this.addDependency(coreStack)
    }
}
