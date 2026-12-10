FROM eclipse-temurin:25-jdk AS build
WORKDIR /src
COPY gradlew settings.gradle build.gradle ./
COPY gradle gradle
RUN ./gradlew dependencies
COPY src src
RUN ./gradlew build

FROM eclipse-temurin:25-jre
WORKDIR /app
COPY --from=build /src/build/libs/transacaoApi-0.0.1-SNAPSHOT.jar /app/spring-boot-application.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "spring-boot-application.jar"]
