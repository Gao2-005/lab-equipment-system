FROM bitnami/spark:3.5

USER root
RUN curl -L -o /opt/bitnami/spark/jars/mysql-connector-j-8.0.33.jar \
    https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.0.33/mysql-connector-j-8.0.33.jar
COPY analysis.py /app/analysis.py
RUN chmod +x /app/analysis.py
USER 1001

WORKDIR /app

