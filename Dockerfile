FROM node:18-alpine AS frontend-build

WORKDIR /workspace

COPY src/main/UI/package*.json src/main/UI/

RUN cd src/main/UI && npm ci

COPY src/main/UI src/main/UI

RUN cd src/main/UI && npm run build


FROM eclipse-temurin:17-jdk-alpine AS application-build

WORKDIR /workspace

COPY . .

COPY --from=frontend-build \
    /workspace/src/main/resources/static \
    src/main/resources/static

RUN sed -i 's/\r$//' mvnw && \
    chmod +x mvnw && \
    ./mvnw clean package -DskipTests -Dexec.skip=true

FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

COPY --from=application-build \
    /workspace/target/D387_sample_code-0.0.2-SNAPSHOT.jar \
    application.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "application.jar"]