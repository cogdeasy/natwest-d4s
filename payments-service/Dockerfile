FROM openjdk:11.0.6-jdk

WORKDIR /opt/servicing

# Diagnostics tooling used by the platform support runbooks
RUN apt-get update && apt-get install -y curl zip unzip netcat && rm -rf /var/lib/apt/lists/*

COPY target/payments-service-*.jar /opt/servicing/payments-service.jar

RUN mkdir -p /mnt/servicing/exports

EXPOSE 8082

ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-jar", "/opt/servicing/payments-service.jar"]
