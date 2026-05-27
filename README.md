# Portal Infrastructure Template

A reusable, modular, extensible, and production-oriented AWS CDK v2 infrastructure platform for deploying scalable, secure, observable, and cost-conscious applications across multiple brands, environments, and AWS accounts.

This platform is designed to allow any developer with access to an AWS account to rapidly provision a complete infrastructure foundation without manually configuring AWS services through the AWS Console.

The architecture follows a modular multi-stack design pattern and supports configurable enterprise-grade integrations such as WAF, CloudFront, GuardDuty Malware Protection, Route53, ACM, CloudWatch monitoring, SNS alerting, infrastructure logging, VPC networking, secure upload processing pipelines, and CI/CD deployment workflows.

---

# Current Status

| Property | Value |
|---|---|
| Current Version | 0.2.0 |
| Infrastructure Status | Production-oriented |
| Deployment Validation | Pending first real AWS deployment |
| AWS CDK Version | v2 |
| Java Version | 21 |
| Gradle Version | 8+ |
| Node.js Version | 22+ |

---

# Core Design Goals

The platform has been designed around the following objectives:

- Infrastructure-as-Code only
- No AWS account IDs hardcoded into source code
- No AWS credentials stored in the repository
- Environment-driven deployments
- Multi-brand reusable architecture
- Modular stack isolation
- Production-safe defaults
- Secure-by-default networking
- Least-privilege IAM access
- Config-driven optional enterprise services
- Cost-conscious infrastructure defaults
- Local development support without requiring active AWS credentials
- Deployment portability across AWS accounts and regions

---

# High-Level Architecture

```text
Users
  ↓
CloudFront (optional)
  ↓
WAF (optional)
  ↓
Application Load Balancer
  ↓
EC2 Auto Scaling Group
  ↓
PostgreSQL RDS

Uploads
  ↓
S3 uploads/
  ↓
SQS Queue
  ↓
Lambda Upload Processor
  ↓
GuardDuty Malware Protection
  ↓
clean/ OR quarantine/
  ↓
Audit metadata stored in API database

Infrastructure Logs
  ↓
Dedicated Logging Bucket
  ├── ALB Logs
  ├── CloudFront Logs
  └── Future WAF Logs
```

---

# Stack Architecture

The platform uses a multi-stack deployment model to improve isolation, maintainability, and deployment safety.

| Stack | Responsibility |
|---|---|
| Core Stack | Networking, Security Groups, RDS, SNS |
| Application Stack | EC2, ALB, S3, Lambda, SQS |
| Operations Stack | CloudWatch, WAF, CloudFront, GuardDuty |

---

# Features

## Networking

- VPC creation
- Public subnets
- Private subnets
- Internet Gateway
- Route tables
- Security Groups
- VPC Endpoints
- Cost-optimised endpoint routing
- Configurable subnet architecture
- Environment-isolated networking

## Compute

- EC2 Auto Scaling Groups
- Application Load Balancer (ALB)
- Health checks
- Launch templates
- IAM instance profiles
- HTTP support
- HTTPS listener support
- HTTP → HTTPS redirect support
- ALB access logging
- Auto Scaling integration

## Database

- PostgreSQL RDS
- Secrets Manager integration
- Backup retention configuration
- Deletion protection
- Multi-AZ configuration support
- Environment-driven sizing
- Private subnet deployment
- RDS security group isolation

## Storage & Upload Processing

- S3 upload bucket
- Lifecycle policies
- Secure upload prefixes
- SQS upload queue
- Dead Letter Queue (DLQ)
- Lambda upload processor
- Upload lifecycle management:
    - uploads/
    - clean/
    - quarantine/
- Malware scan result processing
- Secure object movement workflow
- Structured upload event processing

## Monitoring, Logging & Alerting

- CloudWatch alarms
- SNS notifications
- Queue monitoring
- EC2 monitoring
- RDS monitoring
- Lambda monitoring
- ALB health alarms
- ALB response time alarms
- ALB 5XX alarms
- Lambda error alarms
- Lambda throttle alarms
- Dedicated infrastructure logging bucket
- ALB access logging
- CloudFront logging support
- Log lifecycle retention policies

## Security

- IAM least-privilege architecture
- Lambda deployed inside the VPC
- Dedicated Lambda security group
- RDS access restricted by security group rules
- WAF integration
- GuardDuty Malware Protection integration
- GuardDuty scan-result event routing
- HTTPS/ACM integration
- Secure upload lifecycle architecture
- Dedicated infrastructure logging
- Malware protection event processing
- S3 block public access
- SSL enforcement

## Edge & DNS

- Route53 DNS record support
- ACM certificate integration
- HTTPS listener support on ALB
- CloudFront distribution support
- CloudFront logging support
- Configurable edge services

## CI/CD

- GitHub Actions build validation
- GitHub Actions deployment workflow
- CDK synth validation
- Multi-stack deployment support
- Environment-driven deployments
- Brand-driven deployments
- Production deployment protections

---

# Project Structure

