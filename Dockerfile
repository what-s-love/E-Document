FROM amazoncorretto:21 as builder
WORKDIR /opt/app
RUN yum update -y && yum install -y tar gzip

COPY .mvn/ .mvn
COPY mvnw pom.xml ./
RUN chmod +x ./mvnw

ARG APP_YML
RUN echo "$APP_YML" > .env

COPY ./src ./src

RUN cat src/main/resources/application.yaml
ARG APP_YAML=./src/main/resources/application.yaml
COPY ${APP_YAML} /opt/app/application.yaml


RUN ./mvnw test
RUN ./mvnw clean install

FROM amazoncorretto:21

WORKDIR /opt/app
COPY --from=builder /opt/app/target/*.jar /opt/app/*.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/opt/app/*.jar"]
