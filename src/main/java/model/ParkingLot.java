package model;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ParkingLot {
    private String name;
    private List<ParkingFloor> floors = new ArrayList<>();
    private Map<String, Ticket> activeTickets = new HashMap<>();
    private static final DateTimeFormatter ID_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");

    public ParkingLot() {} // Gson ke liye (optional)

    public ParkingLot(String name) {
        this.name = name;
    }

    public void addFloor(ParkingFloor floor) {
        floors.add(floor);
    }

    public Ticket parkVehicle(Vehicle vehicle) {
        for (ParkingFloor floor : floors) {
            ParkingSlot slot = floor.findAvailableSlot(vehicle.getType());
            if (slot != null && slot.parkVehicle(vehicle)) {
                String ticketId = generateTicketId(floor.getFloorNumber(), slot.getSlotNumber());
                Ticket ticket = new Ticket(ticketId, LocalDateTime.now(), vehicle,
                                          floor.getFloorNumber(), slot.getSlotNumber());
                activeTickets.put(ticketId, ticket);
                return ticket;
            }
        }
        return null;
    }

    private String generateTicketId(int floor, int slot) {
        String timestamp = LocalDateTime.now().format(ID_FORMATTER);
        return "P-" + floor + "-" + String.format("%03d", slot) + "-" + timestamp;
    }

    public double exitVehicle(String ticketId) {
        Ticket ticket = activeTickets.remove(ticketId);
        if (ticket == null) return -1;

        LocalDateTime exitTime = LocalDateTime.now();
        double fee = calculateFee(ticket, exitTime);

        // Unpark
        for (ParkingFloor floor : floors) {
            if (floor.getFloorNumber() == ticket.getFloorNumber()) {
                for (ParkingSlot slot : floor.getSlots()) {
                    if (slot.getSlotNumber() == ticket.getSlotNumber()) {
                        slot.unparkVehicle();
                        break;
                    }
                }
                break;
            }
        }
        return fee;
    }

    private double calculateFee(Ticket ticket, LocalDateTime exitTime) {
        long minutes = Duration.between(ticket.getEntryTime(), exitTime).toMinutes();
        long hours = (minutes + 59) / 60;
        if (hours == 0) hours = 1;

        double hourlyRate = switch (ticket.getVehicle().getType()) {
            case BIKE -> 20.0;
            case CAR -> 40.0;
            case TRUCK -> 80.0;
        };

        double total = hours * hourlyRate;
        if (hours > 12) total = Math.min(total, 400);
        return Math.round(total * 100.0) / 100.0;
    }

    public void displayStatus() {
        System.out.println("\n=== " + name.toUpperCase() + " STATUS ===");
        for (ParkingFloor floor : floors) floor.printStatus();
        System.out.println("Active Vehicles: " + activeTickets.size());
    }

    // Extra methods for GUI + JSON
    public List<ParkingFloor> getFloors() { return floors; }
    public Map<String, Ticket> getActiveTickets() { return activeTickets; }
    public Ticket getTicket(String ticketId) { return activeTickets.get(ticketId); }
}