resource "aws_s3_bucket" "backend_artifacts" {
  bucket_prefix = "${replace(local.name_prefix, "_", "-")}-artifacts-"

  tags = merge(local.common_tags, {
    Name = "${local.name_prefix}-backend-artifacts"
  })
}

resource "aws_s3_bucket_public_access_block" "backend_artifacts" {
  bucket                  = aws_s3_bucket.backend_artifacts.id
  block_public_acls       = true
  block_public_policy     = true
  ignore_public_acls      = true
  restrict_public_buckets = true
}

resource "aws_s3_bucket_server_side_encryption_configuration" "backend_artifacts" {
  bucket = aws_s3_bucket.backend_artifacts.id

  rule {
    apply_server_side_encryption_by_default {
      sse_algorithm = "AES256"
    }
  }
}
