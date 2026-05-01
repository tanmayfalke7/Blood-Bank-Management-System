output "alb_dns_name" {
  description = "Backend ALB DNS name. Create Hostinger CNAME api -> this value."
  value       = aws_lb.backend.dns_name
}

output "backend_artifact_bucket" {
  description = "S3 bucket used by GitHub Actions for backend jar artifacts."
  value       = aws_s3_bucket.backend_artifacts.bucket
}

output "backend_asg_name" {
  description = "Backend Auto Scaling Group name."
  value       = aws_autoscaling_group.backend.name
}

output "rds_endpoint" {
  description = "Private RDS endpoint."
  value       = aws_db_instance.main.address
}

output "github_actions_role_arn" {
  description = "IAM role ARN for GitHub Actions OIDC. Empty until github_repository is set."
  value       = var.github_repository == "" ? "" : aws_iam_role.github_actions[0].arn
}

output "amplify_app_id" {
  description = "Amplify app ID. Empty until repository_url is set."
  value       = var.repository_url == "" ? "" : aws_amplify_app.frontend[0].id
}

output "amplify_default_domain" {
  description = "Amplify default domain. Empty until repository_url is set."
  value       = var.repository_url == "" ? "" : aws_amplify_app.frontend[0].default_domain
}

output "amplify_domain_dns_records" {
  description = "DNS records to add in Hostinger after Amplify creates domain association."
  value       = var.repository_url == "" || var.frontend_domain_name == "" ? [] : aws_amplify_domain_association.frontend[0].sub_domain
}
