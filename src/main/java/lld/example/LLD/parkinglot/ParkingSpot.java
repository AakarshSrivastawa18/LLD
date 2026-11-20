package lld.example.LLD.parkinglot;

public class ParkingSpot {

    private String spotId;
    private ParkingSpotType spotType;
    private boolean occupied;
    private Vehicle parkedVehicle;

    public ParkingSpot(String spotId, ParkingSpotType spotType) {
        this.spotId = spotId;
        this.spotType = spotType;
    }

    // Compatibility rules:
    //   Bike  -> BIKE, COMPACT, LARGE
    //   Car   -> COMPACT, LARGE
    //   Truck -> LARGE
    public boolean canFitVehicle(Vehicle vehicle) {
        return switch (vehicle.getVehicleType()) {
            case BIKE -> spotType == ParkingSpotType.BIKE
                    || spotType == ParkingSpotType.COMPACT
                    || spotType == ParkingSpotType.LARGE;
            case CAR -> spotType == ParkingSpotType.COMPACT
                    || spotType == ParkingSpotType.LARGE;
            case TRUCK -> spotType == ParkingSpotType.LARGE;
        };
    }

    // synchronized: if two vehicles try to take this spot at the same time,
    // only one gets it; the other gets false.
    public synchronized boolean parkVehicle(Vehicle vehicle) {

        if (occupied || !canFitVehicle(vehicle)) {
            return false;
        }

        this.parkedVehicle = vehicle;
        this.occupied = true;

        return true;
    }

    public synchronized void removeVehicle() {
        this.parkedVehicle = null;
        this.occupied = false;
    }

    public synchronized boolean isOccupied() {
        return occupied;
    }

    public String getSpotId() {
        return spotId;
    }

    public ParkingSpotType getSpotType() {
        return spotType;
    }

    public synchronized Vehicle getParkedVehicle() {
        return parkedVehicle;
    }
}
