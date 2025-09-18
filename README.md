Food Ordering System

Project Description

This project is a multi-service application demonstrating a modern microservices architecture using Spring Boot, Docker, Kafka, and PostgreSQL. It is designed to showcase an event-driven system for a food ordering and payment service.

Technologies Used

    Java 21: The core programming language.

    Spring Boot: Used to build the two independent microservices.

    Apache Kafka: Serves as the message broker for asynchronous communication between services. (By default)

    PostgreSQL: The relational database used to store persistent data.

    Docker & Docker Compose: Used to containerize the services and orchestrate the entire application stack.

    Maven: The build automation tool for the Java services.

So How to run it: Really simple actually ensure u have docker, java21jdk, and Makefile 

1) make build

2) make run

That is it ! it is already running if everything is installed correctly 

3) make data - this adds some food to the service so you can actually test how it works

4) make down - in case need to stop 

5) make clean - to delete the build 

that is it 

Things to mention two services are loosly coupled via kafka and payment service should return a generated url of a payment provider after which user goes to the payment providers web page which in turn will redirect the user to the seccess of fail page but I couldnt do it cuz it was paid..)