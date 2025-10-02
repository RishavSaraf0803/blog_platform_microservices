FROM openjdk:11-jre-slim
COPY ./target/payment-service-0.0.1-SNAPSHOT.jar /usr/src/payment-service-0.0.1-SNAPSHOT.jar
WORKDIR /usr/src
CMD ["java","-jar","payment-service-0.0.1-SNAPSHOT.jar"]
