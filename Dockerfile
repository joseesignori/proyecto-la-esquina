# Etapa 1: compilar el proyecto con Maven (el front Angular ya viene compilado en src/main/resources/static)
FROM maven:3.9-eclipse-temurin-17 AS construccion
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src ./src
COPY database ./database
RUN mvn -q -B -DskipTests package

# Etapa 2: imagen liviana para ejecutar
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=construccion /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
