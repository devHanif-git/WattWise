# WattWise Implementation Plan

## Goal Description
Develop **WattWise**, a Java-based desktop application to simulate and manage home energy consumption. The app will use the **Model-View-Controller (MVC)** architectural pattern, integrate a **MySQL** database with 4 tables, and provide a **GUI** for users to manage appliances and visualize power usage. It will include a "Safety Cutoff" calculation feature, use **GSON** for data seeding, and **JFreeChart** for power usage visualization.

## User Review Required
> [!IMPORTANT]
> **Database Choice**: MySQL (using MySQL Workbench).
> **GUI Library**: Java Swing (standard for Java OOP projects in Eclipse).
> **Third-Party Libraries**:
> - **GSON** — JSON parsing for seeding initial appliance data.
> - **JFreeChart** — Generating power usage graphs/charts for the dashboard.

---

## Proposed Changes

### Architecture
- **Pattern**: MVC (Model-View-Controller)
- **Language**: Java
- **IDE**: Eclipse (Standard structure: `src` folder for packages)

---

### Database Schema (4 Tables)
*Database Name*: `wattwise_db`

| Table | Columns | Purpose |
|-------|---------|---------|
| **PowerSettings** | id, max_load_watts, cutoff_behavior (ENUM: 'BLOCK'/'AUTO_SHUTDOWN'), created_at | Stores breaker/battery limit configuration |
| **Categories** | id, name, priority_level (1=Critical, 2=High, 3=Low) | Device priority for auto-shutdown logic |
| **Appliances** | id, code, name, base_watts, category_id, appliance_type (ENUM: 'CONSTANT'/'VARIABLE'), is_active, is_on | Main entity with soft delete support |
| **UsageLogs** | id, appliance_id, timestamp, duration_minutes, watts_used, event_type (ENUM: 'ON'/'OFF'/'AUTO_SHUTDOWN') | History tracking for reports |

---

### OOP Principles (Primary Objectives)

#### Inheritance & Polymorphism
```
Appliance (abstract)
│   - id, code, name, baseWatts, category, isActive, isOn
│   - abstract double calculateCurrentWattage()
│   - turnOn(), turnOff()
│
├── ConstantLoadAppliance
│       e.g., Light, Fan, PC
│       calculateCurrentWattage() → returns baseWatts
│
└── VariableLoadAppliance
        e.g., AC, Heater (with modes: LOW/MED/HIGH)
        - currentMode: PowerMode enum
        calculateCurrentWattage() → returns baseWatts * mode.multiplier
```

#### Encapsulation
- `EnergyManager` class protects the core load-balancing logic
- Private fields with controlled getters/setters
- Validation in setters (e.g., watts cannot be negative)

---

### Component Breakdown

#### [Model Layer]
*   `com.wattwise.models`
    *   `Appliance.java` — Abstract base class
    *   `ConstantLoadAppliance.java` — Fixed wattage devices
    *   `VariableLoadAppliance.java` — Devices with power modes
    *   `PowerMode.java` — Enum (LOW=0.5, MEDIUM=1.0, HIGH=1.5)
    *   `Category.java` — POJO with priority level
    *   `PowerSettings.java` — POJO for system config
    *   `UsageLog.java` — POJO for history records

*   `com.wattwise.dao`
    *   `DatabaseConnection.java` — Singleton for MySQL connection
    *   `ApplianceDAO.java` — CRUD + Soft Delete + Search
    *   `CategoryDAO.java` — Category operations
    *   `PowerSettingsDAO.java` — Load/save system config
    *   `UsageLogDAO.java` — Insert logs, fetch history

#### [View Layer]
*   `com.wattwise.views`
    *   `MainFrame.java` — Primary JFrame container with CardLayout
    *   `DashboardPanel.java` — Real-time load display + **JFreeChart pie/bar chart**
    *   `ApplianceFormPanel.java` — Add/Edit appliance form
    *   `ApplianceListPanel.java` — JTable with Search bar, toggle switches
    *   `SettingsPanel.java` — Configure max load and cutoff behavior

