# Bikeshop Manager

A desktop application for managing the day-to-day operations of small and medium bicycle repair shops. Covers the full workflow: customers, bicycles, work orders, parts catalog, labor catalog and system users.

<img width="1907" height="977" alt="2026-05-27 19_45_51-Bikeshop Manager" src="https://github.com/user-attachments/assets/b5c3dfb9-a274-4053-a8fb-c1f5d9099e96" />

This project was developed as the Final Project for the *Cross-Platform Application Development* cycle (DAM).

## Tech stack

- **Language:** Java 21 LTS
- **GUI:** JavaFX 21 with FXML and CSS
- **Persistence:** Hibernate 6.4 (Jakarta Persistence) over MySQL 8
- **Communication:** TCP sockets with SSL/TLS encryption, Java object serialization
- **Email:** Jakarta Mail 2.0 (SMTP/TLS)
- **PDF export:** OpenPDF 1.3
- **Password hashing:** jBCrypt
- **Icons:** Ikonli + FontAwesome 5
- **Build:** Apache Maven

## Architecture

Client-server architecture with two independent Java processes:

- The **server** listens on port 5000 using `SSLServerSocket`, handles up to 10 concurrent connections through a fixed thread pool, and follows a Handler → Service → DAO layered pattern.
- The **client** is a JavaFX desktop application that keeps a single persistent SSL connection to the server during the user session.
- Both processes share a common package (`com.jarv.domain` and `com.jarv.protocol`) containing the JPA entities and the protocol classes (`Request`, `Response`, `Operation`) used for communication.

## Requirements

- JDK 21
- MySQL 8
- Maven 3.x
- IntelliJ IDEA (or any IDE supporting JavaFX projects)

## Setup

### 1. Database

Create a MySQL database named `bikeshop-manager`. Hibernate will generate the schema automatically on first run (`hbm2ddl.auto=update`).

### 2. SSL keystore

The project uses a self-signed certificate stored in a JKS file (`bikeshopmanager.jks`) located at the root of the project. This same file is used by the server (to provide its private key) and by the client (to verify the server's certificate).

The JKS can be generated with `keytool` or `KeyStore Explorer` and needs to be placed at the project root.

### 3. Configuration files

The server reads its configuration from `config.properties` at the project root:

```properties
keystore.path=bikeshopmanager.jks
keystore.password=********
db.url=jdbc:mysql://localhost:3306/bikeshop-manager?useSSL=false&allowPublicKeyRetrieval=true
db.username=yourusername
db.password=********

mail.from=your.account@gmail.com
mail.password=********
```

The client reads its configuration from `client.properties` at the project root:

```properties
server.host=localhost
server.port=5000
truststore.path=bikeshopmanager.jks
truststore.password=********
```

For the email notifications, the `mail.password` field expects a Gmail App Password, not the regular account password.

## Running the application

Open the project in IntelliJ IDEA and run the two main classes in this order:

1. `com.jarv.server.Server` to start the server.
2. `com.jarv.client.MainApp` to start the client.

Multiple instances of the client can run simultaneously against the same server to simulate the multi-terminal workflow.

## First-time setup

1. Configure `config.properties` (server) and `client.properties` (client) 
   in `src/main/resources/` with your database credentials and server host. 
   Place `bikeshopmanager.jks` in the project root.
2. Start the server, then the client. Attempt a login — this triggers 
   Hibernate to generate the database schema automatically.
3. Run the SQL script located in `docs/script_bikeshopManager.sql` against 
   your database to load the sample data.
4. Log in with the default admin account:
   - **Username:** admin  
   - **Password:** 1234
  
> Change the admin password after first login from the profile section.

## Project structure

```
com.jarv
├── domain/          JPA entities (shared)
├── protocol/        Request, Response, Operation (shared)
├── server/          Server entry point, SSL setup, client handler
│   ├── dao/         Data access interfaces and Hibernate implementations
│   ├── service/     Business logic
│   └── handler/     Protocol routing per entity
├── client/          JavaFX application
│   ├── controller/  FXML controllers
│   └── util/        Client-side utilities
└── util/            Shared utilities (email, PDF, password hashing)
```

## Author

Developed by Arturo Raña as part of the DAM final project.
