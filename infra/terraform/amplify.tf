resource "aws_amplify_app" "frontend" {
  count        = var.repository_url == "" ? 0 : 1
  name         = "${local.name_prefix}-frontend"
  repository   = var.repository_url
  access_token = var.github_access_token == "" ? null : var.github_access_token

  platform = "WEB"

  environment_variables = {
    VITE_API_URL = var.backend_api_url
  }

  build_spec = <<-YAML
    version: 1
    frontend:
      phases:
        preBuild:
          commands:
            - cd frontend
            - npm install -g pnpm@10
            - pnpm install --frozen-lockfile
        build:
          commands:
            - pnpm run build
      artifacts:
        baseDirectory: frontend/dist
        files:
          - '**/*'
      cache:
        paths:
          - frontend/node_modules/**/*
  YAML

  custom_rule {
    source = "/<*>"
    status = "404-200"
    target = "/index.html"
  }

  tags = local.common_tags
}

resource "aws_amplify_branch" "prod" {
  count       = var.repository_url == "" ? 0 : 1
  app_id      = aws_amplify_app.frontend[0].id
  branch_name = var.prod_branch
  framework   = "React"
  stage       = "PRODUCTION"

  enable_auto_build = true

  tags = local.common_tags
}

resource "aws_amplify_domain_association" "frontend" {
  count       = var.repository_url == "" || var.frontend_domain_name == "" ? 0 : 1
  app_id      = aws_amplify_app.frontend[0].id
  domain_name = var.frontend_domain_name

  dynamic "sub_domain" {
    for_each = var.frontend_subdomain_prefixes
    content {
      branch_name = aws_amplify_branch.prod[0].branch_name
      prefix      = sub_domain.value
    }
  }
}
