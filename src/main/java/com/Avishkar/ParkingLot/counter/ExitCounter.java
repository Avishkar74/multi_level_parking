package com.Avishkar.ParkingLot.counter;

import com.Avishkar.ParkingLot.counter.Counter;
import com.Avishkar.ParkingLot.models.Bill;
import com.Avishkar.ParkingLot.models.GatePosition;
import com.Avishkar.ParkingLot.models.Ticket;
import com.Avishkar.ParkingLot.pricing.PricingStrategy;

import java.time.LocalDateTime;
import java.util.UUID;

public class ExitCounter extends Counter {

    private final PricingStrategy pricingStrategy ;


    public ExitCounter(String counterId, GatePosition position, PricingStrategy pricingStrategy) {
        super(counterId, position);
        this.pricingStrategy = pricingStrategy ;
    }

    public Bill generateBill(Ticket ticket , LocalDateTime exitTime ){


        ticket.getAssignedSlot().release();

        double amount = pricingStrategy.calculate( ticket ,exitTime ) ;

        String billId = "BILL-" + UUID.randomUUID().toString().substring(0,8).toUpperCase() ;
        return  new Bill(billId,ticket,exitTime,amount);
    }


}