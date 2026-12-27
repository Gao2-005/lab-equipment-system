#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
实验室设备使用大数据分析（Spark）

从 MySQL 读取预约与使用记录，计算：
  1. 设备预约热度 Top10
  2. 小时段预约分布
  3. 失约率
并将结果写回 MySQL 的 spark_analysis 表，供系统看板与论文实验展示。

运行方式（在 spark-master 容器内）：
  spark-submit --jars /opt/bitnami/spark/jars/mysql-connector-j-8.0.33.jar /app/analysis.py
"""
import json
from datetime import datetime

from pyspark.sql import SparkSession
from pyspark.sql import functions as F

MYSQL_URL = (
    "jdbc:mysql://mysql:3306/lab_system"
    "?useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true"
)
MYSQL_USER = "root"
MYSQL_PASSWORD = "123456"
MYSQL_DRIVER = "com.mysql.cj.jdbc.Driver"

spark = (
    SparkSession.builder.appName("LabEquipmentAnalysis")
    .config("spark.sql.shuffle.partitions", "4")
    .getOrCreate()
)
spark.sparkContext.setLogLevel("WARN")

props = {
    "user": MYSQL_USER,
    "password": MYSQL_PASSWORD,
    "driver": MYSQL_DRIVER,
}

reservation = spark.read.jdbc(MYSQL_URL, "reservation", properties=props)
usage = spark.read.jdbc(MYSQL_URL, "usage_record", properties=props)

# 指标 1：设备预约热度 Top10
device_hot = (
    reservation.groupBy("device_id")
    .agg(F.count("*").alias("count"))
    .orderBy(F.desc("count"))
    .limit(10)
)
device_hot_rows = [row.asDict() for row in device_hot.collect()]

# 指标 2：小时段预约分布
hour_dist = (
    reservation.withColumn("hour", F.hour("start_time"))
    .groupBy("hour")
    .agg(F.count("*").alias("count"))
    .orderBy("hour")
)
hour_rows = [row.asDict() for row in hour_dist.collect()]

# 指标 3：失约率
total_usage = usage.count()
noshow = usage.filter(F.col("use_status") == 3).count()
noshow_rate = round(noshow / total_usage, 4) if total_usage else 0.0

results = {
    "total_reservations": reservation.count(),
    "total_usage": total_usage,
    "device_hot_top10": device_hot_rows,
    "hour_distribution": hour_rows,
    "noshow_rate": noshow_rate,
}

print("===== Spark 分析结果 =====")
print(json.dumps(results, ensure_ascii=False, indent=2))

# 结果写回 MySQL
payload = json.dumps(results, ensure_ascii=False)
result_df = spark.createDataFrame(
    [(payload, datetime.now().strftime("%Y-%m-%d %H:%M:%S"))],
    ["result_json", "run_time"],
)
result_df.write.jdbc(
    MYSQL_URL,
    "spark_analysis",
    mode="append",
    properties=props,
)

spark.stop()

