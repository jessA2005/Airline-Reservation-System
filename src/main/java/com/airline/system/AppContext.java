package com.airline;

import com.airline.system.AirlineSystem;
import com.airline.system.event.LoyaltyPointsListener;

public class AppContext {
    private final AirlineSystem system;

    public AppContext() {
        this.system = AirlineSystem.getInstance();
        this.system.addBookingEventListener(new LoyaltyPointsListener());
    }

    public AirlineSystem getSystem() {
        return system;
    }
}
