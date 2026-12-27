#!/usr/bin/env bash
# 在 spark-master 容器内执行大数据分析
set -e

spark-submit \
  --master spark://spark-master:7077 \
  --deploy-mode client \
  --jars /opt/bitnami/spark/jars/mysql-connector-j-8.0.33.jar \
  /app/analysis.py

