FROM eclipse-temurin:17-jre-jammy
WORKDIR /app
RUN groupadd -r codex && useradd -r -g codex codex
COPY target/*.jar app.jar
RUN chown codex:codex app.jar
USER codex
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
