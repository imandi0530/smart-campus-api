# Smart Campus API

Name: Imandi Vidara  
UoW ID: w2153626  
IIT ID: 20240754  
Module:5COSC022W - Client Server Architectures  

---

## Overview

This is a RESTful API I built for the Smart Campus coursework. The API is used to manage Rooms and Sensors in a university campus. It is built using JAX-RS with Jersey and runs on Apache Tomcat. There is no database used, all data is stored in memory using HashMap and ArrayList.

The base URL is:

http://localhost:8080/smart-campus-api/api/v1


---

## How to Build and Run

### What you need
- JDK 17
- Apache NetBeans 18
- Apache Tomcat 9
- Maven (comes with NetBeans)

### Steps to run

1. Clone or download the project from GitHub

2. Open NetBeans and go to File > Open Project and select the smart-campus-api folder

3. Maven will automatically download all the dependencies so just wait for that to finish

4. Right click the project and click Clean and Build

5. Right click the project and click Run

6. You should see this in the output:

OK - Started application at context path [/smart-campus-api]


7. Now the API is running and you can test it using Postman or curl

---

## API Endpoints

GET /api/v1 - Discovery endpoint with API info

GET /api/v1/rooms - Get all rooms

POST /api/v1/rooms - Create a new room

GET /api/v1/rooms/{roomId} - Get one room by ID

PUT /api/v1/rooms/{roomId} - Update a room

DELETE /api/v1/rooms/{roomId} - Delete a room

GET /api/v1/sensors - Get all sensors, can filter by type using ?type=

POST /api/v1/sensors - Register a new sensor

GET /api/v1/sensors/{sensorId} - Get one sensor by ID

DELETE /api/v1/sensors/{sensorId} - Delete a sensor

GET /api/v1/sensors/{sensorId}/readings - Get all readings for a sensor

POST /api/v1/sensors/{sensorId}/readings - Add a new reading for a sensor

---

## curl Commands

### 1. Get discovery info

curl -X GET http://localhost:8080/smart-campus-api/api/v1


### 2. Create a room

curl -X POST http://localhost:8080/smart-campus-api/api/v1/rooms -H "Content-Type: application/json" -d "{\"id\": \"R301\", \"name\": \"Science Lab\", \"capacity\": 40}"


### 3. Get sensors filtered by type

curl -X GET "http://localhost:8080/smart-campus-api/api/v1/sensors?type=Temperature"


### 4. Add a new sensor

curl -X POST http://localhost:8080/smart-campus-api/api/v1/sensors -H "Content-Type: application/json" -d "{\"id\": \"S201\", \"type\": \"CO2\", \"status\": \"ACTIVE\", \"currentValue\": 400.0, \"roomId\": \"R201\"}"


### 5. Add a reading to a sensor

curl -X POST http://localhost:8080/smart-campus-api/api/v1/sensors/S101/readings -H "Content-Type: application/json" -d "{\"id\": \"RD-010\", \"timestamp\": 1745000000000, \"value\": 24.5}"


### 6. Try to delete a room that has sensors (should give 409 error)

curl -X DELETE http://localhost:8080/smart-campus-api/api/v1/rooms/R201


### 7. Try to add reading to a sensor in MAINTENANCE (should give 403 error)

curl -X POST http://localhost:8080/smart-campus-api/api/v1/sensors/S103/readings -H "Content-Type: application/json" -d "{\"id\": \"RD-011\", \"timestamp\": 1745000000000, \"value\": 19.0}"


---

## Report Questions

### Part 1.1 - JAX-RS Lifecycle Question

By default JAX-RS creates a new instance of the resource class for every single HTTP request that comes in. So for example every time someone calls GET /rooms a brand new RoomResource object is created and then thrown away after the response is sent. This is called request-scoped lifecycle.
Because of this I cannot store data inside the resource class itself because it would get lost after each request. To solve this I created a DataStore class that uses the singleton pattern meaning only one instance of it exists. All the resource classes call DataStore.getInstance() to get the same shared object.
Since Tomcat handles multiple requests at the same time on different threads I had to make sure the data structures are thread safe. I used ConcurrentHashMap for rooms and sensors and CopyOnWriteArrayList for the readings list. These are thread safe versions of the normal HashMap and ArrayList so they prevent race conditions and data corruption when multiple requests happen at the same time.

---

### Part 1.2 - HATEOAS Question

HATEOAS stands for Hypermedia as the Engine of Application State. It is basically the idea that when an API sends back a response it should also include links showing what the client can do next. Instead of the client having to know all the URLs by heart they can just follow the links in the responses.
For example my discovery endpoint at GET /api/v1 returns links to /api/v1/rooms and /api/v1/sensors. So a client developer can just start at that endpoint and discover everything else from there without reading a lot of documentation.
This is better than static documentation because if the server changes a URL the client can just follow the new links without breaking. It also makes the API easier to understand and explore since the responses guide you through what is available.

---

### Part 2.1 - IDs vs Full Objects Question

