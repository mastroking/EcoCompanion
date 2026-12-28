# EcoCompanion — immagine multi-stage (voce 71)
# Stage 1: build con Maven + Temurin 17. Stage 2: solo JRE, utente non root.

FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# Prima il pom: il layer delle dipendenze resta in cache finche' il pom
# non cambia.
COPY pom.xml .
RUN --mount=type=cache,target=/root/.m2 mvn -B -q dependency:go-offline || true

COPY src ./src
# I test girano in CI / in locale (./mvnw verify): qui si impacchetta e basta,
# cosi' l'immagine non dipende da Docker/Testcontainers.
RUN --mount=type=cache,target=/root/.m2 mvn -B -q package -DskipTests \
    && cp target/*.jar /build/app.jar

FROM eclipse-temurin:17-jre-alpine AS runtime
WORKDIR /app

# wget per l'healthcheck; utente dedicato non root.
RUN apk add --no-cache wget \
    && addgroup -S eco && adduser -S eco -G eco

COPY --from=build /build/app.jar app.jar
USER eco

EXPOSE 8080
ENV SPRING_PROFILES_ACTIVE=prod \
    JAVA_OPTS="-XX:MaxRAMPercentage=75"

HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
    CMD wget -q -O /dev/null http://localhost:8080/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar app.jar"]
