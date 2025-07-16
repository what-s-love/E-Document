FROM amazoncorretto:21 as builder
WORKDIR /opt/app
RUN yum update -y && yum install -y tar gzip

COPY .mvn/ .mvn
COPY mvnw pom.xml ./
RUN chmod +x ./mvnw

ARG APP_YML=./src/main/resources/application.yaml
RUN echo "$APP_YML" > .env

RUN ./mvnw dependency:go-offline
COPY ./src ./src
COPY ${APP_YML} /app/application.yaml

RUN cat src/main/resources/application.yaml


RUN ./mvnw test
RUN ./mvnw clean install

FROM amazoncorretto:21

WORKDIR /opt/app
COPY --from=builder /opt/app/target/*.jar /opt/app/*.jar
COPY --from=builder /app/application.yaml /app/application.yaml
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/opt/app/*.jar"]
