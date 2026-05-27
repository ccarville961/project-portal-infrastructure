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

import org.yaml.snakeyaml.Yaml
import java.io.File

object ConfigLoader {
    fun load(
        brand: String,
        environment: String,
    ): PortalConfig {
        val configFile = File("brands/$brand/$environment.yml")

        require(configFile.exists()) {
            "Config file not found: ${configFile.path}"
        }

        val yaml = Yaml()
        val rawConfig =
            requireNotNull(yaml.load<Map<String, Any>>(configFile.inputStream())) {
                "Config file is empty: ${configFile.path}"
            }

        val vpc = mapValue(rawConfig, "vpc")
        val securityGroup = mapValue(rawConfig, "securityGroup")
        val rds = mapValue(rawConfig, "rds")
        val s3 = mapValue(rawConfig, "s3")
        val sqs = mapValue(rawConfig, "sqs")
        val ec2 = mapValue(rawConfig, "ec2")
        val loadBalancer = mapValue(rawConfig, "loadBalancer")
        val cloudWatch = mapValue(rawConfig, "cloudWatch")
        val lambda = mapValue(rawConfig, "lambda")
        val guardDuty = mapValue(rawConfig, "guardDuty")
        val uploadLifecycle = mapValue(rawConfig, "uploadLifecycle")
        val dns = mapValue(rawConfig, "dns")
        val certificate = mapValue(rawConfig, "certificate")
        val waf = mapValue(rawConfig, "waf")
        val cloudFront = mapValue(rawConfig, "cloudFront")
        val vpcEndpoints = mapValue(rawConfig, "vpcEndpoints")
        val logging = mapValue(rawConfig, "logging")
        val sns = mapValue(rawConfig, "sns")

        return PortalConfig(
            brand = stringValue(rawConfig, "brand"),
            environment = stringValue(rawConfig, "environment"),
            region = stringValue(rawConfig, "region"),
            vpc =
                VpcConfig(
                    cidr = stringValue(vpc, "cidr"),
                    maxAzs = intValue(vpc, "maxAzs"),
                    natGateways = intValue(vpc, "natGateways"),
                ),
            securityGroup =
                SecurityGroupConfig(
                    applicationPort = intValue(securityGroup, "applicationPort"),
                    databasePort = intValue(securityGroup, "databasePort"),
                ),
            rds =
                RdsConfig(
                    databaseName = stringValue(rds, "databaseName"),
                    allocatedStorageGb = intValue(rds, "allocatedStorageGb"),
                    backupRetentionDays = intValue(rds, "backupRetentionDays"),
                    multiAz = booleanValue(rds, "multiAz"),
                    deletionProtection = booleanValue(rds, "deletionProtection"),
                    postgresVersion = stringValue(rds, "postgresVersion"),
                    instanceType = stringValue(rds, "instanceType"),
                ),
            s3 =
                S3Config(
                    bucketNamePrefix = stringValue(s3, "bucketNamePrefix"),
                    versioned = booleanValue(s3, "versioned"),
                    lifecycleExpirationDays = intValue(s3, "lifecycleExpirationDays"),
                    enableUploadNotifications = booleanValue(s3, "enableUploadNotifications"),
                    enableMalwareScanning = booleanValue(s3, "enableMalwareScanning"),
                    enableScanResultTagging = booleanValue(s3, "enableScanResultTagging"),
                ),
            sqs =
                SqsConfig(
                    visibilityTimeoutSeconds = intValue(sqs, "visibilityTimeoutSeconds"),
                    retentionDays = intValue(sqs, "retentionDays"),
                    maxReceiveCount = intValue(sqs, "maxReceiveCount"),
                ),
            ec2 =
                Ec2Config(
                    instanceType = stringValue(ec2, "instanceType"),
                    desiredCapacity = intValue(ec2, "desiredCapacity"),
                    minCapacity = intValue(ec2, "minCapacity"),
                    maxCapacity = intValue(ec2, "maxCapacity"),
                    machineImageType = stringValue(ec2, "machineImageType"),
                    applicationPort = intValue(ec2, "applicationPort"),
                    enableCpuScaling = booleanValue(ec2, "enableCpuScaling"),
                    targetCpuUtilizationPercent = intValue(ec2, "targetCpuUtilizationPercent"),
                ),
            loadBalancer =
                LoadBalancerConfig(
                    internetFacing = booleanValue(loadBalancer, "internetFacing"),
                    listenerPort = intValue(loadBalancer, "listenerPort"),
                    enableHttps = booleanValue(loadBalancer, "enableHttps"),
                    httpsListenerPort = intValue(loadBalancer, "httpsListenerPort"),
                    redirectHttpToHttps = booleanValue(loadBalancer, "redirectHttpToHttps"),
                    healthCheckPath = stringValue(loadBalancer, "healthCheckPath"),
                    enableAccessLogs = booleanValue(loadBalancer, "enableAccessLogs"),
                    accessLogsPrefix = stringValue(loadBalancer, "accessLogsPrefix"),
                ),
            cloudWatch =
                CloudWatchConfig(
                    logRetentionDays = intValue(cloudWatch, "logRetentionDays"),
                    enableAlarms = booleanValue(cloudWatch, "enableAlarms"),
                    cpuAlarmThresholdPercent = intValue(cloudWatch, "cpuAlarmThresholdPercent"),
                    sqsVisibleMessagesThreshold = intValue(cloudWatch, "sqsVisibleMessagesThreshold"),
                    rdsCpuAlarmThresholdPercent = intValue(cloudWatch, "rdsCpuAlarmThresholdPercent"),
                    rdsFreeStorageThresholdBytes = longValue(cloudWatch, "rdsFreeStorageThresholdBytes"),
                ),
            lambda =
                LambdaConfig(
                    uploadProcessorMemoryMb = intValue(lambda, "uploadProcessorMemoryMb"),
                    uploadProcessorTimeoutSeconds = intValue(lambda, "uploadProcessorTimeoutSeconds"),
                    reservedConcurrentExecutions = intValue(lambda, "reservedConcurrentExecutions"),
                    enableUploadProcessor = booleanValue(lambda, "enableUploadProcessor"),
                ),
            guardDuty =
                GuardDutyConfig(
                    enableS3MalwareProtection = booleanValue(guardDuty, "enableS3MalwareProtection"),
                    enableObjectTagging = booleanValue(guardDuty, "enableObjectTagging"),
                    enableScanResultEvents = booleanValue(guardDuty, "enableScanResultEvents"),
                    malwareProtectionRoleName = stringValue(guardDuty, "malwareProtectionRoleName"),
                    quarantinePrefix = stringValue(guardDuty, "quarantinePrefix"),
                    cleanPrefix = stringValue(guardDuty, "cleanPrefix"),
                    uploadPrefix = stringValue(guardDuty, "uploadPrefix"),
                ),
            uploadLifecycle =
                UploadLifecycleConfig(
                    uploadPrefix = stringValue(uploadLifecycle, "uploadPrefix"),
                    cleanPrefix = stringValue(uploadLifecycle, "cleanPrefix"),
                    quarantinePrefix = stringValue(uploadLifecycle, "quarantinePrefix"),
                    auditTableName = stringValue(uploadLifecycle, "auditTableName"),
                    enableAuditRecords = booleanValue(uploadLifecycle, "enableAuditRecords"),
                ),
            dns =
                DnsConfig(
                    enableRoute53Record = booleanValue(dns, "enableRoute53Record"),
                    createHostedZone = booleanValue(dns, "createHostedZone"),
                    hostedZoneId = stringValue(dns, "hostedZoneId"),
                    hostedZoneDomainName = stringValue(dns, "hostedZoneDomainName"),
                    recordName = stringValue(dns, "recordName"),
                ),
            certificate =
                CertificateConfig(
                    enableCertificate = booleanValue(certificate, "enableCertificate"),
                    domainName = stringValue(certificate, "domainName"),
                ),
            waf =
                WafConfig(
                    enableWaf = booleanValue(waf, "enableWaf"),
                    rateLimit = intValue(waf, "rateLimit"),
                    enableAwsManagedRules = booleanValue(waf, "enableAwsManagedRules"),
                ),
            cloudFront =
                CloudFrontConfig(
                    enableCloudFront = booleanValue(cloudFront, "enableCloudFront"),
                    priceClass = stringValue(cloudFront, "priceClass"),
                    enableCompression = booleanValue(cloudFront, "enableCompression"),
                    defaultTtlSeconds = intValue(cloudFront, "defaultTtlSeconds"),
                ),
            vpcEndpoints =
                VpcEndpointsConfig(
                    enableS3Endpoint = booleanValue(vpcEndpoints, "enableS3Endpoint"),
                    enableCloudWatchLogsEndpoint = booleanValue(vpcEndpoints, "enableCloudWatchLogsEndpoint"),
                    enableSsmEndpoint = booleanValue(vpcEndpoints, "enableSsmEndpoint"),
                    enableSecretsManagerEndpoint = booleanValue(vpcEndpoints, "enableSecretsManagerEndpoint"),
                    enableSqsEndpoint = booleanValue(vpcEndpoints, "enableSqsEndpoint"),
                ),

            logging =
                LoggingConfig(
                    bucketNamePrefix = stringValue(logging, "bucketNamePrefix"),
                    lifecycleExpirationDays = intValue(logging, "lifecycleExpirationDays"),
                    enableAlbAccessLogs = booleanValue(logging, "enableAlbAccessLogs"),
                    albAccessLogsPrefix = stringValue(logging, "albAccessLogsPrefix"),
                    enableCloudFrontLogs = booleanValue(logging, "enableCloudFrontLogs"),
                    cloudFrontLogsPrefix = stringValue(logging, "cloudFrontLogsPrefix"),
                    enableWafLogs = booleanValue(logging, "enableWafLogs"),
                    wafLogsPrefix = stringValue(logging, "wafLogsPrefix"),
                ),

            sns =
                SnsConfig(
                    alertEmail = stringValue(sns, "alertEmail"),
                    enableEmailAlerts = booleanValue(sns, "enableEmailAlerts"),
                ),
        )
    }

