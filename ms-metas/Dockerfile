# Etapa 1 - Compilacao
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn -B clean package -DskipTests

# Etapa 2 - Execucao
FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/target/quarkus-app/ ./

RUN groupadd --gid 10001 fintrack && \
    useradd --uid 10001 --gid 10001 --no-create-home fintrack

USER 10001:10001

EXPOSE 8082

ENTRYPOINT ["java", "-Dquarkus.http.host=0.0.0.0", "-jar", "quarkus-run.jar"]