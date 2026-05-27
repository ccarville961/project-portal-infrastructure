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

package com.projectportal.infrastructure.config

data class PortalConfig(
    val brand: String,
    val environment: String,
    val region: String,
    val vpc: VpcConfig,
    val securityGroup: SecurityGroupConfig,
    val rds: RdsConfig,
    val s3: S3Config,
    val sqs: SqsConfig,
    val ec2: Ec2Config,
    val loadBalancer: LoadBalancerConfig,
    val cloudWatch: CloudWatchConfig,
    val lambda: LambdaConfig,
    val guardDuty: GuardDutyConfig,
    val uploadLifecycle: UploadLifecycleConfig,
    val dns: DnsConfig,
    val certificate: CertificateConfig,
    val waf: WafConfig,
    val cloudFront: CloudFrontConfig,
    val vpcEndpoints: VpcEndpointsConfig,
    val logging: LoggingConfig,
    val sns: SnsConfig,
)

data class VpcConfig(
    val cidr: String,
    val maxAzs: Int,
    val natGateways: Int,
)

data class SecurityGroupConfig(
    val applicationPort: Int,
    val databasePort: Int,
)

data class RdsConfig(
    val databaseName: String,
    val allocatedStorageGb: Int,
    val backupRetentionDays: Int,
    val multiAz: Boolean,
    val deletionProtection: Boolean,
    val postgresVersion: String,
    val instanceType: String,
)

data class S3Config(
    val bucketNamePrefix: String,
    val versioned: Boolean,
    val lifecycleExpirationDays: Int,
    val enableUploadNotifications: Boolean,
    val enableMalwareScanning: Boolean,
    val enableScanResultTagging: Boolean,
)

data class SqsConfig(
    val visibilityTimeoutSeconds: Int,
    val retentionDays: Int,
    val maxReceiveCount: Int,
)

data class Ec2Config(
    val instanceType: String,
    val desiredCapacity: Int,
    val minCapacity: Int,
    val maxCapacity: Int,
    val machineImageType: String,
    val applicationPort: Int,
    val enableCpuScaling: Boolean,
    val targetCpuUtilizationPercent: Int,
)

data class LoadBalancerConfig(
    val internetFacing: Boolean,
    val listenerPort: Int,
    val enableHttps: Boolean,
    val httpsListenerPort: Int,
    val redirectHttpToHttps: Boolean,
    val healthCheckPath: String,
    val enableAccessLogs: Boolean,
    val accessLogsPrefix: String,
)

data class CloudWatchConfig(
    val logRetentionDays: Int,
    val enableAlarms: Boolean,
    val cpuAlarmThresholdPercent: Int,
    val sqsVisibleMessagesThreshold: Int,
    val rdsCpuAlarmThresholdPercent: Int,
    val rdsFreeStorageThresholdBytes: Long,
)

data class LambdaConfig(
    val uploadProcessorMemoryMb: Int,
    val uploadProcessorTimeoutSeconds: Int,
    val reservedConcurrentExecutions: Int,
    val enableUploadProcessor: Boolean,
)

data class GuardDutyConfig(
    val enableS3MalwareProtection: Boolean,
    val enableObjectTagging: Boolean,
    val enableScanResultEvents: Boolean,
    val malwareProtectionRoleName: String,
    val quarantinePrefix: String,
    val cleanPrefix: String,
    val uploadPrefix: String,
)

data class UploadLifecycleConfig(
    val uploadPrefix: String,
    val cleanPrefix: String,
    val quarantinePrefix: String,
    val auditTableName: String,
    val enableAuditRecords: Boolean,
)

data class DnsConfig(
    val enableRoute53Record: Boolean,
    val createHostedZone: Boolean,
    val hostedZoneId: String,
    val hostedZoneDomainName: String,
    val recordName: String,
)

data class CertificateConfig(
    val enableCertificate: Boolean,
    val domainName: String,
)

data class WafConfig(
    val enableWaf: Boolean,
    val rateLimit: Int,
    val enableAwsManagedRules: Boolean,
)

data class CloudFrontConfig(
    val enableCloudFront: Boolean,
    val priceClass: String,
    val enableCompression: Boolean,
    val defaultTtlSeconds: Int,
)

data class VpcEndpointsConfig(
    val enableS3Endpoint: Boolean,
    val enableCloudWatchLogsEndpoint: Boolean,
    val enableSsmEndpoint: Boolean,
    val enableSecretsManagerEndpoint: Boolean,
    val enableSqsEndpoint: Boolean,
)

data class LoggingConfig(
    val bucketNamePrefix: String,
    val lifecycleExpirationDays: Int,
    val enableAlbAccessLogs: Boolean,
    val albAccessLogsPrefix: String,
    val enableCloudFrontLogs: Boolean,
    val cloudFrontLogsPrefix: String,
    val enableWafLogs: Boolean,
    val wafLogsPrefix: String,
)

data class SnsConfig(
    val alertEmail: String,
    val enableEmailAlerts: Boolean,
)
