FROM gradle:9.3.1-jdk25-alpine AS build
WORKDIR /app

COPY gradle ./gradle
COPY settings.gradle.kts build.gradle.kts ./
COPY progressive-core/build.gradle.kts ./progressive-core/

# 2. Создаем чистый settings.gradle.kts только с одним модулем
RUN echo 'rootProject.name = "progressive"' > settings.gradle.kts && \
    echo 'include(":progressive-core")' >> settings.gradle.kts

# Кэшируем зависимости только для этого модуля
RUN gradle :progressive-core:dependencies --no-daemon

COPY progressive-core/src ./progressive-core/src
RUN gradle :progressive-core:bootJar -x test --no-daemon

FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
ENV JAR_NAME="progressive-core-latest.jar"
ENV JAVA_OPTS="-Xms256m -Xmx512m"
COPY --from=build /app/progressive-core/build/libs/*.jar ./$JAR_NAME
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar $JAR_NAME"]
