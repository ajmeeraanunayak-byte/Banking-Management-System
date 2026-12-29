# Banking Management System (Java)

## Features
Open account, PIN login, deposit, withdraw, transfer, transaction history, saved data.

## Technology
- Frontend: HTML, CSS, JavaScript
- Backend: Java (built-in HttpServer), no external libraries
- Storage: file `bank.dat` (Java serialization)

## Run (JDK 11 or newer)
    javac -d out src/*.java
    java -cp out Main
Run from this folder, then open http://localhost:8080. Press Ctrl+C to stop.

## Structure
- `src/BankOperations.java` interface
- `src/Account.java` data model (encapsulation)
- `src/BankService.java` business logic and storage
- `src/Main.java` web server and API
- `web/index.html` user interface

## Limitations
College demo only: local HTTP, simple PIN hashing, file storage instead of a database.
