# Dantas — Expense Tracker

**Dantas** is an Android-based personal expense tracking application developed using **Java** and **Android Studio**. The application helps users record, organize, and monitor their income and expenses through a simple and intuitive interface.

The project focuses on practical Android development concepts including **Room Database, RecyclerView, Material UI components, CRUD operations, data filtering, and Android application architecture**.

## Features

* Add income and expense transactions
* View all recorded transactions
* Filter transactions by:

  * All
  * Income
  * Expense
* Display transaction details in a structured list
* Persistent local data storage
* Floating action button for quickly adding transactions
* Clean and responsive Material Design interface
* Transactions remain available after restarting the application

## Screens / UI

The application uses a modern Android interface built with Material Design components.

Key UI components include:

* `ConstraintLayout`
* `MaterialToolbar`
* `MaterialCardView`
* `RecyclerView`
* `MaterialButtonToggleGroup`
* `FloatingActionButton`

## Technology Stack

| Technology              | Purpose                 |
| ----------------------- | ----------------------- |
| **Java**                | Application development |
| **Android Studio**      | Development environment |
| **Room Database**       | Local data persistence  |
| **RecyclerView**        | Displaying transactions |
| **Material Components** | User interface          |
| **XML**                 | Layout design           |

## Database

Dantas uses **Room Database** to store transaction data locally on the device.

The main database components are:

```text
Transaction
     ↓
TransactionDao
     ↓
AppDatabase
```

### Transaction

The `Transaction` entity represents an individual financial transaction and stores the information required to display and manage it.

### TransactionDao

`TransactionDao` provides methods for interacting with the transaction table, including operations such as inserting and retrieving transactions.

### AppDatabase

`AppDatabase` serves as the main Room database class and provides access to the application's DAOs.

## Application Flow

```text
User
 │
 ├── Add Transaction
 │        ↓
 │   Transaction Data
 │        ↓
 │   Room Database
 │
 └── View Transactions
          ↓
      RecyclerView
          ↓
     Filter Results
      ├── All
      ├── Income
      └── Expense
```

## CRUD Operations

The application demonstrates database operations commonly used in Android applications:

* **Create** — Add a new transaction
* **Read** — Retrieve stored transactions
* **Update** — Modify transaction information
* **Delete** — Remove transactions

## Project Structure

A simplified structure of the application is:

```text
Dantas/
│
├── app/
│   └── src/
│       └── main/
│           ├── java/
│           │   └── ...
│           │
│           └── res/
│               ├── layout/
│               ├── drawable/
│               ├── mipmap/
│               └── values/
│
└── build.gradle
```

## Key Concepts Demonstrated

This project helped me gain practical experience with:

* Android application development
* Java programming
* Room Database
* SQLite-based local persistence
* DAO pattern
* CRUD operations
* RecyclerView and adapters
* Material Design components
* XML layouts
* Event handling
* Filtering data
* Android project structure

## Future Improvements

Potential improvements include:

* Monthly and yearly expense summaries
* Category-wise expense tracking
* Charts and visual analytics
* Search functionality
* Export transactions to CSV/PDF
* Cloud synchronization
* Budget and spending-limit features
* Authentication and multi-device synchronization

## Getting Started

### Prerequisites

* Android Studio
* Android SDK
* Java/JDK compatible with the project
* Android device or emulator

### Installation

1. Clone the repository:

```bash
git clone https://github.com/05Krishnendu/Dantas.git
```

2. Open the project in **Android Studio**.

3. Allow Gradle to sync the project and download the required dependencies.

4. Connect an Android device or start an emulator.

5. Build and run the application.

## Author

**Krishnendu Sarkar**

B.Tech — Computer Science Engineering

---

*Dantas was developed as a practical Android application to explore Java-based Android development and local database management using Room.*
