FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/FinanceHub-0.0.1-SNAPSHOT.jar financehub-v1.0.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","financehub-v1.0.jar"]