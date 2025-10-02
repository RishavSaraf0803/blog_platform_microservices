FROM openjdk:11-jre-slim
EXPOSE 8085
COPY ./target/subscription-service-0.0.1-SNAPSHOT.jar /usr/src/subscription-service-0.0.1-SNAPSHOT.jar
WORKDIR /usr/src
CMD ["java","-jar","subscription-service-0.0.1-SNAPSHOT.jar"]