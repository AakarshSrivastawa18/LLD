package lld.example.LLD.parkinglot;

import java.time.Duration;

// Bike ₹10/hour, Car ₹20/hour, Truck ₹40/hour. A started hour counts as a full hour.
public class HourlyPricingStrategy
        implements PricingStrategy {

    @Override
    public double calculateFee(ParkingTicket ticket) {

        long minutes = Duration.between(
                ticket.getEntryTime(),
                ticket.getExitTime()
        ).toMinutes();

        long hours = (long) Math.ceil(minutes / 60.0);

        return hours * getHourlyRate(
                ticket.getVehicle().getVehicleType()
        );
    }

    private double getHourlyRate(VehicleType type) {

        return switch (type) {
            case BIKE -> 10;
            case CAR -> 20;
            case TRUCK -> 40;
        };
    }
}
