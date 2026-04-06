# Build: mvn -DskipTests package
# Run:  docker build -t finance-dashboard-backend .
#       docker run -p 8080:8080 -e SPRING_DATASOURCE_URL=jdbc:mysql://host.docker.internal:3306/finance_dashboard finance-dashboard-backend

FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

COPY target/finance-dashboard-backend-*.jar /app/app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
