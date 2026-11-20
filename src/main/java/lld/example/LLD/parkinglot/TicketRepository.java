package lld.example.LLD.parkinglot;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// In-memory store for tickets. In a real system this is a DB table, with a
// unique constraint so one vehicle can't have two ACTIVE tickets.
public class TicketRepository {

    private final Map<String, ParkingTicket> tickets = new ConcurrentHashMap<>();

    public void save(ParkingTicket ticket) {
        tickets.put(ticket.getTicketId(), ticket);
    }

    public boolean hasActiveTicket(String vehicleNumber) {
        return tickets.values().stream()
                .anyMatch(ticket -> ticket.getStatus() == TicketStatus.ACTIVE
                        && ticket.getVehicle().getVehicleNumber().equals(vehicleNumber));
    }
}
