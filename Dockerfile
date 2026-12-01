
FROM eclipse-temurin:17-jre

WORKDIR /app

COPY target/ecommerce_b-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 10000

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]
