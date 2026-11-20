package lld.example.LLD.elevator;

import java.util.Comparator;
import java.util.NavigableSet;
import java.util.TreeSet;

// Each elevator manages its own position, direction, state and pending stops.
// Methods are synchronized so concurrent requests can't corrupt the request sets or state.
public class Elevator {

    private int elevatorId;
    private int currentFloor;

    private Direction direction = Direction.IDLE;
    private ElevatorState state = ElevatorState.IDLE;

    private int capacity;
    private int currentPassengers;

    private Door door = new Door();

    // Floors to stop at while going UP, lowest first.
    private NavigableSet<Integer> upRequests = new TreeSet<>();

    // Floors to stop at while going DOWN, highest first.
    private NavigableSet<Integer> downRequests =
            new TreeSet<>(Comparator.reverseOrder());

    public Elevator(int elevatorId, int startFloor, int capacity) {
        this.elevatorId = elevatorId;
        this.currentFloor = startFloor;
        this.capacity = capacity;
    }

    // Hall call: someone on 'floor' pressed UP/DOWN. The elevator needs to stop there.
    public synchronized void addRequest(int floor, Direction requestedDirection) {
        addDestination(floor);
    }

    // Internal request (or the stop for a hall call).
    public synchronized void addDestination(int floor) {

        if (floor > currentFloor) {
            upRequests.add(floor);
        } else if (floor < currentFloor) {
            downRequests.add(floor);
        } else {
            openDoor();   // already here
            return;
        }

        // An idle elevator starts heading towards its first request.
        if (direction == Direction.IDLE) {
            direction = floor > currentFloor ? Direction.UP : Direction.DOWN;
        }
        if (state == ElevatorState.IDLE) {
            state = ElevatorState.MOVING;
        }
    }

    // SCAN: finish every stop in the current direction, then reverse.
    // One call = travel to the next stop and open the door there.
    public synchronized void move() {

        if (door.isOpen()) {
            System.out.println("  E" + elevatorId + ": cannot move, door is open");
            return;
        }
        if (!isAvailable()) {
            System.out.println("  E" + elevatorId + ": cannot move, state is " + state);
            return;
        }

        if (direction == Direction.UP && upRequests.isEmpty()) {
            direction = downRequests.isEmpty() ? Direction.IDLE : Direction.DOWN;
        } else if (direction == Direction.DOWN && downRequests.isEmpty()) {
            direction = upRequests.isEmpty() ? Direction.IDLE : Direction.UP;
        }

        if (direction == Direction.IDLE) {
            state = ElevatorState.IDLE;
            return;
        }

        state = ElevatorState.MOVING;
        currentFloor = (direction == Direction.UP)
                ? upRequests.pollFirst()
                : downRequests.pollFirst();

        System.out.println("  E" + elevatorId + ": reached floor " + currentFloor + " (going " + direction + ")");
        openDoor();
    }

    public synchronized void openDoor() {
        door.open();
        state = ElevatorState.DOOR_OPEN;
        System.out.println("  E" + elevatorId + ": door OPEN at floor " + currentFloor);
    }

    public synchronized void closeDoor() {
        door.close();
        if (hasPendingRequests()) {
            state = ElevatorState.MOVING;
        } else {
            direction = Direction.IDLE;
            state = ElevatorState.IDLE;
        }
        System.out.println("  E" + elevatorId + ": door CLOSED, state " + state);
    }

    // Capacity check: returns false when the elevator is full.
    public synchronized boolean addPassenger() {
        if (currentPassengers >= capacity) {
            System.out.println("  E" + elevatorId + ": FULL, passenger must wait");
            return false;
        }
        currentPassengers++;
        return true;
    }

    public synchronized void removePassenger() {
        if (currentPassengers > 0) {
            currentPassengers--;
        }
    }

    public synchronized void emergencyStop() {
        state = ElevatorState.EMERGENCY;
        System.out.println("  E" + elevatorId + ": EMERGENCY STOP at floor " + currentFloor);
    }

    public synchronized void enterMaintenance() {
        state = ElevatorState.MAINTENANCE;
        System.out.println("  E" + elevatorId + ": in MAINTENANCE");
    }

    public synchronized void markOutOfService() {
        state = ElevatorState.OUT_OF_SERVICE;
    }

    public synchronized void resumeService() {
        state = hasPendingRequests() ? ElevatorState.MOVING : ElevatorState.IDLE;
    }

    // Scheduler skips elevators in MAINTENANCE, OUT_OF_SERVICE or EMERGENCY.
    public synchronized boolean isAvailable() {
        return state != ElevatorState.MAINTENANCE
                && state != ElevatorState.OUT_OF_SERVICE
                && state != ElevatorState.EMERGENCY;
    }

    public synchronized boolean hasPendingRequests() {
        return !upRequests.isEmpty() || !downRequests.isEmpty();
    }

    public synchronized int getPendingStops() {
        return upRequests.size() + downRequests.size();
    }

    public int getElevatorId() {
        return elevatorId;
    }

    public synchronized int getCurrentFloor() {
        return currentFloor;
    }

    public synchronized Direction getDirection() {
        return direction;
    }

    public synchronized ElevatorState getState() {
        return state;
    }

    public synchronized int getCurrentPassengers() {
        return currentPassengers;
    }

    public int getCapacity() {
        return capacity;
    }
}
