FROM amazoncorretto:17

COPY TriviaServer-1.0-SNAPSHOT-all.jar /home/TriviaServer-1.0-SNAPSHOT-all.jar

ENTRYPOINT ["java", "-jar", "/home/TriviaServer-1.0-SNAPSHOT-all.jar"]