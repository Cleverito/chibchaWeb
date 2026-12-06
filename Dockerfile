# ChibchaWeb en un solo contenedor: Spring Boot sirve la API (/api) y la
# aplicación Angular. Lo usa Railway (ver railway.json y el README).

# 1. Frontend: compilación de producción de Angular (usa /api en el mismo dominio)
FROM node:22-bookworm-slim AS frontend
WORKDIR /app
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY frontend/ ./
RUN npx ng build --configuration production

# 2. Backend: el .jar con el frontend dentro de classpath:/static
FROM eclipse-temurin:25-jdk AS backend
RUN apt-get update && apt-get install -y --no-install-recommends curl unzip && rm -rf /var/lib/apt/lists/*
WORKDIR /app
COPY backend/mvnw backend/pom.xml ./
COPY backend/.mvn .mvn
# Descarga las dependencias en una capa aparte (si algún plugin no se resuelve aquí, se baja al compilar)
RUN sh ./mvnw -q -B dependency:go-offline || true
COPY backend/src src
COPY --from=frontend /app/dist/chibchaweb-frontend/browser/ src/main/resources/static/
RUN sh ./mvnw -q -B -DskipTests package && cp target/*.jar app.jar

# 3. Imagen final: solo el JRE y el .jar
FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=backend /app/app.jar app.jar
# Memoria pensada para el plan gratuito de Railway (0,5 GB por servicio).
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=65 -XX:+UseSerialGC -Xss512k -XX:TieredStopAtLevel=1"
EXPOSE 8080
CMD ["java", "-jar", "app.jar"]
