# Build the jar, then run it on a small Java runtime image.
# Used by Render (Docker web service with the root directory set to "backend").

# ---- build stage ----
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app

# Download dependencies first so this layer is cached when only source code changes.
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline

COPY src src
# Tests run in development and in the pull request, not during the deploy build.
RUN ./mvnw -B -q -DskipTests package && mv target/event-qr-checkin-*.jar app.jar

# ---- run stage ----
FROM eclipse-temurin:21-jre
WORKDIR /app

# Run as a normal user, not root.
RUN useradd --system --no-create-home appuser
USER appuser

COPY --from=build /app/app.jar app.jar

# Render's free plan has 512 MB of memory: keep the JVM well below that.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=65 -XX:+UseSerialGC -Xss512k"

# Render sets PORT; the app reads it (see application.yml). 8080 is the local default.
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
