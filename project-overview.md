# Project Overview

## Project Name

Portal Infrastructure Template

---

# Purpose

The Portal Infrastructure Template is a reusable, modular, and extensible AWS CDK v2 infrastructure platform designed to rapidly provision scalable, secure, and cost-conscious cloud environments for future applications and projects.

The goal of the platform is to allow any developer or engineering team with an AWS account to deploy a production-capable infrastructure foundation without requiring manual AWS Console configuration.

The project is intentionally designed as an infrastructure accelerator/template rather than a single application-specific deployment.

---

# Current Status

| Property | Value |
|---|---|
| Current Version | 0.1.0 |
| Status | Pre-production reusable infrastructure foundation |
| Deployment Model | AWS CDK v2 |
| Language | Kotlin |
| Cloud Provider | AWS |
| CI/CD | GitHub Actions |
| Multi-Environment Support | Yes |
| Multi-Project Support | Yes |

---

# Current Capabilities

The platform currently provisions:

- VPC networking
- Public/private subnets
- Security groups
- EC2 Auto Scaling Groups
- Application Load Balancers
- PostgreSQL RDS databases
- S3 object storage
- SQS queues and DLQs
- Lambda upload processing
- CloudWatch monitoring
- SNS alerting
- Upload lifecycle management
- VPC endpoints
- GitHub Actions CI/CD workflows
- Placeholder integrations for:
    - Route53
    - ACM
    - WAF
    - CloudFront
    - GuardDuty

---

# Architectural Goals

The platform is designed around the following principles:

## Reusability

Infrastructure should be reusable across multiple future projects with minimal configuration changes.

## Modularity

Each AWS service is isolated into its own component and context structure.

## Security

Secure-by-default architecture with private networking, IAM least privilege, upload lifecycle isolation, and future-ready malware scanning integration.

## Cost Optimisation

Services are designed with configurable and cost-conscious defaults suitable for staging and small production workloads.

## Scalability

The infrastructure is intended to scale from development/staging environments through to enterprise production deployments.

## Environment Isolation

Each environment is independently configurable through YAML configuration.

---

# Configuration Model

The platform uses a brand/environment-driven configuration structure.

Example:

```text
brands/
  project-portal/
    staging.yml
    production.yml
```

Infrastructure behaviour is controlled through configuration rather than code changes.

This allows:

- Easy project onboarding
- Environment isolation
- Optional service enablement
- Cost-based scaling decisions
- Multi-brand support

---

# AWS Services Used

## VPC

Provides isolated networking and subnet architecture.

### Benefits

- Network isolation
- Private workloads
- Security segmentation
- Scalable network design

### Cost Considerations

- NAT Gateway count configurable
- VPC endpoints reduce NAT traffic costs

---

## Security Groups

Provides network-level access control between services.

### Benefits

- Database isolation
- ALB ingress control
- Internal service protection

---

## EC2 Auto Scaling Group

Hosts scalable application compute instances.

### Benefits

- Horizontal scaling
- Self-healing infrastructure
- Cost control through instance sizing
- Flexible application hosting

### Cost Considerations

- Instance type configurable
- Min/max capacity configurable
- Suitable for smaller workloads before ECS migration

---

## Application Load Balancer (ALB)

Provides application ingress and traffic distribution.

### Benefits

- Health checks
- High availability
- Scalable routing
- HTTPS-ready architecture

---

## PostgreSQL RDS

Managed relational database platform.

### Benefits

- Automated backups
- Managed patching
- Multi-AZ support
- Secrets Manager integration

### Cost Considerations

- Storage configurable
- Multi-AZ optional
- Instance sizing configurable

---

## S3

Provides object storage and upload processing integration.

### Benefits

- Highly durable storage
- Lifecycle management
- Event-driven integrations
- Secure upload architecture

---

## SQS

Provides asynchronous event processing.

### Benefits

- Reliable upload processing
- Queue durability
- Retry handling
- Dead Letter Queue support

---

## Lambda

Processes upload events asynchronously.

### Benefits

- Serverless processing
- Scalable event handling
- Upload lifecycle automation
- Future malware scanning integration

---

## CloudWatch

Provides monitoring and alerting.

### Benefits

- Operational visibility
- Alarm monitoring
- Queue monitoring
- Database monitoring
- Application observability

---

## SNS

Provides operational notifications and alert delivery.

### Benefits

- Centralised alerting
- Email/SMS integration
- Monitoring integration

---

## VPC Endpoints

Provides private AWS service connectivity.

### Benefits

- Reduced NAT Gateway costs
- Improved security
- Private AWS API access

### Current Endpoints

- S3
- SQS
- CloudWatch Logs
- Secrets Manager
- SSM

---

# Upload Lifecycle Architecture

The platform includes a secure upload processing design.

```text
User Upload
  ↓
S3 uploads/
  ↓
SQS Queue
  ↓
Lambda Processor
  ↓
clean/ OR quarantine/
  ↓
Audit metadata stored in RDS
```

This architecture is designed to support future malware scanning integration.

---

# Optional / Placeholder Services

The following services are intentionally configurable and currently implemented as placeholders until required:

| Service | Purpose |
|---|---|
| ACM | HTTPS certificates |
| Route53 | DNS management |
| WAF | Web Application Firewall |
| CloudFront | CDN and edge caching |
| GuardDuty | Malware and threat detection |

This allows:

- Cost control
- Simpler initial deployments
- Gradual platform maturity
- Reduced AWS complexity for smaller projects

---

# Cost Optimisation Strategy

The platform includes several cost-conscious design choices:

- Small EC2 defaults
- Small RDS defaults
- Optional Multi-AZ
- Optional CloudFront
- Optional WAF
- VPC endpoints to reduce NAT traffic
- Configurable scaling
- Placeholder enterprise services until needed

Recommended environments:

| Environment | Recommended Configuration |
|---|---|
| Staging | Single AZ, minimal sizing |
| Production | Multi-AZ, scaling enabled |

---

# CI/CD Strategy

The platform includes GitHub Actions workflows for:

## Build Validation

- Gradle build validation
- Kotlin compilation
- CDK synth validation

## Deployment Workflow

Supports:

- Manual deployment
- Brand selection
- Environment selection
- Region selection
- GitHub environment protection

---

# Versioning Strategy

## 0.1.0

Reusable infrastructure foundation completed.

## 0.2.0

Real ACM, Route53, WAF, and HTTPS integrations.

## 0.3.0

Real malware scanning and upload audit integration.

## 1.0.0

Production-ready reusable infrastructure platform.

---

# Production Readiness Status

The project is currently considered:

```text
Pre-production reusable infrastructure foundation
```

The following remain before production readiness:

- Real HTTPS/ACM implementation
- Real WAF implementation
- Real Route53 integration
- Real CloudFront integration
- Real malware scanning
- Upload audit persistence implementation
- IAM permission review
- Production deployment testing
- Operational runbooks
- Backup/recovery validation

---

# Future Enhancements

Potential future enhancements include:

- ECS/Fargate migration
- Blue/green deployments
- Cross-account deployments
- SecurityHub integration
- AWS Config integration
- Centralised logging
- Automated database migrations
- Real-time malware scanning
- CDN optimisation
- Auto-scaling improvements

---

# Summary

The Portal Infrastructure Template provides a reusable AWS infrastructure accelerator intended to reduce engineering effort, standardise cloud deployments, improve security consistency, and accelerate application delivery for future projects.

The project is designed to evolve incrementally from a reusable infrastructure foundation into a fully production-ready enterprise cloud platform.