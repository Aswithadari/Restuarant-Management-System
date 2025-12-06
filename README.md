# Restaurant Management System - Setup & Run Instructions

## Prerequisites
1.  **Java Development Kit (JDK)**: Ensure Java is installed (`java -version`).
2.  **MySQL Database**: Ensure MySQL is installed and running.
3.  **MySQL Connector/J**: You need the MySQL JDBC driver jar file (e.g., `mysql-connector-j-8.x.x.jar`).

## Setup Steps

### 1. Database Setup
1.  Open your MySQL client (Workbench, CLI, etc.).
2.  Run the `setup.sql` script provided in the project root to create the database and tables.
    ```sql
    source path/to/setup.sql;
    ```
3.  **Update Credentials**: Open `src/com/restaurant/util/DBConnection.java` and update the `USER` and `PASSWORD` fields with your MySQL credentials.

### 2. Compilation
Open a terminal in the project root (`c:\Users\aswit\OneDrive\Desktop\Java Project`) and run:
```bash
javac -d bin -sourcepath src src/com/restaurant/main/Main.java
```

### 3. Running the Application
You need to include the MySQL Connector jar in the classpath when running.
Assuming you have the jar file (e.g., `mysql-connector.jar`) in a `lib` folder (you might need to create this folder and download the jar):

**Windows:**
```bash
java -cp "bin;mysql-connector-j-9.5.0.jar" com.restaurant.main.Main
```

**Note**: If you don't have the `lib` folder or the jar, please download the [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) and place it in a known location, then update the path in the command above.

## Features
- **Manage Menu**: Add, view, update, and delete menu items.
- **Manage Tables**: Add tables and view their status.
- **Take Order**: Create orders for tables and add items.
- **Generate Bill**: Calculate totals and mark orders as paid.

## Default Login Credentials
| Role | Username | Password |
|------|----------|----------|
| Admin | admin | admin123 |
| Waiter | waiter | waiter123 |
| Chef | chef | chef123 |
| Cashier | cashier | cashier123 |
