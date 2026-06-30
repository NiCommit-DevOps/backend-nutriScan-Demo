# ======================================================================
# NutriScan · Backend (Spring Boot 3.5 / Java 21) — build multi-stage
# ======================================================================

# ---- Etapa 1: compilar el jar con el Gradle wrapper ----
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Copiamos primero el wrapper y los scripts de build para cachear dependencias.
COPY gradlew .
COPY gradle gradle
COPY build.gradle settings.gradle ./

# Normaliza saltos de línea del wrapper (por si vienen con CRLF de Windows)
# y descarga dependencias antes de copiar el código fuente.
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew

COPY src src
RUN ./gradlew bootJar --no-daemon -x test

# ---- Etapa 2: imagen de ejecución ligera (solo JRE) ----
FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /app/build/libs/app.jar app.jar

# Railway inyecta PORT; Spring lo lee con server.port=${PORT:8080}.
ENV PORT=8080
EXPOSE 8080

CMD ["sh", "-c", "java -jar app.jar"]
