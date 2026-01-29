FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY target/dependency-service-*.jar app.jar
EXPOSE 8082

# OpenTelemetry Java Agent
ADD https://github.com/open-telemetry/opentelemetry-java-instrumentation/releases/download/v1.32.0/opentelemetry-javaagent.jar /app/opentelemetry-javaagent.jar

ENTRYPOINT ["java", \
    "-javaagent:/app/opentelemetry-javaagent.jar", \
    "-Dotel.service.name=dependency-service", \
    "-Dotel.traces.exporter=otlp", \
    "-Dotel.metrics.exporter=prometheus", \
    "-Dotel.exporter.otlp.endpoint=http://otel-collector:4318", \
    "-jar", "app.jar"]