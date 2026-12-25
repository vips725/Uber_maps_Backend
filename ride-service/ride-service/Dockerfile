# ---- build ----
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml settings.xml ./
RUN mvn -s settings.xml -B -q dependency:go-offline -DskipTests || true
COPY src ./src
RUN mvn -s settings.xml -B -q clean package -DskipTests

# ---- run ----
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN addgroup -S app && adduser -S app -G app
COPY --from=build /app/target/*.jar app.jar
USER app
# Render injects PORT; application.yaml reads ${PORT:...}
EXPOSE 8002 8003 8004
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
