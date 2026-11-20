package lld.example.LLD.elevator;

import java.util.List;

// Holds the floors and elevators of one building.
public class Building {

    private List<Floor> floors;
    private List<Elevator> elevators;

    public Building(List<Floor> floors,
                    List<Elevator> elevators) {
        this.floors = floors;
        this.elevators = elevators;
    }

    public List<Floor> getFloors() {
        return floors;
    }

    public List<Elevator> getElevators() {
        return elevators;
    }

    public Floor getFloor(int floorNumber) {
        return floors.get(floorNumber);
    }
}
