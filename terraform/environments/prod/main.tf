terraform {
  required_version = ">= 1.5.0"
  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 5.0"
    }
    kubernetes = {
      source  = "hashicorp/kubernetes"
      version = "~> 2.0"
    }
    helm = {
      source  = "hashicorp/helm"
      version = "~> 2.0"
    }
  }

  backend "s3" {
    bucket = "fraud-detection-terraform-state"
    key    = "prod/terraform.tfstate"
    region = "us-east-1"
    dynamodb_table = "terraform-lock"
  }
}

provider "aws" {
  region = var.aws_region
}

provider "kubernetes" {
  host                   = aws_eks_cluster.prod.endpoint
  cluster_ca_certificate = base64decode(aws_eks_cluster.prod.certificate_authority[0].data)
  token                  = data.aws_eks_cluster_auth.prod.token
  load_config_file       = false
}

provider "helm" {
  kubernetes {
    host                   = aws_eks_cluster.prod.endpoint
    cluster_ca_certificate = base64decode(aws_eks_cluster.prod.certificate_authority[0].data)
    token                  = data.aws_eks_cluster_auth.prod.token
    load_config_file       = false
  }
}

data "aws_eks_cluster_auth" "prod" {
  name = aws_eks_cluster.prod.name
}

module "vpc" {
  source = "../../modules/vpc"
  name   = "fraud-vpc"
  cidr   = "10.0.0.0/16"
  azs    = ["${var.aws_region}a", "${var.aws_region}b", "${var.aws_region}c"]
  private_subnets = ["10.0.1.0/24", "10.0.2.0/24", "10.0.3.0/24"]
  public_subnets  = ["10.0.101.0/24", "10.0.102.0/24", "10.0.103.0/24"]
}

module "eks" {
  source = "../../modules/eks"
  cluster_name    = "fraud-detection-prod"
  cluster_version = "1.28"
  vpc_id          = module.vpc.vpc_id
  subnet_ids      = module.vpc.private_subnets
  node_group_name = "fraud-workers"
  node_instance_types = ["t3.medium"]
  node_capacity_type = "ON_DEMAND"
  disk_size = 100
}

module "rds" {
  source = "../../modules/rds"
  name           = "fraud-db"
  engine         = "postgres"
  engine_version = "15"
  instance_class = "db.r6g.large"
  allocated_storage = 100
  storage_encrypted = true
  subnet_group_name = module.vpc.db_subnet_group_name
  vpc_security_group_ids = [module.vpc.rds_security_group_id]
  db_name = "fraud_db"
  db_username = "postgres"
  db_password = var.db_password
}

module "msk" {
  source = "../../modules/msk"
  cluster_name = "fraud-kafka"
  kafka_version = "3.6"
  number_of_broker_nodes = 3
  vpc_id = module.vpc.vpc_id
  subnet_ids = module.vpc.private_subnets
  security_group_ids = [module.vpc.kafka_security_group_id]
}

module "elasticache" {
  source = "../../modules/elasticache"
  name = "fraud-cache"
  engine = "redis"
  node_type = "cache.t3.medium"
  num_cache_nodes = 1
  subnet_group_name = module.vpc.elasticache_subnet_group_name
  security_group_ids = [module.vpc.redis_security_group_id]
}

module "alb" {
  source = "../../modules/alb"
  name = "fraud-alb"
  vpc_id = module.vpc.vpc_id
  subnet_ids = module.vpc.public_subnets
  security_group_ids = [module.vpc.alb_security_group_id]
  target_type = "ip"
}

resource "aws_iam_role" "eks_service" {
  name = "fraud-eks-service-role"
  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Action = "sts:AssumeRole"
      Effect = "Allow"
      Principal = {
        Service = "eks.amazonaws.com"
      }
    }]
  })
}

resource "aws_iam_role_policy_attachment" "eks_service" {
  role       = aws_iam_role.eks_service.name
  policy_arn = "arn:aws:iam::aws:policy/AmazonEKSServicePolicy"
}

output "cluster_endpoint" {
  value = aws_eks_cluster.prod.endpoint
}

output "rds_endpoint" {
  value = module.rds.endpoint
}

output "msk_brokers" {
  value = module.msk.broker_endpoints
}

output "elasticache_endpoint" {
  value = module.elasticache.primary_endpoint
}

output "alb_dns_name" {
  value = module.alb.dns_name
}