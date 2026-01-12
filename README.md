# 🏥 PharmaCare - Digital Pharmacy Management System

**PharmaCare** is a robust, standalone desktop application designed to streamline pharmacy operations and improve medication accessibility. Built with **Scala 3** and **ScalaFX**, the system follows the **Model-View-Controller (MVC)** architecture to ensure a seamless and responsive experience for both customers and administrators.

The project directly supports **UN SDG 3: Good Health and Well-being** by bridging the gap between traditional pharmacy services and modern digital solutions.

---

## 🚀 Key Features

### 🛒 Customer Module
* **Interactive Product Catalog:** Browse medications in a responsive grid layout with **pagination** support (16 items per page) for optimal performance.
* **Advanced Filtering:** Search for products by **Name**, **Brand**, **Category**, or specific **Symptoms** (e.g., "Fever", "Headache").
* **Smart Shopping Cart:** Persistent cart functionality that saves user selections even after logging out.
* **Secure Checkout:** Integrated transaction processing with **PDF Receipt Generation** using the OpenPDF library.
* **Order History:** View past transactions and re-download official receipts.

### 🛡️ Admin Module (RBAC)
* **Inventory Management:** Add, Edit, or Delete medications with strict input validation.
* **Sales Analytics:** Visualize monthly performance trends via a dynamic **Bar Chart Dashboard**.
* **Stock Monitoring:** Automated alerts for "Low Stock" items (fewer than 10 units).
* **Role-Based Security:** Administrative features are strictly hidden from standard customer accounts.

### ⚙️ Technical Highlights
* **Event-Driven Programming:** Responsive UI with real-time updates using ScalaFX observables.
* **Data Persistence:** Robust SQL storage using **Apache Derby (Embedded)** and **ScalikeJDBC**.
* **Defensive Design:** Comprehensive error handling for input validation, navigation bounds, and database connectivity.

---

## 🛠️ Technology Stack

| Component | Technology | Description |
| :--- | :--- | :--- |
| **Language** | Scala 3.3.4 | Modern, type-safe functional programming. |
| **GUI Framework** | ScalaFX / JavaFX 21 | Responsive desktop UI components. |
| **Build Tool** | sbt 1.10.2 | Dependency management and build automation. |
| **Database** | Apache Derby | Lightweight embedded SQL database. |
| **ORM / Access** | ScalikeJDBC | Type-safe SQL interpolation library. |
| **Reporting** | OpenPDF | Programmatic generation of immutable PDF receipts. |

---

## 📦 Installation & Setup

### Prerequisites
* **Java Development Kit (JDK):** Version 17 or 21 (Required).
* **sbt:** Installed and configured in your system PATH.

### Steps to Run
1.  **Clone the Repository**
    ```bash
    git clone [https://github.com/yourusername/pharmacare-system.git](https://github.com/yourusername/pharmacare-system.git)
    cd pharmacare-system
    ```

2.  **Build the Project**
    Open your terminal in the project root and run:
    ```bash
    sbt clean compile
    ```

3.  **Run the Application**
    ```bash
    sbt run
    ```

> **Note:** On the first launch, the `DatabaseSeeder` will automatically populate the database with sample users and medication inventory.

---

## 🔑 Default Credentials

Use these accounts to test the Role-Based Access Control (RBAC):

| Role | Username | Password |
| :--- | :--- | :--- |
| **Administrator** | `admin` | `admin123` |
| **Customer** | `user` | `user123` |

---

## 📂 Project Structure

```bash
pharmacare/
│
├── src/main/resources/pharmacare/
│   ├── view/           # FXML Layout Files
│   ├── css/            # Stylesheets (Pink/White Theme)
│   └── Images/         # Icons and Assets
├── src/main/scala/pharmacare/
│   ├── dao/            # Data Access Objects (SQL Logic)
│   ├── model/          # Business Entities (User, Medication, Order)
│   ├── util/           # Helpers (DatabaseSeeder, AlertUtil, PDFGenerator)
│   ├── view/           # FXML Controllers (MainScreen, Cart, Login)
│   └── MyApp.scala     # Main Entry Point
│
└── build.sbt           # Project Dependencies
```

---

## 📝 License
This project is developed for the PRG2104 Object-Oriented Programming coursework at Sunway University.

Developed by: Lee Cheng Yong Student ID: 25036955

---




