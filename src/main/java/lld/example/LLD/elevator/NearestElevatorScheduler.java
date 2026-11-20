package lld.example.LLD.elevator;

import java.util.Comparator;
import java.util.List;

// cost = distance + directionPenalty + pendingStopsPenalty. Lowest cost wins.
//  - Unavailable elevators (maintenance / out of service / emergency) are skipped.
//  - Idle elevator, or one already moving towards the floor in the same direction: no penalty.
//  - Anything else (opposite direction, or already passed the floor): +10.
//  - Each pending stop adds +1, so a busy elevator is less attractive.
public class NearestElevatorScheduler
        implements ElevatorScheduler {

    private static final int DIRECTION_PENALTY = 10;

    @Override
    public Elevator selectElevator(
            List<Elevator> elevators,
            int requestedFloor,
            Direction requestedDirection) {

        return elevators.stream()
                .filter(e -> e.isAvailable())
                .min(Comparator.comparingInt(
                        e -> calculateCost(
                                e,
                                requestedFloor,
                                requestedDirection
                        )
                ))
                .orElseThrow(
                        () -> new RuntimeException(
                                "No elevator available"
                        )
                );
    }

    public int calculateCost(
            Elevator elevator,
            int requestedFloor,
            Direction requestedDirection) {

        int currentFloor = elevator.getCurrentFloor();
        Direction direction = elevator.getDirection();

        int distance = Math.abs(currentFloor - requestedFloor);

        boolean onTheWay =
                (direction == Direction.UP && requestedFloor >= currentFloor)
                || (direction == Direction.DOWN && requestedFloor <= currentFloor);

        int directionPenalty;
        if (direction == Direction.IDLE) {
            directionPenalty = 0;
        } else if (direction == requestedDirection && onTheWay) {
            directionPenalty = 0;
        } else {
            directionPenalty = DIRECTION_PENALTY;
        }

        int pendingStopsPenalty = elevator.getPendingStops();

        return distance + directionPenalty + pendingStopsPenalty;
    }
}
