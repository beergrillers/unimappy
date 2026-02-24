<div align="center">
  <h1>🗺️ UniMappy</h1>
  <p><em>Desktop Application for Interactive Route Mapping and Geographic Analysis</em></p>
  
  <img src="https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java"/>
  <img src="https://img.shields.io/badge/JavaFX-000000?style=for-the-badge&logoColor=white" alt="JavaFX"/>
  <img src="https://img.shields.io/badge/Maven-C71A22?style=for-the-badge&logo=apachemaven&logoColor=white" alt="Maven"/>
</div>

---

## 📖 About the Project

**UniMappy** is a Java-based desktop application designed to model and visualize a geographic network of locations (Cities) and Points of Interest (Hotels, Gas Stations, Restaurants) connected by various types of roads (Highways, State Roads) and Ferries.

It allows users to navigate the map, visualize connections, and calculate routes between different nodes in the network.

### 🎯 Key Features

- **Geographic Network Modeling**: Object-Oriented representation of different location types and connection infrastructures.
- **Route Calculation**: Identifies paths between locations using custom logic (`RouteBuilder`).
- **Interactive UI**: JavaFX-powered interface with map overlays, panning, zooming, and dynamic data tooltips.
- **Data Persistence**: Uses `Jackson` to parse and load network data (locations, coordinates, connections) from JSON files.

## 🛠️ Technical Implementation

The application strictly adheres to Object-Oriented Programming principles and the Model-View-Controller (MVC) architectural pattern.

- **Language Core**: Java 21 with Maven for dependency management.
- **Frontend**: JavaFX (FXML & Controllers).
- **Dependencies**:
  - `jackson-databind` and `jackson-core` (JSON parsing)
  - `JUnit Jupiter` (Unit testing)

---

## 🚀 Getting Started

### Prerequisites

- JDK 21 or higher
- Maven installed

### Installation & Execution

1. **Clone the repository**

   ```bash
   git clone https://github.com/beergrillers/unimappy.git
   cd unimappy/change.it
   ```

2. **Build and Run via Maven**
   ```bash
   mvn clean javafx:run
   ```

_(If running from an IDE like IntelliJ or Eclipse, ensure the JavaFX module paths are correctly configured or simply run the Maven lifecycle)._