If the GET /rooms endpoint returned only IDs the client would have to make a separate request for each room to get the full details. So if there are 100 rooms the client would have to make 100 extra requests. This is called the N+1 problem and it wastes a lot of network bandwidth and adds a lot of latency.
My implementation returns the full room objects in one response so the client gets everything it needs in a single request. Yes the response is a bit bigger but that is much better than making hundreds of extra HTTP calls. For a real campus system with many rooms this makes a big performance difference.

---

### Part 2.2 - DELETE Idempotent Question

Yes the DELETE operation is idempotent in my implementation. Idempotent means that no matter how many times you send the same request the server state stays the same.
The first time you send DELETE /rooms/R201 the room gets removed and the server returns 204 No Content. If you send the exact same request again the room is already gone so the server returns 404 Not Found. Even though the status code is different the actual state of the server is the same both times which is that the room does not exist. So it is still idempotent.
Also if the room still has sensors in it the delete will return 409 Conflict every time you try it under the same conditions which is also consistent and idempotent.

---

### Part 3.1 - @Consumes Question

The @Consumes(MediaType.APPLICATION_JSON) annotation tells JAX-RS that this endpoint will only accept requests that have Content-Type: application/json in the header. If a client tries to send data as text/plain or application/xml JAX-RS will reject the request before it even gets to my code and automatically send back a 415 Unsupported Media Type response.
This is good because it stops incorrectly formatted data from reaching the application. It acts like a validation layer at the framework level so I don't have to manually check the content type in my code.

---

### Part 3.2 - QueryParam vs PathParam Question

I used @QueryParam("type") for filtering sensors so you can do GET /sensors?type=Temperature. This is better than putting the filter in the URL path like GET /sensors/type/Temperature for a few reasons.
First query parameters are optional so the same endpoint works for both getting all sensors and getting filtered sensors. With path parameters you would need separate endpoints for each case.
Second query parameters are more flexible because you can combine multiple filters easily like ?type=CO2&status=ACTIVE without creating new routes. In REST query parameters are the standard way to filter search and sort collections so it is the expected approach for client developers.

---

### Part 4.1 - Sub-Resource Locator Question

The sub-resource locator pattern is when a resource method does not handle an HTTP method itself but instead returns another resource class that will handle it. In my code SensorResource has a method with @Path("/{sensorId}/readings") that returns a SensorReadingResource object. JAX-RS then uses that object to handle the actual GET or POST request.
The main benefit is separation of concerns. Instead of putting all the reading logic inside SensorResource I put it in its own SensorReadingResource class. This keeps each class focused on one thing and makes the code easier to read and maintain.
If I put everything in one big class it would get very long and messy especially when the API grows bigger. With this pattern each class is independent and can be tested and changed without affecting the other classes.

---

### Part 5.1 - 422 vs 404 Question

When a client sends a POST /sensors request with a roomId that doesn't exist the URL itself is completely valid and the endpoint exists. The problem is with the data inside the request body not with the URL. So returning 404 Not Found would be wrong because 404 means the endpoint or resource doesn't exist which is not the case here.
422 Unprocessable Entity is more accurate because it tells the client that the server received the request fine and understood it but couldn't process it because of a problem with the data in the body. In this case the JSON is valid but the roomId value references something that doesn't exist so the operation is logically invalid. This gives the client a much clearer idea of what went wrong.

---

### Part 5.2 - Stack Trace Security Question

Exposing Java stack traces to external users is a security risk for several reasons. The stack trace shows the internal class and package names of the application which tells an attacker how the code is structured. It can also show which libraries and versions are being used like Jersey 2.41 or Jackson 2.15 and attackers can search for known vulnerabilities in those specific versions.
Stack traces can also reveal file paths on the server which helps attackers understand the directory structure. Method names and line numbers give attackers a detailed map of the code which they can use to find weaknesses or injection points.
In my implementation the GenericExceptionMapper catches all Throwable exceptions and returns a simple generic message like "Something went wrong" to the client. The actual error details are only logged on the server side so attackers cannot see any internal information.

---

### Part 5.3 - Logging Filter Question

Using a JAX-RS filter for logging is much better than putting Logger.info() inside every single resource method. With a filter I write the logging code once in LoggingFilter and it automatically runs for every request and response without me having to touch any of the resource classes.
If I did it manually I would have to add logging to every single method and if I added a new endpoint I would have to remember to add logging there too. That is a lot of repeated code and easy to forget.
Using a filter also keeps the resource methods clean and focused on the actual business logic. The logging is a separate concern and putting it in a separate class follows the Single Responsibility Principle. It is also easy to change or turn off the logging in one place without modifying multiple classes.

---

### Error Handling

404 Not Found - Resource not found

409 Conflict - Trying to delete a room that still has sensors

422 Unprocessable Entity - Sensor registered with a roomId that does not exist

403 Forbidden - Trying to post a reading to a sensor that is in MAINTENANCE status

500 Internal Server Error - Any unexpected error that happens on the server

---

### Technologies Used

- Java 17
- JAX-RS with Jersey 2.41
- Apache Tomcat 9
- Maven
- Jackson for JSON
- In-memory storage using ConcurrentHashMap and CopyOnWriteArrayList