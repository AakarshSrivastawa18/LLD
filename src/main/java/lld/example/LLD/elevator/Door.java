package lld.example.LLD.elevator;

// Separate from Elevator because the door has its own state, and the
// elevator checks it before moving (safety).
public class Door {

    private DoorState state = DoorState.CLOSED;

    public void open() {
        state = DoorState.OPEN;
    }

    public void close() {
        state = DoorState.CLOSED;
    }

    public boolean isOpen() {
        return state == DoorState.OPEN;
    }
}
