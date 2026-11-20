package lld.example.LLD.parkinglot;

import java.time.LocalDateTime;

// Entry flow:
// 1. Vehicle arrives at the entry gate.
// 2. We get its type and number from the Vehicle object.
// 3. Reject it if it already has an active ticket.
// 4. SpotAllocationStrategy finds a compatible free spot.
// 5. The spot is taken atomically (ParkingSpot.parkVehicle is synchronized).
// 6. A ParkingTicket is created with the entry time.
// 7. The ticket is returned to the customer.
public class ParkingService {

    private final ParkingLot parkingLot;
    private final SpotAllocationStrategy allocationStrategy;
    private final TicketRepository ticketRepository;

    public ParkingService(ParkingLot parkingLot, TicketRepository ticketRepository) {
        this.parkingLot = parkingLot;
        this.allocationStrategy = parkingLot.getAllocationStrategy();
        this.ticketRepository = ticketRepository;
    }

    public ParkingTicket parkVehicle(Vehicle vehicle) {

        if (ticketRepository.hasActiveTicket(vehicle.getVehicleNumber())) {
            throw new RuntimeException(
                    "Vehicle already has an active ticket"
            );
        }

        ParkingSpot spot =
                allocationStrategy.findSpot(
                        vehicle, parkingLot.getFloors()
                );

        if (spot == null) {
            throw new RuntimeException(
                    "No parking spot available"
            );
        }

        if (!spot.parkVehicle(vehicle)) {
            throw new RuntimeException(
                    "Spot allocation failed"
            );
        }

        ParkingTicket ticket = new ParkingTicket(
                vehicle,
                spot,
                LocalDateTime.now()
        );

        ticketRepository.save(ticket);

        return ticket;
    }
}
