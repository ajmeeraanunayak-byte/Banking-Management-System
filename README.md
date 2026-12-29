# 🏦 Banking Management System

A simple web-based Banking Management System developed using Java, HTML, CSS, and JavaScript. This project demonstrates basic banking operations through a user-friendly web interface.

## 🚀 Features

- Create a new bank account
- Login using account number and PIN
- Deposit money
- Withdraw money
- Transfer money between accounts
- View account balance
- View transaction history
- Save account data locally

## 🛠️ Technologies Used

- **Backend:** Java (Built-in HttpServer)
- **Frontend:** HTML, CSS, JavaScript
- **Storage:** Java Serialization
- **JDK:** Java 11 or newer

## 📁 Project Structure

```text
Banking-Management-System/
│
├── src/
│   ├── Account.java
│   ├── BankOperations.java
│   ├── BankService.java
│   └── Main.java
│
├── web/
│   └── index.html
│
├── README.md
└── .gitignore
```

## ⚙️ How to Run

### Prerequisites
- Install JDK 11 or newer.
- Install Visual Studio Code.

### Steps

1. Clone the repository:

```bash
git clone https://github.com/ajmeeraanunayak-byte/Banking-Management-System.git
```

2. Open the project folder:

```bash
cd Banking-Management-System
```

3. Compile the Java files:

```bash
javac -d out src/*.java
```

4. Start the application:

```bash
java -cp out Main
```

5. Open your browser and visit:

```text
http://localhost:8080
```

## 📌 Project Purpose

This project was developed for educational purposes to understand Java programming, object-oriented concepts, web development, and basic banking operations.

## ⚠️ Limitations

This is a college demonstration project, not a real banking application. It uses local HTTP, simple PIN hashing, and file-based storage instead of production-grade security and a database.

## 👩‍💻 Developer

**Anu Nayak**

GitHub: [ajmeeraanunayak-byte](https://github.com/ajmeeraanunayak-byte)

---

⭐ If you find this project useful, feel free to explore the source code!