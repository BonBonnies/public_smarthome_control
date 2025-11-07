# Smart Home Simulator

Little Spring Boot app that pretends to be an IoT hub (lights, thermostat, door lock) and shows a modern dashboard.
Everything is in-memory, so you don't need a database.

The UI lives in `src/main/resources/static/index.html` and is served by Spring Boot.

---

### Run on Windows without Docker
1. Clone the repo
2. Open terminal in the project root
3. Run: `mvnw.cmd spring-boot:run`
4. Open http://localhost:8080 in the browser

### Run with Docker (recommended)
1. Install Docker Desktop for Windows and start it
2. In project root run: `docker compose up --build`
3. App: http://localhost:8080
4. MQTT broker is started in the compose file (for the “device pushes state” demo)

