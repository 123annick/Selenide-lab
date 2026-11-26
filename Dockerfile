# Test image: Java 17 + Maven + the test code. No browser inside:
# browsers run in their own Selenium containers (see docker-compose.yml).
FROM maven:3.9-eclipse-temurin-17

WORKDIR /app

# pom.xml first, so the dependency download is cached until pom.xml changes
COPY pom.xml .
RUN mvn -B -q dependency:go-offline

# Source last: editing a test only rebuilds from here
COPY src ./src

# A container has no screen
ENV SELENIDE_HEADLESS=true

# Fixed command; CMD holds default arguments that "docker run ... <args>" or compose can replace
ENTRYPOINT ["mvn", "-B", "test"]
CMD []
