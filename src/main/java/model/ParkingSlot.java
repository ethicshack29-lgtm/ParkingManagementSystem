package model;

public class ParkingSlot {
    private int slotNumber;
    private SlotType type;
    private boolean isOccupied;
    private Vehicle parkedVehicle;

    public ParkingSlot() {} // Gson ke liye

    public ParkingSlot(int slotNumber, SlotType type) {
        this.slotNumber = slotNumber;
        this.type = type;
        this.isOccupied = false;
    }

    public boolean parkVehicle(Vehicle vehicle) {
        if (!isOccupied) {
            this.parkedVehicle = vehicle;
            this.isOccupied = true;
            return true;
        }
        return false;
    }

    public void unparkVehicle() {
        this.parkedVehicle = null;
        this.isOccupied = false;
    }

    public boolean isOccupied() { return isOccupied; }
    public SlotType getType() { return type; }
    public int getSlotNumber() { return slotNumber; }
    public Vehicle getParkedVehicle() { return parkedVehicle; }
}