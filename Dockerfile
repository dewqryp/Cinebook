FROM maven:3.9.9-eclipse-temurin-21 AS build

WORKDIR /workspace
COPY . .

RUN if [ -d backend/src ]; then \
        rm -rf src && cp -a backend/src src; \
    fi \
    && mvn -B -DskipTests package \
    && JAR="$(find target -maxdepth 1 -type f -name '*.jar' -print -quit)" \
    && test -n "$JAR" \
    && cp "$JAR" /workspace/app.jar

FROM eclipse-temurin:21-jre-jammy

RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app
COPY --from=build /workspace/app.jar ./app.jar

EXPOSE 8080

HEALTHCHECK --interval=10s --timeout=3s --start-period=45s --retries=12 \
    CMD curl --silent --output /dev/null --write-out '%{http_code}' http://127.0.0.1:8080/api/v1/movies | grep -q '^401$'

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
