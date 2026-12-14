# Backend MachanStore — build y runtime para Render (runtime Docker)
# Etapa 1: compila el jar con Maven + JDK 17
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q clean package -DskipTests

# Etapa 2: imagen mínima solo con el JRE y el jar ejecutable
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8067
# MaxRAMPercentage evita que el JVM se coma los 512 MB de la instancia free
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
