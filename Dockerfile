FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY . .
RUN curl -fsSL -o mysql-connector.jar https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar \
 && javac Server.java
CMD ["java","-cp",".:mysql-connector.jar","Server"]
