package com.airline.booking.pricing;

import com.airline.booking.Seat;
import com.airline.flight.Flight;
import com.airline.user.FrequentFlyerPassenger;
import com.airline.user.Passenger;
import java.util.Locale;

public class FrequentFlyerPricingStrategy implements PricingStrategy {
    private final StandardPricingStrategy standardPricing = new StandardPricingStrategy();

    @Override
    public double calculate(Flight flight, Seat seat, Passenger passenger) {
        return standardPricing.calculate(flight, seat, passenger) * (1.0 - getDiscountRate(passenger));
    }

    @Override
    public double getDiscountRate(Passenger passenger) {
        if (!(passenger instanceof FrequentFlyerPassenger flyer)) {
            return 0.0;
        }
        String tier = flyer.getMembershipLevel().trim().toUpperCase(Locale.ROOT);
        return switch (tier) {
            case "PLATINUM" -> 0.15;
            case "GOLD" -> 0.10;
            case "BRONZE" -> 0.05;
            default -> 0.0;
        };
    }
}
