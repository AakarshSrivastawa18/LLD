package lld.example.LLD.parkinglot;

import java.util.List;

public class ParkingFloor {

    private int floorNumber;

    private List<ParkingSpot> parkingSpots;

    public ParkingFloor(int floorNumber, List<ParkingSpot> parkingSpots) {
        this.floorNumber = floorNumber;
        this.parkingSpots = parkingSpots;
    }

    public List<ParkingSpot> getAvailableSpots() {
        return parkingSpots.stream()
                .filter(spot -> !spot.isOccupied())
                .toList();
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public List<ParkingSpot> getParkingSpots() {
        return parkingSpots;
    }
}
