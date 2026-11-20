package lld.example.LLD.parkinglot;

import java.util.List;

// Lowest floor first, then the first free spot that fits.
public class NearestSpotStrategy
        implements SpotAllocationStrategy {

    @Override
    public ParkingSpot findSpot(
            Vehicle vehicle,
            List<ParkingFloor> floors) {

        for (ParkingFloor floor : floors) {

            for (ParkingSpot spot : floor.getParkingSpots()) {

                if (!spot.isOccupied()
                        && spot.canFitVehicle(vehicle)) {
                    return spot;
                }
            }
        }

        return null;
    }
}
