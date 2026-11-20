# LLD — Low-Level Design in Java

Low-level design practice problems, each in its own package with a runnable `Main` demo and a design note.

| Problem | Code | Design note |
|---|---|---|
| Parking Lot | [`parkinglot/`](src/main/java/lld/example/LLD/parkinglot) | [PARKING_LOT.md](PARKING_LOT.md) |
| Elevator System | [`elevator/`](src/main/java/lld/example/LLD/elevator) | [ELEVATOR.md](ELEVATOR.md) |

## Running

Requires a JDK 17+ (the Gradle toolchain targets Java 17). The Gradle wrapper is included.

**IDE:** open the project, then run `main` in `parkinglot/Main.java` or `elevator/Main.java`.

**Command line:**

```bash
./gradlew compileJava
java -cp build/classes/java/main lld.example.LLD.parkinglot.Main
java -cp build/classes/java/main lld.example.LLD.elevator.Main
```

The designs are plain Java. The Spring Boot setup (`LldApplication`) is only the project scaffold, and the demos don't use it.

## Parking Lot

A multi-floor lot that assigns compatible spots to bikes, cars and trucks and issues tickets.

- **Strategy pattern** for spot allocation (`SpotAllocationStrategy` → `NearestSpotStrategy`: lowest floor first) and pricing (`PricingStrategy` → `HourlyPricingStrategy`: ₹10 / ₹20 / ₹40 per hour for bike / car / truck, a started hour is charged as a full hour).
- **Vehicle hierarchy:** abstract `Vehicle` with `Bike`, `Car` and `Truck`. A bike fits BIKE, COMPACT or LARGE spots, a car fits COMPACT or LARGE, and a truck fits only LARGE.
- **Concurrency:** `ParkingSpot.parkVehicle` is `synchronized`, so two vehicles can't take the same spot.
- **Entry flow** (`ParkingService.parkVehicle`): reject a vehicle that already has an active ticket, find a spot, claim it, then issue and store a ticket.

Demo output:

```
BIKE KA01-BIKE -> spot F0-1 (BIKE), ticket ACTIVE
CAR KA02-CAR -> spot F0-2 (COMPACT), ticket ACTIVE
CAR KA02-CAR -> REJECTED: Vehicle already has an active ticket
TRUCK KA03-TRUCK -> spot F1-1 (LARGE), ticket ACTIVE
CAR KA04-CAR -> REJECTED: No parking spot available

Free spots on floor 0: 0
Free spots on floor 1: 0
Fee for a car parked 10:00 -> 12:30 = ₹60.0
```

**Not built yet:** the exit flow (nothing calls `PricingStrategy` outside the demo), a `Payment` class, and an electric vehicle type for `ELECTRIC` spots. See [PARKING_LOT.md](PARKING_LOT.md).

## Elevator System

A building with several elevators, hall calls (UP/DOWN on a floor) and destination requests (a floor button inside the car).

- **Single entry point:** `ElevatorController` takes hall calls (`requestElevator`) and destination requests (`selectDestination`). Floors and passengers never talk to an elevator directly.
- **Strategy pattern** for scheduling: `ElevatorScheduler` → `NearestElevatorScheduler`. Cost = distance, plus 10 unless the elevator is idle or already heading toward the floor in the requested direction, plus 1 per pending stop. Elevators in maintenance, out of service or in an emergency are skipped.
- **SCAN movement:** each elevator keeps `upRequests` (ascending `TreeSet`) and `downRequests` (descending). It serves every stop in its current direction, then reverses, then goes idle.
- **Safety and state:** the elevator won't move while its `Door` is open. `ElevatorState` covers IDLE, MOVING, DOOR_OPEN, MAINTENANCE, OUT_OF_SERVICE and EMERGENCY, and there's a passenger capacity check.
- **Concurrency:** `requestElevator` is `synchronized`, so choosing an elevator and assigning the request happen together. The `Elevator` methods that read or change its state are `synchronized` too.

The demo walks through scheduling, a full floor 3 → floor 8 trip, SCAN reversal, maintenance, capacity and an emergency stop. See [ELEVATOR.md](ELEVATOR.md) for the request flow and what's simplified on purpose (for example, `move()` jumps straight to the next stop instead of going floor by floor).

## Layout

```
src/main/java/lld/example/LLD/
├── parkinglot/   # Parking Lot design + Main demo
└── elevator/     # Elevator System design + Main demo
PARKING_LOT.md    # Parking Lot design note
ELEVATOR.md       # Elevator design note
```
