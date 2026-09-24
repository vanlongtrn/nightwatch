FROM gradle:9.4.1-jdk17 AS build
COPY --chown=gradle:gradle . /home/gradle/src
WORKDIR /home/gradle/src
RUN gradle build -x test --no-daemon
FROM eclipse-temurin:17-jre
EXPOSE 10069
RUN mkdir /app
COPY --from=build /home/gradle/src/build/libs/*.jar /app/spring-boot-application.jar
ENTRYPOINT ["java","-Dspring.profiles.active=prod","-Djdk.httpclient.allowRestrictedHeaders=host","-jar","/app/spring-boot-application.jar"]