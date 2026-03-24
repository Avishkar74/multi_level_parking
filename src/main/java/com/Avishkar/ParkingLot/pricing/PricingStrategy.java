package com.Avishkar.ParkingLot.pricing;

import com.Avishkar.ParkingLot.models.Ticket;

import java.time.LocalDateTime;

public interface PricingStrategy {


    double calculate(Ticket ticket , LocalDateTime exitTime ) ;
}