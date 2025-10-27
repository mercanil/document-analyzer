FROM maven:3.9.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn clean package -DskipTests -B


FROM eclipse-temurin:21-jre-alpine
RUN addgroup -S document-analyzer && adduser -S document-analyzer -G document-analyzer
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
RUN chown -R document-analyzer:document-analyzer /app
USER document-analyzer:document-analyzer
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
