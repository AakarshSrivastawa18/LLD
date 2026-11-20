package lld.example.LLD.elevator;

import java.util.List;

// Single entry point: floors and passengers never talk to an elevator directly.
public class ElevatorController {

    private final List<Elevator> elevators;
    private final ElevatorScheduler scheduler;

    public ElevatorController(List<Elevator> elevators, ElevatorScheduler scheduler) {
        this.elevators = elevators;
        this.scheduler = scheduler;
    }

    // Hall request. synchronized so "pick an elevator + assign" is atomic:
    // two requests can't both pick based on the same stale state.
    // Movement is NOT done under this lock.
    public synchronized Elevator requestElevator(
            int floor,
            Direction direction) {

        System.out.println(new ElevatorRequest(floor, direction, null, RequestType.EXTERNAL));

        Elevator elevator = scheduler.selectElevator(
                elevators,
                floor,
                direction
        );

        System.out.println("  -> assigned to E" + elevator.getElevatorId());
        elevator.addRequest(floor, direction);
        return elevator;
    }

    // Internal request: passenger inside elevator 'elevatorId' pressed a floor.
    public void selectDestination(
            int elevatorId,
            int destinationFloor) {

        Elevator elevator = findElevator(elevatorId);

        System.out.println(new ElevatorRequest(
                elevator.getCurrentFloor(), null, destinationFloor, RequestType.INTERNAL));

        elevator.addDestination(destinationFloor);
    }

    private Elevator findElevator(int elevatorId) {
        return elevators.stream()
                .filter(e -> e.getElevatorId() == elevatorId)
                .findFirst()
                .orElseThrow(() -> new RuntimeException("No elevator " + elevatorId));
    }
}
