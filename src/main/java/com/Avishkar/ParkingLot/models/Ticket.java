package com.Avishkar.ParkingLot.models;

import com.Avishkar.ParkingLot.slot.Slot;

import java.time.LocalDateTime;

public class Ticket {
    private final String ticketId ;
    private final Vehicle vehicle ;
    private final LocalDateTime entryTime ;
    private final String entryGateId ;
    private final Slot assignedSlot ;

    public Ticket(String ticketId, Vehicle vehicle, LocalDateTime entryTime, String entryGateId, Slot assignedSlot) {
        this.ticketId = ticketId;
        this.vehicle = vehicle;
        this.entryTime = entryTime;
        this.entryGateId = entryGateId;
        this.assignedSlot = assignedSlot;
    }

    public String getTicketId() {
        return ticketId;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public LocalDateTime getEntryTime() {
        return entryTime;
    }

    public String getEntryGateId() {
        return entryGateId;
    }

    public Slot getAssignedSlot() {
        return assignedSlot;
    }

    @Override
    public String toString() {
        return "Ticket{" +
                "ticketId='" + ticketId + '\'' +
                ", vehicle=" + vehicle +
                ", entryTime=" + entryTime +
                ", entryGateId='" + entryGateId + '\'' +
                ", assignedSlot=" + assignedSlot +
                '}';
    }
}