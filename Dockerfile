FROM eclipse-temurin:17-jdk-jammy AS builder
WORKDIR /usr/local/app

COPY .mvn .mvn
COPY mvnw pom.xml ./

COPY core/pom.xml core/pom.xml
COPY core-flow/pom.xml core-flow/pom.xml
COPY extension/pom.xml extension/pom.xml
COPY flow-extension/pom.xml flow-extension/pom.xml
COPY spring/pom.xml spring/pom.xml
RUN ./mvnw dependency:go-offline

COPY core/src core/src
COPY core-flow/src core-flow/src
COPY extension/src extension/src
COPY flow-extension/src flow-extension/src
COPY spring/src spring/src
RUN ./mvnw -B -pl spring -am clean package -Dmaven.test.skip=true

FROM eclipse-temurin:17-jre-jammy AS final
WORKDIR /opt/app
COPY --from=builder /usr/local/app/spring/target/gioscito.jar /opt/app/gioscito.jar
ENTRYPOINT ["java", "-jar", "/opt/app/gioscito.jar"]
