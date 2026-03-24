package com.Avishkar.ParkingLot.slot;

import java.util.concurrent.atomic.AtomicBoolean;

import com.Avishkar.ParkingLot.enums.SlotType;
import com.Avishkar.ParkingLot.models.SlotPosition;


public abstract class Slot {


    private final String slotId ;
    private final SlotPosition position ;
    // AtomicBoolean guarantees thread-safe check-and-set without synchronized blocks
    private final AtomicBoolean isAvailable = new AtomicBoolean(true);

    protected Slot(String slotId, SlotPosition position) {
        this.slotId   = slotId;
        this.position = position;
    }

    public boolean book() {
        return isAvailable.compareAndSet(true,false ) ;

    }

    public void release(){
        isAvailable.set(true ) ;

    }

    public boolean isAvailable() {
        return isAvailable.get() ;
    }


    public SlotPosition getPosition() {
        return position;
    }

    public String getSlotId() {
        return slotId;
    }

    public abstract SlotType getType();

    @Override
    public String toString() {
        return getType() + "-" + slotId + "[" + (isAvailable() ? "FREE" : "BOOKED") + "]";
    }
}