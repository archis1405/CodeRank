FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
RUN groupadd -r codex && useradd -r -g codex codex
RUN apt-get update && apt-get install -y docker.io && rm -rf /var/lib/apt/lists/*
COPY target/*.jar app.jar
RUN chown codex:codex app.jar
USER root
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