    private fun mapValue(
        rawConfig: Map<String, Any>,
        key: String,
    ): Map<String, Any> {
        val value = rawConfig[key]

        require(value is Map<*, *>) {
            "Missing or invalid YAML section: $key"
        }

        return value.entries.associate { (entryKey, entryValue) ->
            entryKey.toString() to requireNotNull(entryValue) {
                "Null value found in YAML section: $key"
            }
        }
    }

    private fun stringValue(
        section: Map<String, Any>,
        key: String,
    ): String {
        return requireNotNull(section[key]) {
            "Missing required YAML value: $key"
        }.toString()
    }

    private fun intValue(
        section: Map<String, Any>,
        key: String,
    ): Int {
        val value =
            requireNotNull(section[key]) {
                "Missing required YAML integer value: $key"
            }

        return when (value) {
            is Int -> value
            is Number -> value.toInt()
            is String -> value.toInt()
            else -> error("Invalid integer value for YAML key: $key")
        }
    }

    private fun longValue(
        section: Map<String, Any>,
        key: String,
    ): Long {
        val value =
            requireNotNull(section[key]) {
                "Missing required YAML long value: $key"
            }

        return when (value) {
            is Long -> value
            is Number -> value.toLong()
            is String -> value.toLong()
            else -> error("Invalid long value for YAML key: $key")
        }
    }

    private fun booleanValue(
        section: Map<String, Any>,
        key: String,
    ): Boolean {
        val value =
            requireNotNull(section[key]) {
                "Missing required YAML boolean value: $key"
            }

        return when (value) {
            is Boolean -> value
            is String -> value.toBooleanStrict()
            else -> error("Invalid boolean value for YAML key: $key")
        }
    }
}
