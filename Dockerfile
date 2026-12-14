# ---------- Etapa 1: build ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Cachea dependencias
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# Compila el proyecto (los tests se ejecutan aparte, no en el deploy)
COPY src ./src
RUN mvn -B -q clean package -Dmaven.test.skip=true

# ---------- Etapa 2: runtime ----------
FROM eclipse-temurin:21-jre
WORKDIR /app

# Render free tiene poca memoria: dejamos que la JVM la aproveche sin pasarse.
ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -Dfile.encoding=UTF-8"

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8080

# Render inyecta la variable PORT
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -Dserver.port=${PORT:-8080} -jar app.jar"]
