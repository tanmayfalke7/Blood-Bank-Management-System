# AWS Production Deployment

This deployment uses Amplify for the React frontend and EC2 Auto Scaling behind an Application Load Balancer for the Spring Boot backend. RDS MySQL is private inside the VPC.

## Branch Strategy

Use a dedicated production branch named `prod`.

- Develop and test changes on feature branches.
- Merge finished work into `master` or your main development branch.
- Promote to production by merging `master` into `prod`.
- Amplify and backend deployment workflows run from `prod`.

## AWS Architecture

- Frontend: AWS Amplify Hosting, with Amplify-managed CloudFront.
- Backend: Application Load Balancer, Auto Scaling Group, EC2, systemd Spring Boot service.
- Database: RDS MySQL Single-AZ, private subnets.
- Secrets: SSM Parameter Store.
- Artifacts: private S3 bucket for backend jar files.
- Domain: Hostinger DNS records are added manually.

## First-Time Setup

1. Create the `prod` branch in GitHub.
2. Create a local Terraform variables file:

```bash
cp infra/terraform/terraform.tfvars.example infra/terraform/terraform.tfvars
```

3. Update these values in `terraform.tfvars`:

- `github_repository`
- `repository_url`
- `github_access_token`
- `smtp_username`
- `smtp_password`
- `razorpay_key`
- `razorpay_secret`
- `jwt_secret`

4. Apply Terraform:

```bash
cd infra/terraform
terraform init
terraform plan
terraform apply
```

5. Add Hostinger DNS records:

- Frontend records shown by Amplify domain association.
- `api.wallystudio.in` CNAME to the Terraform output `alb_dns_name`.

6. Add GitHub repository secrets:

- `AWS_REGION`
- `AWS_ROLE_TO_ASSUME`
- `BACKEND_ARTIFACT_BUCKET`
- `PROJECT_NAME`

Use Terraform outputs for `AWS_ROLE_TO_ASSUME` and `BACKEND_ARTIFACT_BUCKET`.

## Backend HTTPS

The backend ALB supports HTTPS when `backend_acm_certificate_arn` is provided.

For first setup, you can deploy HTTP temporarily. For production, create or request an ACM certificate for `api.wallystudio.in`, validate it through Hostinger DNS, then set:

```hcl
backend_api_url            = "https://api.wallystudio.in"
backend_acm_certificate_arn = "arn:aws:acm:REGION:ACCOUNT:certificate/..."
```

Run `terraform apply` again.

## Deploy Flow

Frontend:

- Push to `prod`.
- Amplify builds `frontend/` and deploys automatically.

Backend:

- Push backend changes to `prod`.
- GitHub Actions builds the jar.
- The jar uploads to S3.
- Running backend EC2 instances restart through SSM.

## Destroy

To remove AWS infrastructure:

```bash
cd infra/terraform
terraform destroy
```

Remove Hostinger DNS records manually afterward.

## Cost Guardrails

- Keep ASG desired capacity at `1` while using Free Tier credits.
- Keep RDS Single-AZ and micro-sized.
- Avoid NAT Gateway until you really need private EC2 subnets.
- Create AWS Budgets alerts at low thresholds like 1, 5, and 10 USD.
