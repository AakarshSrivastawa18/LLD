package lld.example.LLD.parkinglot;

import java.util.List;

// Strategy Pattern: the rule for choosing a spot can change without touching ParkingLot.
public interface SpotAllocationStrategy {

    ParkingSpot findSpot(
        Vehicle vehicle,
        List<ParkingFloor> floors
    );
}
