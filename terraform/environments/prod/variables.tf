variable "aws_region" {
  description = "AWS region for deployment"
  type        = string
  default     = "us-east-1"
}

variable "db_password" {
  description = "RDS master password"
  type        = string
  sensitive   = true
}

variable "cluster_name" {
  description = "EKS cluster name"
  type        = string
  default     = "fraud-detection-prod"
}

variable "node_instance_type" {
  description = "EKS worker node instance type"
  type        = string
  default     = "t3.medium"
}

variable "desired_capacity" {
  description = "Desired EKS worker node count"
  type        = number
  default     = 3
}

variable "max_capacity" {
  description = "Max EKS worker node count"
  type        = number
  default     = 10
}

variable "enable_monitoring" {
  description = "Enable CloudWatch and Prometheus monitoring"
  type        = bool
  default     = true
}