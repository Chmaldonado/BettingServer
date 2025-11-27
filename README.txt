Trivia Server - Assignment 4

----------------------------------------------------
Prerequisites
----------------------------------------------------

-Docker Desktop with Swarm mode enabled
-Java 17 (included in Docker image)
-Port 50051 available

----------------------------------------------------
Building the Project (ALL IN POWERSHELL) 
----------------------------------------------------

1. Build the JAR file
From the Starter directory:

.\gradlew clean shadowJar

This creates build/libs/TriviaServer-1.0-SNAPSHOT-all.jar

2. Copy JAR for Docker

Copy-Item build\libs\TriviaServer-1.0-SNAPSHOT-all.jar .

3. Build Docker Image

docker build -t triviaserver:latest .

----------------------------------------------------
Deploying to Docker Swarm
----------------------------------------------------

1. Initialize Docker Swarm (if not already initialized)

docker swarm init

2. Deploy the Stack

docker stack deploy -c assignment4-starter.yml trivia

3. Verify Deployment
Wait about 30-60 seconds for services to start, then check:

docker service ls

You should see:

ID             NAME                  MODE         REPLICAS   IMAGE                 PORTS
xxxxx          trivia_mysql-1        replicated   1/1        mysql:8.4
xxxxx          trivia_triviaserver   replicated   2/2        triviaserver:latest   *:50051->50051/tcp

Both services should show their full replica counts (1/1 and 2/2).

----------------------------------------------------
Running the Test Client
----------------------------------------------------

Using Docker Run

docker run --rm -it --network trivia_client-network triviaserver:latest java -cp /home/TriviaServer-1.0-SNAPSHOT-all.jar edu.augusta.sccs.trivia.client.TriviaTestClient triviaserver:50051


Once the test client is running, you'll see:

===========================================
    TRIVIA SERVER TEST CLIENT
===========================================
Connecting to: triviaserver:50051

MENU:
1. Register Player
2. Get Player Level
3. Get Questions (by difficulty)
4. Get Questions (for player)
5. Submit Demo Responses
6. Interactive Trivia Mode
7. Run Full Demo
0. Exit
