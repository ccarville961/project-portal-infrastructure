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

package com.projectportal.infrastructure.rds.component

import com.projectportal.infrastructure.rds.context.RdsContext
import software.amazon.awscdk.CfnOutput
import software.amazon.awscdk.Duration
import software.amazon.awscdk.RemovalPolicy
import software.amazon.awscdk.Stack
import software.amazon.awscdk.Tags
import software.amazon.awscdk.services.ec2.ISecurityGroup
import software.amazon.awscdk.services.ec2.IVpc
import software.amazon.awscdk.services.ec2.InstanceClass
import software.amazon.awscdk.services.ec2.InstanceSize
import software.amazon.awscdk.services.ec2.InstanceType
import software.amazon.awscdk.services.ec2.SubnetSelection
import software.amazon.awscdk.services.ec2.SubnetType
import software.amazon.awscdk.services.rds.Credentials
import software.amazon.awscdk.services.rds.DatabaseInstance
import software.amazon.awscdk.services.rds.DatabaseInstanceEngine
import software.amazon.awscdk.services.rds.PostgresEngineVersion
import software.amazon.awscdk.services.rds.StorageType

class RdsComponent(
    stack: Stack,
    id: String,
    vpc: IVpc,
    databaseSecurityGroup: ISecurityGroup,
    context: RdsContext,
) {
    val database: DatabaseInstance =
        DatabaseInstance.Builder.create(stack, id)
            .instanceIdentifier("${context.brand}-${context.environment}-postgres")
            .engine(
                DatabaseInstanceEngine.postgres(
                    software.amazon.awscdk.services.rds.PostgresInstanceEngineProps.builder()
                        .version(resolvePostgresVersion(context.postgresVersion))
                        .build(),
                ),
            )
            .credentials(
                Credentials.fromGeneratedSecret("postgres"),
            )
            .databaseName(context.databaseName)
            .vpc(vpc)
            .vpcSubnets(
                SubnetSelection.builder()
                    .subnetType(SubnetType.PRIVATE_ISOLATED)
                    .build(),
            )
            .securityGroups(listOf(databaseSecurityGroup))
            .instanceType(resolveInstanceType(context.instanceType))
            .allocatedStorage(context.allocatedStorageGb)
            .storageType(StorageType.GP3)
            .multiAz(context.multiAz)
            .backupRetention(Duration.days(context.backupRetentionDays))
            .deletionProtection(context.deletionProtection)
            .publiclyAccessible(false)
            .removalPolicy(
                if (context.environment == "production") {
                    RemovalPolicy.RETAIN
                } else {
                    RemovalPolicy.DESTROY
                },
            )
            .build()

    init {
        Tags.of(database).add("Brand", context.brand)
        Tags.of(database).add("Environment", context.environment)
        Tags.of(database).add("ManagedBy", "CDK")
        Tags.of(database).add("Project", "PortalInfrastructure")

        CfnOutput.Builder.create(stack, "${id}Endpoint")
            .value(database.dbInstanceEndpointAddress)
            .description("RDS PostgreSQL endpoint")
            .build()

        CfnOutput.Builder.create(stack, "${id}Port")
            .value(database.dbInstanceEndpointPort)
            .description("RDS PostgreSQL port")
            .build()

        CfnOutput.Builder.create(stack, "${id}SecretArn")
            .value(database.secret!!.secretArn)
            .description("RDS generated credentials secret ARN")
            .build()
    }

    private fun resolvePostgresVersion(version: String): PostgresEngineVersion {
        return when (version) {
            "16.3" -> PostgresEngineVersion.VER_16_3
            "16.4" -> PostgresEngineVersion.VER_16_4
            "16.5" -> PostgresEngineVersion.VER_16_5
            "17.2" -> PostgresEngineVersion.VER_17_2
            else -> PostgresEngineVersion.VER_16_3
        }
    }

    private fun resolveInstanceType(instanceType: String): InstanceType {
        return when (instanceType) {
            "t4g.micro" -> InstanceType.of(InstanceClass.T4G, InstanceSize.MICRO)
            "t4g.small" -> InstanceType.of(InstanceClass.T4G, InstanceSize.SMALL)
            "t4g.medium" -> InstanceType.of(InstanceClass.T4G, InstanceSize.MEDIUM)
            else -> InstanceType.of(InstanceClass.T4G, InstanceSize.MICRO)
        }
    }
}
