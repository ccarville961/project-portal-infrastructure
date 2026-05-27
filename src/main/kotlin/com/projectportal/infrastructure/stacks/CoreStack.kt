package com.projectportal.infrastructure.stacks

import com.projectportal.infrastructure.config.PortalConfig
import com.projectportal.infrastructure.rds.component.RdsComponent
import com.projectportal.infrastructure.rds.context.RdsContext
import com.projectportal.infrastructure.securitygroup.component.SecurityGroupComponent
import com.projectportal.infrastructure.securitygroup.context.SecurityGroupContext
import com.projectportal.infrastructure.vpc.component.VpcComponent
import com.projectportal.infrastructure.vpc.context.VpcContext
import com.projectportal.infrastructure.vpcendpoints.component.VpcEndpointsComponent
import com.projectportal.infrastructure.vpcendpoints.context.VpcEndpointsContext
import software.amazon.awscdk.App
import software.amazon.awscdk.Stack
import software.amazon.awscdk.StackProps

class CoreStack(
    app: App,
    id: String,
    private val config: PortalConfig,
    props: StackProps,
) : Stack(app, id, props) {
    val vpcComponent: VpcComponent
    val securityGroupComponent: SecurityGroupComponent
    val rdsComponent: RdsComponent

    init {
        vpcComponent =
            VpcComponent(
                this,
                "Vpc",
                VpcContext.from(config),
            )

        VpcEndpointsComponent(
            "VpcEndpoints",
            vpcComponent.vpc,
            VpcEndpointsContext.from(config),
        )

        securityGroupComponent =
            SecurityGroupComponent(
                this,
                "SecurityGroup",
                vpcComponent.vpc,
                SecurityGroupContext.from(config),
            )

        rdsComponent =
            RdsComponent(
                this,
                "Rds",
                vpcComponent.vpc,
                securityGroupComponent.databaseSecurityGroup,
                RdsContext.from(config),
            )
    }
}