#### [Controller Layer]
*   `com.wattwise.controllers`
    *   `MainController.java` — Coordinates view navigation
    *   `ApplianceController.java` — Handles appliance CRUD operations
    *   `EnergyController.java` — **Core calculation component** (see below)

#### [Utility]
*   `com.wattwise.util`
    *   `JsonSeeder.java` — Uses GSON to load `data/initial_devices.json`
    *   `ChartGenerator.java` — Uses JFreeChart to create visualizations

---

### Calculation Component: EnergyController

**Purpose**: Enforce "Safety Cutoff" when total load exceeds max limit.

#### Algorithm
```
ON turnOnAppliance(appliance):
    currentLoad = SUM of all ON appliances' calculateCurrentWattage()
    newLoad = currentLoad + appliance.calculateCurrentWattage()
    maxLoad = PowerSettings.maxLoadWatts

    IF newLoad <= maxLoad:
        appliance.turnOn()
        log(appliance, "ON")
        RETURN success

    IF cutoffBehavior == "BLOCK":
        RETURN error("Cannot turn on: would exceed {maxLoad}W limit")

    IF cutoffBehavior == "AUTO_SHUTDOWN":
        // Shutdown lower-priority devices until there's room
        candidates = getOnAppliances()
                     .filter(a -> a.priority > appliance.priority)  // higher number = lower priority
                     .sortBy(priority DESC, watts DESC)

        FOR each candidate in candidates:
            candidate.turnOff()
            log(candidate, "AUTO_SHUTDOWN")
            freedWatts += candidate.calculateCurrentWattage()

            IF (currentLoad - freedWatts + appliance.watts) <= maxLoad:
                appliance.turnOn()
                log(appliance, "ON")
                RETURN success with warning("Shut down: {shutdownList}")

        RETURN error("Cannot turn on: not enough low-priority devices to shutdown")
```

---

### Third-Party Integration

| Library | Version | Purpose |
|---------|---------|---------|
| `mysql-connector-j` | 8.x | JDBC Driver for MySQL |
| `gson` | 2.10.1 | Parse `data/initial_devices.json` for seeding |
| `jfreechart` | 1.5.x | Generate power usage charts on Dashboard |

---

## Project Structure
```
WattWise/
├── src/
│   └── com/wattwise/
│       ├── models/
│       ├── dao/
│       ├── views/
│       ├── controllers/
│       ├── util/
│       └── Main.java
├── lib/
│   ├── mysql-connector-j-8.x.jar
│   ├── gson-2.10.1.jar
│   └── jfreechart-1.5.x.jar
├── data/
│   └── initial_devices.json
└── sql/
    └── schema.sql
```

---

## Verification Plan

### Specification Checklist
| Req | Description | How Verified |
|-----|-------------|--------------|
| a | 4 database tables | Check MySQL Workbench |
| b | MVC pattern | Code review: Views never import DAO |
| c | Naming conventions | camelCase methods, PascalCase classes |
| d | GUI | Run app, interact with all panels |
| e | Search/Soft Delete/Update/View | Test each CRUD operation |
| f | Calculation component | Run overload scenario below |
| g | Third-party library | GSON seeding + JFreeChart graphs |

### OOP Checklist
| Principle | Demonstration |
|-----------|---------------|
| Inheritance | `ConstantLoadAppliance extends Appliance` |
| Polymorphism | `calculateCurrentWattage()` overridden differently |
| Encapsulation | Private fields in `EnergyController`, validated setters |

### Manual Test: Safety Cutoff
1. Set max load to **3000W** in Settings
2. Turn ON "Air Conditioner" (2500W, Priority: High-Load)
3. Attempt to turn ON "Electric Kettle" (1500W, Priority: Low-Load)
4. **Expected (BLOCK mode)**: Error message, kettle stays off
5. **Expected (AUTO_SHUTDOWN mode)**: AC turns off automatically, kettle turns on, warning displayed

### Chart Verification
- Dashboard shows pie chart of current power distribution
- Clicking "View History" shows bar chart of usage over time
