package lld.example.LLD.parkinglot;

import java.util.List;

// The lot manages all floors; each floor manages its own spots.
public class ParkingLot {

    private String parkingLotId;

    private List<ParkingFloor> floors;

    private SpotAllocationStrategy allocationStrategy;

    private PricingStrategy pricingStrategy;

    public ParkingLot(String parkingLotId,
                      List<ParkingFloor> floors,
                      SpotAllocationStrategy allocationStrategy,
                      PricingStrategy pricingStrategy) {
        this.parkingLotId = parkingLotId;
        this.floors = floors;
        this.allocationStrategy = allocationStrategy;
        this.pricingStrategy = pricingStrategy;
    }

    public String getParkingLotId() {
        return parkingLotId;
    }

    public List<ParkingFloor> getFloors() {
        return floors;
    }

    public SpotAllocationStrategy getAllocationStrategy() {
        return allocationStrategy;
    }

    public PricingStrategy getPricingStrategy() {
        return pricingStrategy;
    }
}
