package lld.example.LLD.elevator;

import java.util.ArrayList;
import java.util.List;

// Demo only: walks through the scenarios from the design notes.
public class Main {

    public static void main(String[] args) {

        // Building with floors 0..10 and 3 elevators.
        List<Floor> floors = new ArrayList<>();
        for (int i = 0; i <= 10; i++) {
            floors.add(new Floor(i));
        }
        Elevator e1 = new Elevator(1, 2, 8);
        Elevator e2 = new Elevator(2, 8, 8);
        Elevator e3 = new Elevator(3, 5, 8);
        Building building = new Building(floors, List.of(e1, e2, e3));
        ElevatorController controller =
                new ElevatorController(building.getElevators(), new NearestElevatorScheduler());

        // --- Scheduling (Step 5): E1 at 2 going UP, E2 at 8 going DOWN, E3 at 5 IDLE.
        System.out.println("=== Scheduling: user on floor 6 presses UP ===");
        e1.addDestination(9);   // E1 now moving UP
        e2.addDestination(1);   // E2 now moving DOWN
        printElevators(building);
        building.getFloor(6).pressUpButton(controller);   // expected: E3 (idle, 1 floor away)
        runUntilIdle(e3);

        // --- Full flow (Step 7): user on floor 3 wants to go to floor 8.
        System.out.println();
        System.out.println("=== Full flow: user on floor 3 wants floor 8 ===");
        Elevator assigned = building.getFloor(3).pressUpButton(controller);   // E1: at 2, going UP
        assigned.move();                                  // reaches 3, door opens
        assigned.addPassenger();                          // passenger enters
        controller.selectDestination(assigned.getElevatorId(), 8);
        assigned.move();                                  // safety: door is still open
        assigned.closeDoor();
        assigned.move();                                  // reaches 8 (on the way to 9)
        assigned.removePassenger();                       // passenger exits
        runUntilIdle(assigned);                           // continues to 9, then IDLE

        // --- SCAN reversal (Step 6.3): E2 going DOWN to 1, new request for 10.
        System.out.println();
        System.out.println("=== SCAN: E2 at 8 going DOWN to 1, passenger selects 10 ===");
        controller.selectDestination(2, 10);
        runUntilIdle(e2);                                 // 1 first, then reverses to 10

        // --- Maintenance: unavailable elevators are skipped.
        System.out.println();
        System.out.println("=== Maintenance: E3 in maintenance, floor 5 presses DOWN ===");
        e3.enterMaintenance();
        building.getFloor(5).pressDownButton(controller);   // E3 is skipped

        // --- Capacity.
        System.out.println();
        System.out.println("=== Capacity: small elevator with capacity 1 ===");
        Elevator small = new Elevator(4, 0, 1);
        System.out.println("  passenger 1 enters: " + small.addPassenger());
        System.out.println("  passenger 2 enters: " + small.addPassenger());

        // --- Emergency.
        System.out.println();
        System.out.println("=== Emergency stop ===");
        e1.addDestination(0);
        e1.emergencyStop();
        e1.move();
    }

    private static void runUntilIdle(Elevator elevator) {
        while (elevator.hasPendingRequests()) {
            elevator.closeDoor();
            elevator.move();
        }
        elevator.closeDoor();
    }

    private static void printElevators(Building building) {
        for (Elevator e : building.getElevators()) {
            System.out.println("  E" + e.getElevatorId() + ": floor " + e.getCurrentFloor()
                    + ", direction " + e.getDirection() + ", state " + e.getState());
        }
    }
}
