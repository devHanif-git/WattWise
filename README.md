# WattWise - Intelligent Home Energy Manager

A Java-based desktop application to simulate and manage home energy consumption.

## Features

- **Dashboard**: Real-time power load monitoring with JFreeChart visualization
- **Appliance Management**: Add, edit, search, and soft-delete appliances
- **Safety Cutoff**: Prevents overload or auto-shutdowns lower priority devices
- **MVC Architecture**: Clean separation of concerns

## Requirements

- Java 8 or higher
- MySQL Server 8.x
- Eclipse IDE (recommended)

## Setup Instructions

### 1. Database Setup

1. Open MySQL Workbench
2. Create database: `CREATE DATABASE wattwise_db;`
3. Run `sql/schema.sql` to create tables

### 2. Library Dependencies

Download and add these JARs to the `lib/` folder:

| Library | Download Link |
|---------|---------------|
| MySQL Connector/J 8.x | [Maven Central](https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.2.0/mysql-connector-j-8.2.0.jar) |
| GSON 2.10.1 | [Maven Central](https://repo1.maven.org/maven2/com/google/code/gson/gson/2.10.1/gson-2.10.1.jar) |
| JFreeChart 1.5.4 | [Maven Central](https://repo1.maven.org/maven2/org/jfree/jfreechart/1.5.4/jfreechart-1.5.4.jar) |

### 3. Eclipse Project Setup

1. Import project as "Existing Project"
2. Right-click project → Build Path → Configure Build Path
3. Add JARs from `lib/` folder to build path
4. Set `src` as source folder

### 4. Database Connection

Edit `src/com/wattwise/dao/DatabaseConnection.java` if needed:
```java
private static final String URL = "jdbc:mysql://localhost:3306/wattwise_db";
private static final String USER = "root";
private static final String PASSWORD = "";  // Update if you have a password
```

### 5. Run

Run `com.wattwise.Main` as Java Application.

## Project Structure

```
WattWise/
├── src/com/wattwise/
│   ├── models/          # POJOs, Appliance hierarchy
│   ├── dao/             # Database access objects
│   ├── controllers/     # Business logic, Energy calculation
│   ├── views/           # Swing GUI panels
│   ├── util/            # JsonSeeder, ChartGenerator
│   └── Main.java
├── lib/                 # External JARs
├── data/                # Seed data JSON
├── sql/                 # Database schema
└── docs/                # Documentation
```

## OOP Principles Demonstrated

- **Inheritance**: `Appliance` (abstract) → `ConstantLoadAppliance`, `VariableLoadAppliance`
- **Polymorphism**: `calculateCurrentWattage()` implemented differently in subclasses
- **Encapsulation**: Private fields with validated setters

## Testing the Safety Cutoff

1. Go to Settings → Set max load to 3000W
2. Turn ON "Air Conditioner" (2500W)
3. Try to turn ON "Electric Kettle" (1500W)
4. **BLOCK mode**: Shows error, kettle stays off
5. **AUTO_SHUTDOWN mode**: AC turns off automatically, kettle turns on
