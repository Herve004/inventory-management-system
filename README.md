# Inventory Management System

A Java desktop application designed to help small businesses manage
products, inventory, sales, customers, and stock movements.

## Features

- Product management (Add, Edit, Delete, Search)
- Inventory tracking
- Stock In and Stock Out operations
- Stock movement history
- Sales recording and transaction history
- Customer management
- Customer selection during sales
- Sales and inventory analytics
- Low-stock alerts and reporting
- Sales history date filtering
- CSV export for sales and stock movement reports
- Persistent data storage using SQLite

## Technologies

- Java 25
- JavaFX 25
- SQLite
- JDBC
- Maven

## Getting Started

### Prerequisites

- JDK 25 or later
- Maven 3.10 or later

### Run the application

Clone the repository:

    git clone https://github.com/Herve004/inventory-management-system.git

Navigate into the project:

    cd inventory-management-system

Run:

    mvn clean javafx:run

The SQLite database is initialized automatically when the application starts.

## Project Structure

    src/
    ├── main/
    │   └── java/
    │       └── com/inventory/
    │           ├── App.java
    │           ├── database/
    │           └── ui/
    └── test/
        └── java/

## Database

The application uses SQLite for persistent storage.

It manages:
- Products
- Customers
- Sales
- Stock movements

## Project Status

Core application functionality implemented.
## Screenshots

### Dashboard
![Dashboard](screenshots/Dashboard.png)

### Product Management
![Products](screenshots/Products.png)

### Stock History
![Stock History](screenshots/Stock%20History.png)

### Sales Management
![Sales](screenshots/Sales.png)

### Customer Management
![Customers](screenshots/Customers.png)

### Reports & Analytics
![Reports Overview](screenshots/Reports1.png)
![Reports Details](screenshots/Reports2.png)
![Reports Export](screenshots/Reports3.png)
