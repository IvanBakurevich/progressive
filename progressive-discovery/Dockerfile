FROM gradle:9.3.1-jdk25-alpine AS build
WORKDIR /app

COPY gradle ./gradle
COPY settings.gradle.kts build.gradle.kts ./
COPY progressive-discovery/build.gradle.kts ./progressive-discovery/

# 2. Перезаписываем settings, чтобы собирать только этот модуль
RUN echo 'rootProject.name = "progressive"' > settings.gradle.kts && \
    echo 'include(":progressive-discovery")' >> settings.gradle.kts

# Кэшируем зависимости
RUN gradle :progressive-discovery:dependencies --no-daemon

COPY progressive-discovery/src ./progressive-discovery/src
RUN gradle :progressive-discovery:bootJar -x test --no-daemon

FROM eclipse-temurin:25-jre-alpine
WORKDIR /app
ENV JAR_NAME="progressive-discovery-latest.jar"
ENV JAVA_OPTS="-Xms128m -Xmx256m"
COPY --from=build /app/progressive-discovery/build/libs/*.jar ./$JAR_NAME
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar $JAR_NAME"]
