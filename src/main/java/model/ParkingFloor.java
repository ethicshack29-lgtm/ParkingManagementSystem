package model;

import java.util.ArrayList;
import java.util.List;

public class ParkingFloor {
    private int floorNumber;
    private List<ParkingSlot> slots = new ArrayList<>();

    public ParkingFloor() {} // Gson ke liye

    public ParkingFloor(int floorNumber) {
        this.floorNumber = floorNumber;
    }

    public void addSlot(ParkingSlot slot) {
        slots.add(slot);
    }

    public ParkingSlot findAvailableSlot(VehicleType vehicleType) {
        for (ParkingSlot slot : slots) {
            if (!slot.isOccupied() && canFit(slot.getType(), vehicleType)) {
                return slot;
            }
        }
        return null;
    }

    private boolean canFit(SlotType slotType, VehicleType vehicleType) {
        return switch (vehicleType) {
            case BIKE -> true;
            case CAR -> slotType != SlotType.SMALL;
            case TRUCK -> slotType == SlotType.LARGE;
        };
    }

    public int getFloorNumber() { return floorNumber; }
    public List<ParkingSlot> getSlots() { return slots; }

    public void printStatus() {
        long occupied = slots.stream().filter(ParkingSlot::isOccupied).count();
        long total = slots.size();
        System.out.printf("  Floor %-2d : %2d/%2d free%n", floorNumber, total - occupied, total);
    }
}