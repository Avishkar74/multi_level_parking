package com.Avishkar.ParkingLot.pricing;

import com.Avishkar.ParkingLot.models.Ticket;
import com.Avishkar.ParkingLot.pricing.PricingStrategy;

import java.time.LocalDateTime;

public class FlatRatePricing implements PricingStrategy {

    private final double flatAmount;

    public FlatRatePricing(double flatAmount) {
        this.flatAmount = flatAmount;
    }

    @Override
    public double calculate(Ticket ticket, LocalDateTime exitTime) {
        return flatAmount;
    }
}