package com.Avishkar.ParkingLot.slot;

import com.Avishkar.ParkingLot.slot.Slot;

public final class SlotWithDistance {

    public final Slot slot ;
    public final int distance ;

    public SlotWithDistance(Slot slot, int distance) {
        this.slot = slot;
        this.distance = distance;
    }

    @Override
    public String toString() {
        return slot.getSlotId() + "(distance=" + distance + ")";
    }
}