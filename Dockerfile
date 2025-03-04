FROM amazoncorretto:21 as builder
WORKDIR /opt/app
RUN yum update -y && yum install -y tar gzip

COPY .mvn/ .mvn
COPY mvnw pom.xml ./
RUN chmod +x ./mvnw

#ARG APP_YML
#RUN echo "$APP_YML" > .env

ARG APPLICATION_PROPERTIES=./src/main/resources/application.properties


RUN ./mvnw dependency:go-offline
COPY ./src ./src
COPY ${APPLICATION_PROPERTIES} /opt//app/application.properties

RUN cat src/main/resources/application.yaml


RUN ./mvnw test
RUN ./mvnw clean install

FROM amazoncorretto:21

WORKDIR /opt/app
COPY --from=builder /opt/app/target/*.jar /opt/app/*.jar
#EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/opt/app/*.jar", "--spring.config.additional-location=file:////opt/app/application.properties"]