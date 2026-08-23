# Smart Home Appliance Control

A Spring Boot 3 REST service that controls smart home appliances (lights, fans, and air conditioners) and performs an automatic annual system update on every January 1st at 01:00 local time.

---

## Quick start

```bash
# Java 17+ and Maven 3.8+ required
./mvnw spring-boot:run          # or: mvn spring-boot:run
```

Server starts on `http://localhost:8080`.

### Sample requests

```bash
# List all appliances
curl http://localhost:8080/api/appliances

# Turn on the living-room light
curl -X POST http://localhost:8080/api/appliances/light-1/on

# Set the ceiling fan to speed 2 (high)
curl -X PUT http://localhost:8080/api/appliances/fan-1/speed/2

# Turn off the air conditioner
curl -X POST http://localhost:8080/api/appliances/ac-1/off

# Manually trigger the annual system update (all devices off)
curl -X POST http://localhost:8080/api/system/update
```

---

## REST API

| Method | Path                                | Description                                  |
|--------|-------------------------------------|----------------------------------------------|
| GET    | `/api/appliances`                   | List all appliances and their current status |
| GET    | `/api/appliances/{id}`              | Status of one appliance                      |
| POST   | `/api/appliances/{id}/on`           | Turn on an appliance                         |
| POST   | `/api/appliances/{id}/off`          | Turn off an appliance                        |
| PUT    | `/api/appliances/{id}/speed/{0-2}` | Set fan speed (Fan appliances only)          |
| POST   | `/api/system/update`                | Trigger system update (admin / testing)      |

### Example response

```json
{
  "id": "fan-1",
  "name": "Ceiling Fan",
  "type": "FAN",
  "on": true,
  "details": {
    "speed": 2
  }
}
```

---

## Design decisions

### Appliance abstraction

Each appliance type implements the `Appliance` interface and extends `AbstractAppliance`. The interface defines a narrow contract (`turnOn`, `turnOff`, `isOn`, `getStatus`); the abstract base handles identity and the common status snapshot. This follows the **Open/Closed Principle** — adding a new appliance type (e.g., a smart lock) requires only a new class, with no changes to the service or controller.

The three shutdown mechanisms are intentionally distinct and encapsulated:

| Appliance       | Off mechanism                              |
|-----------------|--------------------------------------------|
| `Light`         | Toggle `SwitchPosition` enum → `OFF`       |
| `Fan`           | Set `AtomicInteger speed` → `0`            |
| `AirConditioner`| Set `ThermostatMode` enum → `OFF`          |

### State representation

- **`Light`** and **`AirConditioner`** use an `AtomicReference<Enum>` — CAS (compare-and-swap) semantics make `turnOn` / `turnOff` naturally idempotent without an explicit lock.
- **`Fan`** uses an `AtomicInteger` for the speed so `setSpeed()` is a lock-free update, yet exposed speeds (0, 1, 2) remain validated at the service layer before the call reaches the appliance.

### Thread safety

All mutating operations in `SmartHomeService` are `synchronized`. This ensures the annual scheduler (which runs in a separate thread) and concurrent REST requests never observe a torn state. For the load profile implied by a smart-home controller this is more than sufficient. A higher-throughput design would use per-appliance `ReentrantLock` or `StampedLock` to reduce contention.

### Service layer as the single source of truth

The service owns the appliance registry (an immutable `LinkedHashMap` populated at startup) and enforces all invariants (e.g., validating that a `setFanSpeed` target is actually a `Fan`). Controllers and the scheduler are thin: they delegate fully to the service. This keeps business logic testable without spinning up a servlet context.

### Annual system update scheduling

The update is driven by Spring's `@Scheduled(cron = "0 0 1 1 1 *", zone = "${smarthome.scheduler.timezone}")`. The timezone defaults to `America/Toronto` but is externalisable via `application.properties`, making the behaviour correct even if the server is hosted in a different physical region. The scheduler simply calls `SmartHomeService.turnOffAll()`, which is the same method exposed as an admin REST endpoint — no logic is duplicated.

### Appliance registry

