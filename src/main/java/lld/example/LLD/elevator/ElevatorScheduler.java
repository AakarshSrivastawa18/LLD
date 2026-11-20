package lld.example.LLD.elevator;

import java.util.List;

// Strategy Pattern: the scheduling algorithm can change without touching
// ElevatorController or Elevator.
public interface ElevatorScheduler {

    Elevator selectElevator(
            List<Elevator> elevators,
            int requestedFloor,
            Direction requestedDirection
    );
}
