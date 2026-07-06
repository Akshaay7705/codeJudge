how can i run this
Based on the structure of your JAVA_CODE_ENGINE/online-judge project, it is a microservices-based application built with Spring Boot for the backend and React (Vite) for the frontend, with infrastructure running on Docker.

Here is the step-by-step guide to running the entire system locally:

1. Start the Infrastructure (Docker)
The project relies on external services like PostgreSQL, Redis, Kafka, and Zookeeper. You'll need Docker and Docker Compose running on your Mac.

Open your terminal and navigate to the root directory:
bash
cd "/Users/akshaaybs/Library/Mobile Documents/com~apple~CloudDocs/Documents/Projects/JAVA_CODE_ENGINE/online-judge"
Start the infrastructure in the background:
bash
docker-compose up -d
(This will start codejudge-postgres, codejudge-redis, codejudge-kafka, and codejudge-zookeeper.)
2. Start the Backend Microservices (Spring Boot)
The project consists of several Spring Boot services built with Maven. Since there isn't a single parent pom.xml to run everything at once, you will need to run them individually.

For the smoothest startup, start the Eureka Server first, followed by the API Gateway, and then the rest of the microservices.

You can either open the project in an IDE (like IntelliJ IDEA) and run them via the Run/Services dashboard, or run them from the terminal.

To run them from the terminal, open a new tab for each and run:

bash
# Terminal 1: Service Registry (Run this first!)
cd eureka-server
mvn spring-boot:run
# Terminal 2: API Gateway
cd api-gateway
mvn spring-boot:run
# Terminals 3-7: Start the rest in any order
cd user-service && mvn spring-boot:run
cd problem-service && mvn spring-boot:run
cd submission-service && mvn spring-boot:run
cd execution-service && mvn spring-boot:run
cd leaderboard-service && mvn spring-boot:run
3. Start the Frontend (React/Vite)
The frontend is a standard Node.js application using Vite. You will need Node.js and npm installed.

Open a new terminal tab and navigate to the frontend directory:
bash
cd frontend
Install the dependencies (only needed the first time):
bash
npm install
Start the development server:
bash
npm run dev
Once the frontend starts, it should give you a localhost URL (usually http://localhost:5173) that you can open in your browser to interact with the Online Judge!