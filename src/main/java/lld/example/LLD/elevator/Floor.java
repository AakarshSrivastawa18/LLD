package lld.example.LLD.elevator;

// A floor only has the UP/DOWN buttons. It does NOT choose the elevator;
// it forwards the request to the controller.
public class Floor {

    private int floorNumber;

    public Floor(int floorNumber) {
        this.floorNumber = floorNumber;
    }

    public Elevator pressUpButton(ElevatorController controller) {
        return controller.requestElevator(floorNumber, Direction.UP);
    }

    public Elevator pressDownButton(ElevatorController controller) {
        return controller.requestElevator(floorNumber, Direction.DOWN);
    }

    public int getFloorNumber() {
        return floorNumber;
    }
}
