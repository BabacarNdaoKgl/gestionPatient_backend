FROM openjdk:17-jdk-slim
WORKDIR /app
COPY target/Patient_PVVIH-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 9091
ENTRYPOINT ["java", "-jar", "app.jar"]
