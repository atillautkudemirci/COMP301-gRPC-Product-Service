
# COMP301 – gRPC Product Service

## Student Information

- Name: Atilla Utku Demirci
- Student Number: 20222905049
- Course: COMP301
- Assignment: Building a gRPC-Based Product Service

## Project Description

This project implements a gRPC-based Product Service using Java and
Protocol Buffers. The server provides product information to a separate
client through unary and server-streaming RPCs.

The in-memory repository contains seven products across Electronics,
Books, Home and Accessories, including both available and unavailable
products.

## Prerequisites

- Java JDK 21
- Maven 3.9.x or compatible Maven 3.x
- gRPC Java 1.86.0
- Protocol Buffers 3.25.9

Dependencies are managed automatically by Maven.

## Build

Run the following command from the project root:

```bash
mvn clean compile
```

## Running the Application

Host: localhost
Port: 9090

Open two separate terminals in the project root.

### Terminal 1 – Server

```bash
mvn exec:java "-Dexec.mainClass=com.example.product.server.ProductServer"
```

### Terminal 2 – Client

```bash
mvn exec:java "-Dexec.mainClass=com.example.product.client.ProductClient"
```

The server must remain running while the client is executed.

## Implemented Features

- GetProduct: Retrieves a product by its ID.
- GetAvailableProducts: Returns all available products.
- StreamProducts: Streams available products individually.
- NOT_FOUND error handling for unknown product IDs.
- Two-second client deadline.
- Configurable deadline expiration testing.
- Protobuf serialization and deserialization.
- Schema evolution with the rating field.
- Graceful client channel shutdown.

## Deadline Test

Artificial delay is disabled by default.

To test DEADLINE_EXCEEDED, start the server with:

```bash
mvn exec:java "-Dexec.mainClass=com.example.product.server.ProductServer" "-Dexec.args=--deadline-test"
```

Then start the client with:

```bash
mvn exec:java "-Dexec.mainClass=com.example.product.client.ProductClient" "-Dexec.args=--deadline-test"
```

In test mode, requesting product ID 107 introduces a
three-second server delay. The client has a two-second deadline.

Observed result:

```text
Test passed: DEADLINE_EXCEEDED
```

## Serialization and Deserialization

A ProductRequest containing productId 150 was serialized into
a byte array and parsed back into a ProductRequest.

Observed output:

```text
Original Product ID: 150
Hexadecimal: 08 96 01
Decoded Product ID: 150
Serialization test passed.
```

## Schema Evolution

A new rating field was added to the Product message:

```protobuf
float rating = 7;
```

Existing field numbers were preserved. Java classes were regenerated,
sample product ratings were assigned, and the ratings were displayed
by the client.

## Test Results

| Test | Result |
|---|---|
| Existing product lookup | Passed |
| Available products | Passed |
| NOT_FOUND | Passed |
| Normal deadline response | Passed |
| DEADLINE_EXCEEDED | Passed |
| Server streaming | Passed |
| Serialization | Passed |
| Deserialization | Passed |
| Rating field | Passed |

## Incomplete Features

None. All required application features have been implemented
and tested.
