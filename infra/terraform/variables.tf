variable "aws_region" {
  description = "AWS region for regional resources."
  type        = string
  default     = "ap-south-1"
}

variable "project_name" {
  description = "Short project name used in AWS resource names."
  type        = string
  default     = "redcatalyst-bbms"
}

variable "environment" {
  description = "Deployment environment name."
  type        = string
  default     = "prod"
}

variable "github_repository" {
  description = "GitHub repository in owner/name format, used by the GitHub Actions IAM role."
  type        = string
  default     = ""
}

variable "repository_url" {
  description = "HTTPS GitHub repository URL for Amplify, for example https://github.com/owner/repo."
  type        = string
  default     = ""
}

variable "github_access_token" {
  description = "GitHub personal access token for Amplify repository connection. Pass as TF_VAR_github_access_token."
  type        = string
  sensitive   = true
  default     = ""
}

variable "prod_branch" {
  description = "Production branch used for Amplify and production deploy workflows."
  type        = string
  default     = "prod"
}

variable "frontend_domain_name" {
  description = "Root frontend domain managed by Amplify. Leave empty to skip domain association."
  type        = string
  default     = "wallystudio.in"
}

variable "frontend_subdomain_prefixes" {
  description = "Amplify subdomain prefixes. Empty string means apex/root domain."
  type        = list(string)
  default     = ["", "www"]
}

variable "backend_api_url" {
  description = "Public backend API URL injected into Amplify build, for example https://api.wallystudio.in."
  type        = string
  default     = "http://localhost:8081"
}

variable "frontend_url" {
  description = "Public frontend URL used in backend email links."
  type        = string
  default     = "https://wallystudio.in"
}

variable "backend_acm_certificate_arn" {
  description = "Optional ACM certificate ARN for the backend ALB HTTPS listener."
  type        = string
  default     = ""
}

variable "vpc_cidr" {
  description = "VPC CIDR block."
  type        = string
  default     = "10.30.0.0/16"
}

variable "backend_instance_type" {
  description = "EC2 instance type for backend ASG."
  type        = string
  default     = "t3.micro"
}

variable "backend_min_size" {
  description = "Minimum backend ASG capacity."
  type        = number
  default     = 1
}

variable "backend_desired_capacity" {
  description = "Desired backend ASG capacity."
  type        = number
  default     = 1
}

variable "backend_max_size" {
  description = "Maximum backend ASG capacity."
  type        = number
  default     = 2
}

variable "db_instance_class" {
  description = "RDS instance class."
  type        = string
  default     = "db.t3.micro"
}

variable "db_allocated_storage" {
  description = "RDS allocated storage in GB."
  type        = number
  default     = 20
}

variable "db_name" {
  description = "Application database name."
  type        = string
  default     = "bbms"
}

variable "db_username" {
  description = "Application database username."
  type        = string
  default     = "bbms_admin"
}

variable "jwt_secret" {
  description = "JWT signing secret. Leave empty to generate one."
  type        = string
  sensitive   = true
  default     = ""
}

variable "mail_from" {
  description = "Sender email address used by the backend."
  type        = string
  default     = "bbms-no-reply@example.com"
}

variable "smtp_host" {
  description = "SMTP host."
  type        = string
  default     = "smtp.gmail.com"
}

variable "smtp_port" {
  description = "SMTP port."
  type        = string
  default     = "587"
}

variable "smtp_username" {
  description = "SMTP username."
  type        = string
  sensitive   = true
  default     = ""
}

variable "smtp_password" {
  description = "SMTP password or app password."
  type        = string
  sensitive   = true
  default     = ""
}

variable "razorpay_key" {
  description = "Razorpay key."
  type        = string
  sensitive   = true
  default     = "rzp_test_replace_me"
}

variable "razorpay_secret" {
  description = "Razorpay secret."
  type        = string
  sensitive   = true
  default     = "replace_me"
}

variable "allowed_cors_origins" {
  description = "Comma-separated CORS origins for the backend."
  type        = string
  default     = "http://localhost:5173,https://wallystudio.in,https://www.wallystudio.in"
}
