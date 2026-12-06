FROM eclipse-temurin:17-jdk
WORKDIR /app
COPY src ./src
COPY tests ./tests
RUN mkdir -p out && javac -d out src/main/java/com/yubi/bond/*.java tests/com/yubi/bond/*.java
CMD ["java", "-cp", "out", "com.yubi.bond.Main", "--sample"]
