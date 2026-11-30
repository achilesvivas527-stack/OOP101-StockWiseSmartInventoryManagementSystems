# StockWise: Smart Inventory Management System (SIMS)

A Java Swing desktop application built by **Group 1 – Three Musketeers (Section IT 2107)** for **OOP 101 (Object-Oriented Programming)**, designed to help small retail businesses track stock levels, monitor expiration dates, enforce role-based access, and generate real-time sales and inventory reports.


---

## Features
* **Role-Based Authentication:** Separate permissions for **Admin** (full access) and **Staff** (sales & reporting only).
* **Automated Stock & Expiry Alerts:** Flags items that are **Low Stock** (`≤ 5 units`), **Expiring Soon** (within 3 days), or **Expired** (blocks sales of expired items).
* **Point-of-Sale Stock Deduction:** Automatically deducts sold quantities and updates total revenue in real time.
* **Polymorphic Reporting:** Generates both **Summary Reports** and **Detailed Item Breakdown Reports**.
* **Local CSV Persistence:** Automatically saves inventory and sales updates locally (`inventory.csv`) across sessions.

---

## Object-Oriented Programming (OOP) Architecture

| OOP Pillar | Implementation in Code |
| :--- | :--- |
| **Encapsulation** | Private attributes with getters, setters, and validation in `Item.java`, `User.java`, and `Inventory.java`. |
| **Abstraction** | `abstract class User` defines abstract `canAddItems()`; `interface ReportGenerator` defines report contracts. |
| **Inheritance** | `AdminUser` and `StaffUser` extend the base `User` class. |
| **Polymorphism** | Dynamic role permission checks via `currentUser.canAddItems()` and interchangeable report generation via `showReport(ReportGenerator)`. |
| **Exception Handling** | Custom `IllegalArgumentException` and `IllegalStateException` handling for invalid inputs, duplicate items, insufficient stock, and expired products. |

---

## UML Class Diagram

```mermaid
classDiagram
    direction TB

    class Main {
        +main(String[] args)\$ void
    }

    class LoginFrame {
        -JTextField txtUsername
        -JPasswordField txtPassword
        -JButton btnLogin
        +LoginFrame()
        -login() void
    }

    class StockWiseSIMS {
        -Inventory inventory
        -User currentUser
        -DefaultTableModel tableModel
        -JTable inventoryTable
        -JLabel lblTotalItems
        -JLabel lblLowStock
        -JLabel lblExpired
        -JLabel lblTotalSales
        +StockWiseSIMS()
        +StockWiseSIMS(User user)
        -initUI() void
        -createSidebarButton(String text) JButton
        -createStatCard(JPanel parent, String title, Color bgColor) JLabel
        -refreshDashboard() void
        -handleAddItem() void
        -handleSellItem() void
        -showReport(ReportGenerator generator) void
    }

    class User {
        <<abstract>>
        -String username
        -String role
        +User(String username, String role)
        +getUsername() String
        +getRole() String
        +canAddItems()* boolean
    }

    class AdminUser {
        +AdminUser(String username)
        +canAddItems() boolean
    }

    class StaffUser {
        +StaffUser(String username)
        +canAddItems() boolean
    }

    class Inventory {
        -ArrayList~Item~ items
        -double totalSales
        -String FILE_NAME\$
        +Inventory()
        -seedSampleData() void
        +addItem(Item newItem) void
        +sellItem(int index, int qtyToSell) double
        -saveToFile() void
        -loadFromFile() boolean
        +getItems() ArrayList~Item~
        +getTotalSales() double
        +checkAlerts() String
    }

    class Item {
        -String name
        -int quantity
        -double price
        -LocalDate expirationDate
        -String eta
        -int amountReceived
        +Item(String name, int quantity, double price, LocalDate expirationDate, String eta, int amountReceived)
        +getName() String
        +getQuantity() int
        +getPrice() double
        +getExpirationDate() LocalDate
        +getEta() String
        +getAmountReceived() int
        +setQuantity(int quantity) void
        +deductStock(int amount) void
        +isLowStock() boolean
        +isExpired() boolean
        +isExpiringSoon() boolean
        +getStatus() String
    }

    class ReportGenerator {
        <<interface>>
        +getReportTitle() String
        +generateReport(ArrayList~Item~ items, double totalSales) String
    }

    class SummaryReport {
        +getReportTitle() String
        +generateReport(ArrayList~Item~ items, double totalSales) String
    }

    class DetailedReport {
        +getReportTitle() String
        +generateReport(ArrayList~Item~ items, double totalSales) String
    }

    Main ..> LoginFrame : launches
    LoginFrame ..> StockWiseSIMS : opens
    LoginFrame ..> AdminUser : creates
    LoginFrame ..> StaffUser : creates
    StockWiseSIMS ..> LoginFrame : returns on logout

    User <|-- AdminUser : extends
    User <|-- StaffUser : extends

    ReportGenerator <|.. SummaryReport : implements
    ReportGenerator <|.. DetailedReport : implements

    StockWiseSIMS "1" *-- "1" Inventory : owns
    StockWiseSIMS "1" o-- "1" User : currentUser
    StockWiseSIMS ..> ReportGenerator : uses
    Inventory "1" o-- "*" Item : manages
```

*(A high-resolution export of the diagram is also available at [`docs/uml-class-diagram.png`](docs/uml-class-diagram.png).)*

---

## How to Run
1. Clone the repository:
   ```bash
   git clone https://github.com/achilesvivas527-stack/OOP101-StockWiseSmartInventoryManagementSystems
   cd OOP101-StockWiseSmartInventoryManagementSystems
   ```
2. Compile all Java files:
   ```bash
   javac *.java
   ```
3. Run the application:
   ```bash
   java Main
   ```

### Demo Credentials

| Role | Username | Password | Permissions |
| :--- | :--- | :--- | :--- |
| **Admin** | `admin` | `1234` | Add items, sell items, view alerts, generate reports |
| **Staff** | `staff` | `1234` | Sell items, view alerts, generate reports (cannot add items) |

---

## Screenshots

| Login Screen | Admin Dashboard |
| :---: | :---: |
| ![Login](screenshots/login.png) | ![Dashboard](screenshots/admin-dashboard.png) |

| Staff Role Restriction | Generated Report |
| :---: | :---: |
| ![Staff](screenshots/staff-restriction.png) | ![Report](screenshots/report.png) |

---

## Contributors — Group 1: Three Musketeers (IT 2107)
* **Dela Cruz, Elaine Q.** – Project Conceptualization & Proposal Ideation (helped define the project scope, core problem, and system concept)
* **Garcia, Christine T.** – Core System Development & Documentation (built the main inventory dashboard, OOP architecture, CSV persistence, reporting modules on top of the login base, and authored the `README.md`)
* **Vivas, Achiles A.** – Lead Proposal Writer, Authentication & Repository Setup (led the project proposal documentation, developed the login authentication system, initialized the GitHub repository, and created the UML class diagram)

*(Note: All members collaborated on the project proposal.)*

---

## AI Assistance Disclaimer
AI tools such as Google Gemini were utilized as a supplementary resource during the development of this project for code review, debugging assistance, documentation formatting, and UML diagram generation. All core system design, implementation, and final outputs were reviewed, tested, and verified by **Group 1 – Three Musketeers (IT 2107)**.
