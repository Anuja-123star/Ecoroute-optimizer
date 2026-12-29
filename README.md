# EcoRoute
Orders delivery stops with Google OR-Tools and compares the result with the original order.

## Run
Needs Java 17+, Maven and Node.js 18+.

1. `cd backend && mvn spring-boot:run`
2. In a second terminal: `cd frontend && npm install && npm run dev`
3. Open http://localhost:5173

## Limits
Distances are straight lines, not roads. Time, fuel and CO2 are estimates (30 km/h, 12 km/L, diesel).
Stops are not saved yet (PostgreSQL is planned).
