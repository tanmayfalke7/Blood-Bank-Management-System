resource "random_password" "db_password" {
  length  = 24
  special = false
}

resource "random_password" "jwt_secret" {
  count   = var.jwt_secret == "" ? 1 : 0
  length  = 64
  special = false
}

locals {
  resolved_jwt_secret = var.jwt_secret != "" ? var.jwt_secret : random_password.jwt_secret[0].result
}

resource "aws_ssm_parameter" "app" {
  for_each = {
    db_url               = "jdbc:mysql://${aws_db_instance.main.address}:3306/${var.db_name}?useSSL=true&serverTimezone=UTC&allowPublicKeyRetrieval=true"
    db_username          = var.db_username
    db_password          = random_password.db_password.result
    jwt_secret           = local.resolved_jwt_secret
    frontend_url         = var.frontend_url
    mail_from            = var.mail_from
    smtp_host            = var.smtp_host
    smtp_port            = var.smtp_port
    smtp_username        = var.smtp_username
    smtp_password        = var.smtp_password
    razorpay_key         = var.razorpay_key
    razorpay_secret      = var.razorpay_secret
    allowed_cors_origins = var.allowed_cors_origins
  }

  name      = "${local.parameter_prefix}/${each.key}"
  type      = contains(["db_password", "jwt_secret", "smtp_username", "smtp_password", "razorpay_key", "razorpay_secret"], each.key) ? "SecureString" : "String"
  value     = each.value
  overwrite = true

  tags = local.common_tags
}
