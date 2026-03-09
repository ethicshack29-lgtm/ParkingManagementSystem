package model;

import java.time.LocalDateTime;

public class Ticket {
    private String ticketId;
    private LocalDateTime entryTime;
    private Vehicle vehicle;
    private int floorNumber;
    private int slotNumber;

    public Ticket() {} // Gson ke liye

    public Ticket(String ticketId, LocalDateTime entryTime, Vehicle vehicle, int floorNumber, int slotNumber) {
        this.ticketId = ticketId;
        this.entryTime = entryTime;
        this.vehicle = vehicle;
        this.floorNumber = floorNumber;
        this.slotNumber = slotNumber;
    }

    public String getTicketId() { return ticketId; }
    public LocalDateTime getEntryTime() { return entryTime; }
    public Vehicle getVehicle() { return vehicle; }
    public int getFloorNumber() { return floorNumber; }
    public int getSlotNumber() { return slotNumber; }

    @Override
    public String toString() {
        return "Ticket ID : " + ticketId + "\nVehicle : " + vehicle +
               "\nFloor : " + floorNumber + "\nSlot : " + slotNumber;
    }
}