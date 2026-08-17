FROM openjdk:11.0.6-jdk

WORKDIR /opt/servicing

COPY target/admin-portal-*.jar /opt/servicing/admin-portal.jar

EXPOSE 8083

ENTRYPOINT ["java", "-jar", "/opt/servicing/admin-portal.jar"]
