package model;

public class Vehicle {
    private VehicleType type;
    private String registrationNumber;

    public Vehicle() {} // Gson ke liye

    public Vehicle(VehicleType type, String registrationNumber) {
        this.type = type;
        this.registrationNumber = registrationNumber;
    }

    public VehicleType getType() { return type; }
    public String getRegistrationNumber() { return registrationNumber; }

    @Override
    public String toString() {
        return type + " - " + registrationNumber;
    }
}