package lld.example.LLD.parkinglot;

import java.time.LocalDateTime;
import java.util.List;

// Demo only: builds a small lot, parks a few vehicles, prints the tickets.
public class Main {

    public static void main(String[] args) {

        // Floor 0: 1 bike spot, 1 compact spot.  Floor 1: 1 large spot.
        ParkingFloor ground = new ParkingFloor(0, List.of(
                new ParkingSpot("F0-1", ParkingSpotType.BIKE),
                new ParkingSpot("F0-2", ParkingSpotType.COMPACT)));
        ParkingFloor first = new ParkingFloor(1, List.of(
                new ParkingSpot("F1-1", ParkingSpotType.LARGE)));

        ParkingLot lot = new ParkingLot("LOT-1", List.of(ground, first),
                new NearestSpotStrategy(), new HourlyPricingStrategy());
        ParkingService service = new ParkingService(lot, new TicketRepository());

        park(service, new Bike("KA01-BIKE"));     // -> F0-1 (BIKE)
        park(service, new Car("KA02-CAR"));       // -> F0-2 (COMPACT)
        park(service, new Car("KA02-CAR"));       // already has an active ticket
        park(service, new Truck("KA03-TRUCK"));   // -> F1-1 (LARGE)
        park(service, new Car("KA04-CAR"));       // no spot left

        System.out.println();
        System.out.println("Free spots on floor 0: " + ground.getAvailableSpots().size());
        System.out.println("Free spots on floor 1: " + first.getAvailableSpots().size());

        // Pricing example: car parked for 2h30m -> 3 hours x ₹20
        ParkingTicket ticket = new ParkingTicket(new Car("KA05-CAR"),
                new ParkingSpot("X", ParkingSpotType.COMPACT), LocalDateTime.of(2026, 11, 3, 10, 0));
        ticket.setExitTime(LocalDateTime.of(2026, 11, 3, 12, 30));
        System.out.println("Fee for a car parked 10:00 -> 12:30 = ₹"
                + lot.getPricingStrategy().calculateFee(ticket));
    }

    private static void park(ParkingService service, Vehicle vehicle) {
        try {
            ParkingTicket ticket = service.parkVehicle(vehicle);
            System.out.println(vehicle.getVehicleType() + " " + vehicle.getVehicleNumber()
                    + " -> spot " + ticket.getParkingSpot().getSpotId()
                    + " (" + ticket.getParkingSpot().getSpotType() + "), ticket " + ticket.getStatus());
        } catch (RuntimeException e) {
            System.out.println(vehicle.getVehicleType() + " " + vehicle.getVehicleNumber()
                    + " -> REJECTED: " + e.getMessage());
        }
    }
}
