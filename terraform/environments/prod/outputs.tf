output "vpc_id" {
  value = module.vpc.vpc_id
}

output "cluster_endpoint" {
  value = aws_eks_cluster.prod.endpoint
  sensitive = false
}

output "rds_endpoint" {
  value = module.rds.endpoint
  sensitive = true
}

output "msk_broker_endpoints" {
  value = module.msk.broker_endpoints
  sensitive = true
}

output "elasticache_endpoint" {
  value = module.elasticache.primary_endpoint
  sensitive = true
}

output "alb_dns_name" {
  value = module.alb.dns_name
  sensitive = false
}