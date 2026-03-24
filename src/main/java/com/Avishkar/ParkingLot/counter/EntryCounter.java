package com.Avishkar.ParkingLot.counter;

import com.Avishkar.ParkingLot.counter.Counter;
import com.Avishkar.ParkingLot.enums.SlotType;
import com.Avishkar.ParkingLot.exception.ParkingLotFullException;
import com.Avishkar.ParkingLot.models.GatePosition;
import com.Avishkar.ParkingLot.models.Ticket;
import com.Avishkar.ParkingLot.models.Vehicle;
import com.Avishkar.ParkingLot.slot.Slot;
import com.Avishkar.ParkingLot.slot.SlotWithDistance;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class EntryCounter extends Counter {
    private final List<SlotWithDistance> sortedSlots ;

    public EntryCounter(String counterId, GatePosition position ,List<SlotWithDistance> sortedSlots ){
        super(counterId,position) ;
        this.sortedSlots = sortedSlots ;
    }

    public Slot getNearestAvailableSlot(SlotType type ){
        for( SlotWithDistance entry : sortedSlots ){

            if( entry.slot.getType() == type ){
                if (entry.slot.book()){
                    return entry.slot ;
                }
            }
        }

        return  null ;

    }

    public Ticket generateTicket(
            Vehicle vehicle ,
            SlotType slotType ,
            LocalDateTime entryTime) {

        Slot slot = getNearestAvailableSlot(slotType) ;

        if( slot == null ) {
            throw new ParkingLotFullException(
                    "No available " + slotType + "  slots in the parking lot."
            );
        }

        String ticketId = "TKT-" + UUID.randomUUID().toString().substring(0,8).toUpperCase();

        return new Ticket(ticketId,vehicle,entryTime,this.counterId,slot );



    }




}