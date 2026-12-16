# syntax=docker/dockerfile:1

# ---------- 1. aşama: derleme ----------
FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /src

# Önce sadece pom.xml: bağımlılıklar ayrı katmanda önbelleğe alınır
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

COPY src ./src
RUN mvn -B -q package -DskipTests

# ---------- 2. aşama: çalıştırma ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

# Root olmayan kullanıcı
RUN groupadd --system app && useradd --system --gid app app \
    && mkdir -p /app/uploads && chown -R app:app /app

COPY --from=build /src/target/*.jar /app/app.jar
USER app

ENV SERVER_PORT=8085 \
    UPLOAD_FILE_DIR=/app/uploads/ \
    JAVA_OPTS="-XX:MaxRAMPercentage=75"

EXPOSE 8085
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
