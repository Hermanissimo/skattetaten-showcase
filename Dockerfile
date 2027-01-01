FROM eclipse-temurin:21-jdk AS builder
WORKDIR /app
COPY mvnw pom.xml ./
COPY .mvn .mvn
COPY mini-tenor-core/pom.xml mini-tenor-core/
COPY mini-tenor-api/pom.xml mini-tenor-api/
COPY mini-tenor-mcp/pom.xml mini-tenor-mcp/
COPY verdikjede-tester/pom.xml verdikjede-tester/
RUN chmod +x mvnw && ./mvnw dependency:go-offline -pl mini-tenor-api -am -q

COPY mini-tenor-core/src mini-tenor-core/src
COPY mini-tenor-api/src mini-tenor-api/src
RUN ./mvnw package -pl mini-tenor-api -am -DskipTests -q

FROM eclipse-temurin:21-jre-alpine
RUN addgroup -g 1001 -S appgroup && adduser -u 1001 -S appuser -G appgroup
WORKDIR /app
COPY --from=builder /app/mini-tenor-api/target/*.jar app.jar
USER 1001:1001
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=5s --start-period=20s --retries=3 \
  CMD wget -qO- http://localhost:${PORT:-8080}/actuator/health || exit 1
ENTRYPOINT ["sh", "-c", "java -XX:MaxRAMPercentage=75.0 -jar app.jar"]