```text
project-portal-infrastructure-v2/
├── brands/
│   └── project-portal/
│       ├── staging.yml
│       └── production.yml
│
├── lambda/
│   └── upload-processor/
│       ├── index.js
│       └── package.json
│
├── src/main/kotlin/com/projectportal/infrastructure/
│   ├── certificate/
│   ├── cloudfront/
│   ├── cloudwatch/
│   ├── config/
│   ├── dns/
│   ├── ec2/
│   ├── guardduty/
│   ├── lambda/
│   ├── loadbalancer/
│   ├── logging/
│   ├── rds/
│   ├── s3/
│   ├── securitygroup/
│   ├── sns/
│   ├── sqs/
│   ├── stacks/
│   ├── uploadlifecycle/
│   ├── vpc/
│   ├── vpcendpoints/
│   └── waf/
│
├── .github/workflows/
│   ├── build.yml
│   └── deploy.yml
│
├── docs/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

# Environment Configuration

Infrastructure configuration is driven through YAML files.

Example:

```text
brands/project-portal/staging.yml
brands/project-portal/production.yml
```

Example configuration:

```yaml
brand: project-portal
environment: staging
region: eu-west-1
```

All infrastructure behaviour is controlled through configuration.

This includes:

- EC2 sizing
- RDS sizing
- ALB settings
- WAF enablement
- CloudFront enablement
- Route53 enablement
- ACM enablement
- GuardDuty Malware Protection
- Logging behaviour
- Lifecycle policies
- Monitoring thresholds

---

# Prerequisites

The following tools must be installed locally:

- Java 21
- Gradle 8+
- Node.js 22+
- AWS CLI
- AWS CDK v2

Install CDK globally:

```bash
npm install -g aws-cdk
```

---

# AWS Authentication

Authenticate using either:

```bash
aws configure
```

or:

```bash
aws sso login --profile your-profile
```

Then export:

```bash
export AWS_PROFILE=your-profile
export CDK_DEFAULT_ACCOUNT=$(aws sts get-caller-identity --query Account --output text)
export CDK_DEFAULT_REGION=eu-west-1
```

---

# Bootstrap CDK

Before deploying into a new AWS account:

```bash
cdk bootstrap
```

---

# Local Development

The project supports local infrastructure validation without requiring active AWS deployments.

Validate Kotlin/CDK build:

```bash
./gradlew clean build
```

Optional synth validation:

```bash
cdk synth -c brand=project-portal -c environment=staging
```

The platform is designed so that AWS account credentials are only required when performing real deployments.

---

# Deploy Infrastructure

## Deploy All Stacks

### Staging

```bash
cdk deploy --all -c brand=project-portal -c environment=staging
```

### Production

```bash
cdk deploy --all -c brand=project-portal -c environment=production
```

---

# Adding a New Brand / Project

## 1. Create a new configuration folder

```text
brands/my-project/
```

## 2. Add environment configuration files

```text
staging.yml
production.yml
```

## 3. Configure infrastructure

```yaml
brand: my-project
environment: staging
region: eu-west-1
```

## 4. Deploy infrastructure

```bash
cdk deploy --all -c brand=my-project -c environment=staging
```

---

# Cost Optimisation

The platform is designed with cost-conscious defaults:

- Small EC2 instance defaults
- Small RDS defaults
- VPC endpoints reduce NAT costs
- Optional CloudFront/WAF
- Configurable Multi-AZ
- Lifecycle cleanup policies
- Dedicated log retention policies
- Config-driven optional enterprise services

Recommended:

| Environment | Recommendation |
|---|---|
| Staging | Minimal sizing, single AZ |
| Production | Multi-AZ, scaling enabled |

---

# Config-Controlled Enterprise Services

The following services are implemented but disabled by default for cost and deployment safety:

- CloudFront
- WAF
- ACM Certificates
- Route53 DNS records
- GuardDuty Malware Protection
- CloudFront logging
- HTTPS listeners

These services can be enabled through YAML configuration when real domain, certificate, and security requirements are available.

---

# GitHub Actions

## Build Validation

Automatically validates:

- Gradle build
- Kotlin compilation
- CDK synth

Workflow:

```text
.github/workflows/build.yml
```

## Deployment Workflow

Manual deployment workflow:

```text
.github/workflows/deploy.yml
```

Supports:

- Brand selection
- Environment selection
- AWS region selection
- GitHub environment protection
- Multi-stack deployments

---

# Recommended GitHub Environments

Create:

```text
staging
production
```

Recommended production protections:

- Required reviewers
- Restricted deployments
- Protected secrets

---

# Operational Recommendations

Recommended production operational practices:

- Enable Multi-AZ in production
- Enable HTTPS listeners
- Enable WAF in production
- Enable CloudFront for global delivery
- Configure SNS alert subscriptions
- Monitor CloudWatch alarms
- Review ALB access logs regularly
- Enable GuardDuty Malware Protection for uploads
- Use dedicated AWS accounts per environment where possible

---

# Future Enhancements

Potential future improvements include:

- GuardDuty automated remediation workflows
- API-owned database migration implementation
- ECS/Fargate migration
- Blue/green deployments
- Cross-account deployments
- SecurityHub integration
- AWS Config integration
- CDN optimisation
- Cost dashboards
- Centralised observability platform
- OpenSearch log analytics
- Centralised SIEM integrations

---

# License

This project is licensed under the MIT License.

---

# Disclaimer

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE, AND NON-INFRINGEMENT.