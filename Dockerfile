# ====== 1) Build stage ======
FROM maven:3.9.9-eclipse-temurin-21 AS builder
WORKDIR /app

# copy pom first
COPY pom.xml .
RUN mvn -q -e -DskipTests dependency:go-offline

# now copy source
COPY src ./src

# build the jar
RUN mvn -q -DskipTests package

# ====== 2) Runtime stage ======
FROM eclipse-temurin:21-jre
RUN useradd -ms /bin/bash appuser
USER appuser

WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]