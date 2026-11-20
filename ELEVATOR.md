# Elevator System — LLD

Code: `src/main/java/lld/example/LLD/elevator/`
Run: open `elevator/Main.java` → ▶, or
`./gradlew compileJava && java -cp build/classes/java/main lld.example.LLD.elevator.Main`

## Classes
| Class | Job |
|---|---|
| `Building` | Holds the floors and elevators |
| `Floor` | UP/DOWN buttons → forwards to the controller (doesn't pick an elevator) |
| `Elevator` | Current floor, direction, state, capacity, `upRequests` (TreeSet ascending) / `downRequests` (TreeSet descending), SCAN `move()` |
| `Door` | OPEN/CLOSED; the elevator won't move while it's open |
| `ElevatorRequest` | EXTERNAL (floor + direction) or INTERNAL (destination floor) |
| `ElevatorController` | Single entry point: `requestElevator` (hall), `selectDestination` (inside) |
| `ElevatorScheduler` / `NearestElevatorScheduler` | Strategy. Cost = distance + direction penalty (10) + pending stops; unavailable elevators skipped |
| Enums | `Direction` (UP/DOWN/IDLE), `ElevatorState` (IDLE/MOVING/DOOR_OPEN/MAINTENANCE/OUT_OF_SERVICE/EMERGENCY), `RequestType`, `DoorState` |

## Flow: floor 3 → floor 8
`Floor.pressUpButton` → `controller.requestElevator(3, UP)` → `scheduler.selectElevator` → `elevator.addRequest(3, UP)` → `move()` reaches 3, door opens → `controller.selectDestination(id, 8)` → `closeDoor()` → `move()` reaches 8, door opens → `closeDoor()` → IDLE if no requests are left.

## SCAN (`Elevator.move`)
- A new floor goes into `upRequests` if it's above the current floor, or `downRequests` if below.
- Each `move()` serves the next stop in the current direction. When that direction runs out it reverses, and when both are empty it goes IDLE.
- At 3 going UP with stops 5 and 8, a new request for 2 is served last: 5 → 8 → reverse → 2.

## Concurrency
- `ElevatorController.requestElevator` is `synchronized`, so choosing an elevator and assigning the request happen together.
- `Elevator` methods are `synchronized`, which protects the TreeSets and state changes.
- Movement doesn't hold the controller lock.

## Kept simple (on purpose)
- `move()` jumps straight to the next stop instead of going floor by floor.
- A hall call's UP/DOWN is used only by the scheduler; inside the elevator it's just a stop at that floor.
- Capacity, emergency and maintenance are design-level: simple state changes plus the capacity check.
