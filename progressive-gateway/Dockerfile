FROM gradle:9.3.1-jdk25-alpine AS build
WORKDIR /app

COPY gradle ./gradle
COPY settings.gradle.kts build.gradle.kts ./
COPY progressive-gateway/build.gradle.kts ./progressive-gateway/

# 2. Создаем чистый settings.gradle.kts только с одним модулем
RUN echo 'rootProject.name = "progressive"' > settings.gradle.kts && \
    echo 'include(":progressive-gateway")' >> settings.gradle.kts

# Кэшируем зависимости только для этого модуля
RUN gradle :progressive-gateway:dependencies --no-daemon

COPY progressive-gateway/src ./progressive-gateway/src
RUN gradle :progressive-gateway:bootJar -x test --no-daemon

FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
ENV JAR_NAME="progressive-gateway-latest.jar"
ENV JAVA_OPTS="-Xms128m -Xmx256m"
COPY --from=build /app/progressive-gateway/build/libs/*.jar ./$JAR_NAME
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar $JAR_NAME"]
