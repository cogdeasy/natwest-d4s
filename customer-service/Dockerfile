FROM openjdk:11.0.6-jdk

WORKDIR /opt/servicing

COPY target/customer-service-*.jar /opt/servicing/customer-service.jar

RUN mkdir -p /mnt/servicing/kyc

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "/opt/servicing/customer-service.jar"]