Appliances are wired as a Spring `@Bean List<Appliance>` in `ApplianceConfig`. In a production system this list would be loaded from a database or device-discovery service; the service constructor accepts `Collection<Appliance>`, so the injection point is agnostic to the source.

---

## Assumptions

1. **Fixed speed range for the fan**: The spec lists 0, 1, and 2. This is validated strictly; a request for speed 3 returns HTTP 400.
2. **`turnOn()` for a Fan starts at speed 1** (low): the spec does not define a default "on" speed, so low was chosen as the safest non-zero value.
3. **Appliances are registered at startup**: There is no endpoint for dynamically adding or removing appliances. Extending to a persistent registry is a natural next step.
4. **System update = power everything off**: The spec states "The system will turn off all devices for the update. No other actions." No maintenance-mode flag or queue draining is needed.
5. **Local time = server JVM timezone**: The `smarthome.scheduler.timezone` property maps to a `java.time.ZoneId`, which must match the operational site. The default is `America/Toronto`.

---

## Trade-offs and open questions

- **In-memory state** — device state is lost on restart. A real system would persist state to a database and load it on boot.
- **No authentication** — the API is open. A production deployment would sit behind an API gateway or add Spring Security.
- **No WebSocket / push notifications** — consumers must poll for state changes. Server-Sent Events or WebSockets would make the UI more responsive.
- **`synchronized` on the service** — works well for a single-node deployment. A clustered deployment would need a distributed lock (e.g., Redis-backed) or a message-bus architecture.
- **Fan `turnOn()` always starts at speed 1** — an alternative is to restore the last non-zero speed (requiring additional state). The simpler approach was chosen per the spec.

---

## Project structure

```
src/
├── main/java/com/smarthome/
│   ├── SmartHomeApplication.java        # Entry point; enables scheduling
│   ├── appliance/
│   │   ├── Appliance.java               # Interface
│   │   ├── AbstractAppliance.java       # Shared identity + status logic
│   │   ├── Light.java                   # Toggle switch (ON/OFF)
│   │   ├── Fan.java                     # Speed 0/1/2
│   │   └── AirConditioner.java          # Thermostat mode ON/OFF
│   ├── config/
│   │   └── ApplianceConfig.java         # Wires demo appliances as Spring beans
│   ├── controller/
│   │   └── ApplianceController.java     # REST endpoints
│   ├── exception/
│   │   ├── ApplianceNotFoundException.java
│   │   ├── InvalidFanSpeedException.java
│   │   └── GlobalExceptionHandler.java  # Maps exceptions → HTTP responses
│   ├── model/
│   │   ├── ApplianceStatus.java         # Immutable status snapshot (DTO)
│   │   ├── SwitchPosition.java          # ON / OFF enum for Light
│   │   └── ThermostatMode.java          # ON / OFF enum for AirConditioner
│   └── service/
│       └── SmartHomeService.java        # Business logic + device registry
└── test/java/com/smarthome/
    ├── appliance/
    │   ├── LightTest.java
    │   ├── FanTest.java
    │   └── AirConditionerTest.java
    └── service/
        └── SmartHomeServiceTest.java
```

---

## Running tests

```bash
mvn test
```

---

## AI-assisted development

Claude (Anthropic) was used throughout this exercise as a pair programmer:

- **Architecture sounding board** — discussed trade-offs between Command pattern (explicit command objects with undo) vs. polymorphic `turnOn`/`turnOff` (simpler, sufficient for the spec). Chose the latter to avoid over-engineering.
- **Code generation** — initial drafts of every class were generated via Claude, then reviewed and refined. This included the `AtomicReference`/`AtomicInteger` choices for lock-free appliance state, the builder on `ApplianceStatus`, and the `synchronized` service layer.
- **Test scaffolding** — JUnit 5 test skeletons (especially the `@ParameterizedTest` for fan speeds) were generated and then extended with edge-case scenarios.
- **README** — this document was structured with Claude's assistance.

All generated output was reviewed, adjusted for correctness and clarity, and intentional design choices (e.g., the thread-safety approach, the narrow `Appliance` interface) were made by the author. No AI output was accepted uncritically.
