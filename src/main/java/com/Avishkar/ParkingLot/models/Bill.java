package com.Avishkar.ParkingLot.models;

import com.Avishkar.ParkingLot.models.Ticket;

import java.time.LocalDateTime;

public class Bill {

    private final String billId ;
    private final Ticket ticket ;
    private final LocalDateTime exitTime ;
    private final double amount ;

    public Bill(String billId, Ticket ticket, LocalDateTime exitTime, double amount) {
        this.billId = billId;
        this.ticket = ticket;
        this.exitTime = exitTime;
        this.amount = amount;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getExitTime() {
        return exitTime;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public String getBillId() {
        return billId;
    }

    @Override
    public String toString() {
        return "Bill{id=" + billId
                + ", vehicle=" + ticket.getVehicle().getVehicleNumber()
                + ", amount=₹" + amount
                + ", exit="    + exitTime + "}";
    }
}