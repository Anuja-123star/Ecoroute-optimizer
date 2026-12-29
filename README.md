# 🌿 EcoRoute-Optimizer

EcoRoute-Optimizer is a route optimisation web app. Choose a depot and a set of stops on a map, and it suggests a better order in which to visit them.

## Features

- Interactive map built with Leaflet and OpenStreetMap
- Depot and multiple stops shown as numbered points
- One-click **Optimise** button
- Side-by-side view of both routes on the same map:
  - **Green:** the optimised route
  - **Grey:** your original order
- **Clear** button to start again

## Tech Stack

| Part     | Technology                          |
| -------- | ----------------------------------- |
| Backend  | Java 17, Spring Boot 3.3.5, Maven   |
| Frontend | Vite 6, Leaflet                     |
| Map data | OpenStreetMap                       |

## Project Structure

```
EcoRoute/
├── backend/
│   ├── src/main/java/com/ecoroute/
│   │   ├── EcoRouteApplication.java   # Starts the backend
│   │   ├── RouteController.java       # Handles web requests
│   │   └── RouteService.java          # Route logic
│   └── pom.xml
├── frontend/
│   ├── src/
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
└── README.md
```

## Getting Started

### Requirements

- Java (JDK) 17 or later
- Node.js 18 or later
- Maven, or an IDE that can run Java projects (such as VS Code with Java extensions)

### 1. Run the backend

Open `EcoRouteApplication.java` in your IDE and click **Run**.

Or, if Maven is installed:

```bash
cd backend
mvn spring-boot:run
```

The backend starts on `http://localhost:8080`.

### 2. Run the frontend

Open a second terminal:

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173` in your browser.

> **Windows PowerShell:** if you see "running scripts is disabled", use `npm.cmd` instead of `npm`.

## How to Use

1. Click on the map to add the depot and your stops.
2. Click **Optimise**.
3. Compare the green route with the grey route.
4. Click **Clear** to plan another route.

## Credits

- Map data © [OpenStreetMap](https://www.openstreetmap.org/copyright) contributors
- Maps displayed with [Leaflet](https://leafletjs.com/)
