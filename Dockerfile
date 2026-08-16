FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -q -DskipTests package dependency:copy-dependencies -DoutputDirectory=target/lib

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/lottery-backend-1.0.0.jar app.jar
COPY --from=build /app/target/lib lib
EXPOSE 8080
ENTRYPOINT ["java", "-cp", "app.jar:lib/*", "ru.hackathon.lottery.LotteryApplication"]
