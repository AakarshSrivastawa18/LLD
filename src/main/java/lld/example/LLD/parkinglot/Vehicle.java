package lld.example.LLD.parkinglot;

// Abstract because all vehicles share a number and a type.
// A new vehicle type = a new subclass; existing classes don't change.
public abstract class Vehicle {

    private String vehicleNumber;
    private VehicleType vehicleType;

    public Vehicle(String vehicleNumber,
                   VehicleType vehicleType) {
        this.vehicleNumber = vehicleNumber;
        this.vehicleType = vehicleType;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }
}
