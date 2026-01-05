# Cafeteria Management System (Professional Edition)

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-8%2B-orange.svg)](https://www.oracle.com/java/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)

## 📝 Overview

The **Cafeteria Management System** is a high-performance desktop application designed to modernize cafeteria operations. This professional edition features an enhanced UI/UX, modular code structure, and robust database integration. Built with **Java Swing** and **MySQL**, it offers a seamless experience for managing orders, inventory, and customer interactions.

## ✨ Key Features

*   **Modern UI/UX:** Enhanced graphical interface with custom design systems and animation helpers.
*   **Secure Authentication:** Robust login system for staff and administrators.
*   **Order Management:** Real-time order processing and tracking.
*   **Delivery System:** Integrated home delivery management module.
*   **Customer Insights:** System for managing and analyzing customer reviews.
*   **Database Reliability:** Structured MySQL schema for data integrity and persistence.

## 📸 Screenshots

### Login Interface
![Login Screen](docs/screenshots/Login.png)

### Main Dashboard
![Main Dashboard](docs/screenshots/Home.png)

## 📂 Project Structure

```text
CafeteriaManagementSystem/
├── src/main/java/com/akil/cafeteria/  # Source code (Java files)
├── db/                                # Database scripts (SQL files)
├── lib/                               # External libraries (JDBC Driver)
├── docs/                              # Documentation and screenshots
├── .gitignore                         # Git ignore rules
└── README.md                          # Project documentation
```

## 💻 Technologies Used

| Component | Technology |
| :--- | :--- |
| **Language** | Java (JDK 8+) |
| **GUI Framework** | Java Swing / AWT |
| **Database** | MySQL 8.0 |
| **Design Patterns** | Helper Classes (UI, Animation, Design System) |

## ⚙️ Setup and Installation

### 1. Database Configuration
1.  Create a MySQL database named `cafeteria`.
2.  Import the schema from `db/cafeteria_controlling_system.sql`:
    ```bash
    mysql -u your_username -p cafeteria < db/cafeteria_controlling_system.sql
    ```

### 2. Project Setup
1.  Clone the repository:
    ```bash
    git clone https://github.com/Eng-Akil-Alsufi/Cafeteria-Management-System.git
    ```
2.  Open the project in **VS Code** or any Java IDE.
3.  Add the MySQL JDBC driver to your project's build path.

### 3. Execution
Run the `Login.java` file located in `src/main/java/com/akil/cafeteria/` to launch the application.

## 👨‍💻 Developer

**Eng-Akil-Alsufi**
*   [GitHub Profile](https://github.com/Eng-Akil-Alsufi)
*   Email: akilasofy3@gmail.com

## 📄 License

This project is licensed under the **MIT License**.
