package com.projectportal.infrastructure.cloudwatch.component

import com.projectportal.infrastructure.cloudwatch.context.CloudWatchContext
import software.amazon.awscdk.Duration
import software.amazon.awscdk.Stack
import software.amazon.awscdk.Tags
import software.amazon.awscdk.services.autoscaling.AutoScalingGroup
import software.amazon.awscdk.services.cloudwatch.Alarm
import software.amazon.awscdk.services.cloudwatch.ComparisonOperator
import software.amazon.awscdk.services.cloudwatch.Metric
import software.amazon.awscdk.services.cloudwatch.MetricOptions
import software.amazon.awscdk.services.cloudwatch.TreatMissingData
import software.amazon.awscdk.services.cloudwatch.actions.SnsAction
import software.amazon.awscdk.services.elasticloadbalancingv2.ApplicationLoadBalancer
import software.amazon.awscdk.services.elasticloadbalancingv2.ApplicationTargetGroup
import software.amazon.awscdk.services.elasticloadbalancingv2.HttpCodeElb
import software.amazon.awscdk.services.lambda.Function
import software.amazon.awscdk.services.rds.DatabaseInstance
import software.amazon.awscdk.services.sns.ITopic
import software.amazon.awscdk.services.sqs.Queue

class CloudWatchComponent(
    stack: Stack,
    id: String,
    autoScalingGroup: AutoScalingGroup,
    uploadQueue: Queue,
    deadLetterQueue: Queue,
    database: DatabaseInstance,
    alertTopic: ITopic,
    targetGroup: ApplicationTargetGroup,
    loadBalancer: ApplicationLoadBalancer,
    uploadProcessorFunction: Function,
    context: CloudWatchContext,
) {
    init {
        if (context.enableAlarms) {
            val ec2CpuAlarm =
                Alarm.Builder.create(stack, "${id}Ec2CpuAlarm")
                    .alarmName("${context.brand}-${context.environment}-ec2-high-cpu")
                    .metric(
                        Metric.Builder.create()
                            .namespace("AWS/EC2")
                            .metricName("CPUUtilization")
                            .dimensionsMap(
                                mapOf(
                                    "AutoScalingGroupName" to autoScalingGroup.autoScalingGroupName,
                                ),
                            )
                            .statistic("Average")
                            .period(Duration.minutes(5))
                            .build(),
                    )
                    .threshold(context.cpuAlarmThresholdPercent.toDouble())
                    .evaluationPeriods(2)
                    .datapointsToAlarm(2)
                    .comparisonOperator(ComparisonOperator.GREATER_THAN_OR_EQUAL_TO_THRESHOLD)
                    .treatMissingData(TreatMissingData.NOT_BREACHING)
                    .build()

            val sqsQueueDepthAlarm =
                Alarm.Builder.create(stack, "${id}SqsQueueDepthAlarm")
                    .alarmName("${context.brand}-${context.environment}-sqs-visible-messages")
                    .metric(
                        uploadQueue.metricApproximateNumberOfMessagesVisible(
                            MetricOptions.builder()
                                .period(Duration.minutes(5))
                                .build(),
                        ),
                    )
                    .threshold(context.sqsVisibleMessagesThreshold.toDouble())
                    .evaluationPeriods(1)
                    .comparisonOperator(ComparisonOperator.GREATER_THAN_OR_EQUAL_TO_THRESHOLD)
                    .treatMissingData(TreatMissingData.NOT_BREACHING)
                    .build()

            val sqsDeadLetterAlarm =
                Alarm.Builder.create(stack, "${id}SqsDeadLetterAlarm")
                    .alarmName("${context.brand}-${context.environment}-sqs-dlq-messages")
                    .metric(
                        deadLetterQueue.metricApproximateNumberOfMessagesVisible(
                            MetricOptions.builder()
                                .period(Duration.minutes(5))
                                .build(),
                        ),
                    )
                    .threshold(1.0)
                    .evaluationPeriods(1)
                    .comparisonOperator(ComparisonOperator.GREATER_THAN_OR_EQUAL_TO_THRESHOLD)
                    .treatMissingData(TreatMissingData.NOT_BREACHING)
                    .build()

            val rdsCpuAlarm =
                Alarm.Builder.create(stack, "${id}RdsCpuAlarm")
                    .alarmName("${context.brand}-${context.environment}-rds-high-cpu")
                    .metric(database.metricCPUUtilization())
                    .threshold(context.rdsCpuAlarmThresholdPercent.toDouble())
                    .evaluationPeriods(2)
                    .datapointsToAlarm(2)
                    .comparisonOperator(ComparisonOperator.GREATER_THAN_OR_EQUAL_TO_THRESHOLD)
                    .treatMissingData(TreatMissingData.NOT_BREACHING)
                    .build()

            val rdsStorageAlarm =
                Alarm.Builder.create(stack, "${id}RdsFreeStorageAlarm")
                    .alarmName("${context.brand}-${context.environment}-rds-low-free-storage")
                    .metric(database.metricFreeStorageSpace())
                    .threshold(context.rdsFreeStorageThresholdBytes.toDouble())
                    .evaluationPeriods(1)
                    .comparisonOperator(ComparisonOperator.LESS_THAN_OR_EQUAL_TO_THRESHOLD)
                    .treatMissingData(TreatMissingData.NOT_BREACHING)
                    .build()

            val unhealthyHostsAlarm =
                Alarm.Builder.create(stack, "${id}AlbUnhealthyHostsAlarm")
                    .alarmName("${context.brand}-${context.environment}-alb-unhealthy-hosts")
                    .metric(targetGroup.metrics.unhealthyHostCount())
                    .threshold(1.0)
                    .evaluationPeriods(1)
                    .comparisonOperator(ComparisonOperator.GREATER_THAN_OR_EQUAL_TO_THRESHOLD)
                    .treatMissingData(TreatMissingData.NOT_BREACHING)
                    .build()

            val targetResponseTimeAlarm =
                Alarm.Builder.create(stack, "${id}AlbTargetResponseTimeAlarm")
                    .alarmName("${context.brand}-${context.environment}-alb-high-response-time")
                    .metric(targetGroup.metrics.targetResponseTime())
                    .threshold(2.0)
                    .evaluationPeriods(2)
                    .comparisonOperator(ComparisonOperator.GREATER_THAN_OR_EQUAL_TO_THRESHOLD)
                    .treatMissingData(TreatMissingData.NOT_BREACHING)
                    .build()

            val albFiveXxAlarm =
                Alarm.Builder.create(stack, "${id}AlbFiveXxAlarm")
                    .alarmName("${context.brand}-${context.environment}-alb-5xx-errors")
                    .metric(loadBalancer.metrics.httpCodeElb(HttpCodeElb.ELB_5XX_COUNT))
                    .threshold(5.0)
                    .evaluationPeriods(1)
                    .comparisonOperator(ComparisonOperator.GREATER_THAN_OR_EQUAL_TO_THRESHOLD)
                    .treatMissingData(TreatMissingData.NOT_BREACHING)
                    .build()

            val lambdaErrorsAlarm =
                Alarm.Builder.create(stack, "${id}LambdaErrorsAlarm")
                    .alarmName("${context.brand}-${context.environment}-lambda-errors")
                    .metric(uploadProcessorFunction.metricErrors())
                    .threshold(1.0)
                    .evaluationPeriods(1)
                    .comparisonOperator(ComparisonOperator.GREATER_THAN_OR_EQUAL_TO_THRESHOLD)
                    .treatMissingData(TreatMissingData.NOT_BREACHING)
                    .build()

            val lambdaThrottlesAlarm =
                Alarm.Builder.create(stack, "${id}LambdaThrottlesAlarm")
                    .alarmName("${context.brand}-${context.environment}-lambda-throttles")
                    .metric(uploadProcessorFunction.metricThrottles())
                    .threshold(1.0)
                    .evaluationPeriods(1)
                    .comparisonOperator(ComparisonOperator.GREATER_THAN_OR_EQUAL_TO_THRESHOLD)
                    .treatMissingData(TreatMissingData.NOT_BREACHING)
                    .build()

            listOf(
                ec2CpuAlarm,
                sqsQueueDepthAlarm,
                sqsDeadLetterAlarm,
                rdsCpuAlarm,
                rdsStorageAlarm,
                unhealthyHostsAlarm,
                targetResponseTimeAlarm,
                albFiveXxAlarm,
                lambdaErrorsAlarm,
                lambdaThrottlesAlarm,
            ).forEach {
                it.addAlarmAction(SnsAction(alertTopic))
                Tags.of(it).add("Brand", context.brand)
                Tags.of(it).add("Environment", context.environment)
                Tags.of(it).add("ManagedBy", "CDK")
                Tags.of(it).add("Project", "PortalInfrastructure")
            }
        }
    }
}
