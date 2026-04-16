FROM gradle:9.3.1-jdk25-alpine AS build
WORKDIR /app

COPY gradle ./gradle
COPY settings.gradle.kts build.gradle.kts ./
COPY progressive-swagger-aggregator/build.gradle.kts ./progressive-swagger-aggregator/

# 2. Создаем чистый settings.gradle.kts только с одним модулем
RUN echo 'rootProject.name = "progressive"' > settings.gradle.kts && \
    echo 'include(":progressive-swagger-aggregator")' >> settings.gradle.kts

# Кэшируем зависимости только для этого модуля
RUN gradle :progressive-swagger-aggregator:dependencies --no-daemon

COPY progressive-swagger-aggregator/src ./progressive-swagger-aggregator/src
RUN gradle :progressive-swagger-aggregator:bootJar -x test --no-daemon

FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
ENV JAR_NAME="progressive-swagger-aggregator-latest.jar"
ENV JAVA_OPTS="-Xms128m -Xmx256m"
COPY --from=build /app/progressive-swagger-aggregator/build/libs/*.jar ./$JAR_NAME
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar $JAR_NAME"]
