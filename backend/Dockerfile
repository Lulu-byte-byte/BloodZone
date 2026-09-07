# ---------- Étape de build ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B clean package -DskipTests

# ---------- Étape d'exécution ----------
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN addgroup -S bloodzone && adduser -S bloodzone -G bloodzone
COPY --from=build /app/target/blood-zone.jar app.jar
RUN chown bloodzone:bloodzone app.jar
USER bloodzone
EXPOSE 8080
ENV SPRING_PROFILES_ACTIVE=prod
ENTRYPOINT ["java", "-jar", "app.jar"]
