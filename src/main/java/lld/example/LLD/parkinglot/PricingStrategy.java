package lld.example.LLD.parkinglot;

// Strategy Pattern: hourly, flat, weekend, dynamic... each is a new class.
public interface PricingStrategy {

    double calculateFee(ParkingTicket ticket);
}
