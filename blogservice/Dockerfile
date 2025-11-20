FROM openjdk:11-jre-slim
COPY ./target/blog-service-0.0.1-SNAPSHOT.jar /usr/src/blog-service-0.0.1-SNAPSHOT.jar
WORKDIR /usr/src
CMD ["java","-jar","blog-service-0.0.1-SNAPSHOT.jar"]