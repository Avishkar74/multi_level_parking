package com.Avishkar.ParkingLot.pricing;

import com.Avishkar.ParkingLot.enums.SlotType;
import com.Avishkar.ParkingLot.models.Ticket;
import com.Avishkar.ParkingLot.pricing.PricingStrategy;

import java.time.Duration;
import java.time.LocalDateTime;

public class HourlyPricing implements PricingStrategy {

    private final double smallRate ;
    private final double mediumRate ;
    private final double largeRate ;

    public HourlyPricing(double smallRate, double mediumRate, double largeRate) {
        this.smallRate = smallRate;
        this.mediumRate = mediumRate;
        this.largeRate = largeRate;
    }

    @Override
    public double calculate(Ticket ticket, LocalDateTime exitTime) {

        Duration duration = Duration.between(ticket.getEntryTime(),exitTime);

        long hours = Math.max(1,(long) Math.ceil(  duration.toMinutes() / 60.0)) ;

        double rate = getRateForSlotType( ticket.getAssignedSlot().getType());
        return  hours * rate ;
    }

    private double getRateForSlotType(SlotType type){
        switch (type){
            case SMALL : return smallRate ;
            case MEDIUM : return mediumRate ;
            case LARGE : return largeRate ;
            default : throw new IllegalArgumentException("Unknown Slot Type: " + type );
        }
    }
}