# Parking Lot — LLD

Code: `src/main/java/lld/example/LLD/parkinglot/` · Run: `Main.java`

## Relationships
1. `ParkingLot` has many `ParkingFloor`s.
2. Each `ParkingFloor` has many `ParkingSpot`s.
3. Each `ParkingSpot` holds one `Vehicle` at a time.
4. Each `Vehicle` can have one active `ParkingTicket`.
5. `ParkingTicket` stores entry and exit times.
6. Payment is linked to the ticket (no class yet, see below).
7. `ParkingLot` uses `SpotAllocationStrategy` to find a spot.
8. `ParkingLot` uses `PricingStrategy` to calculate the fee.

## Classes
| Section | Classes |
|---|---|
| Vehicle | `VehicleType`, abstract `Vehicle`, `Bike`, `Car`, `Truck` |
| Spot | `ParkingSpotType` (BIKE, COMPACT, LARGE, ELECTRIC), `ParkingSpot` (`canFitVehicle`, synchronized `parkVehicle` / `removeVehicle`) |
| Floor / Lot | `ParkingFloor` (`getAvailableSpots`), `ParkingLot` |
| Allocation | `SpotAllocationStrategy`, `NearestSpotStrategy` |
| Ticket | `TicketStatus`, `ParkingTicket`, `TicketRepository` (in memory) |
| Pricing | `PricingStrategy`, `HourlyPricingStrategy` (Bike 10, Car 20, Truck 40 per hour) |
| Entry flow | `ParkingService.parkVehicle` |

## Compatibility
| Vehicle | Spot |
|---|---|
| Bike | BIKE, COMPACT, LARGE |
| Car | COMPACT, LARGE |
| Truck | LARGE |

## Entry flow (`ParkingService.parkVehicle`)
1. Vehicle arrives → 2. type and number come from the `Vehicle` → 3. reject if it already has an ACTIVE ticket → 4. strategy finds a compatible free spot → 5. `spot.parkVehicle` takes it atomically (synchronized) → 6. create a ticket with the entry time and save it → 7. return the ticket.

## Not implemented (not in the design yet)
- Exit flow. `PricingStrategy` exists but nothing calls it yet. `setExitTime` / `setStatus` are there for the exit flow.
- `Payment` class (relationship 6 names it but it isn't designed).
- No `ELECTRIC` vehicle, so no vehicle fits an `ELECTRIC` spot.
- Floor number isn't stored on the ticket (the `ParkingTicket` class in the design has no such field).
