package com.Avishkar.ParkingLot.slot;

import com.Avishkar.ParkingLot.enums.SlotType;
import com.Avishkar.ParkingLot.models.SlotPosition;

public class LargeSlot extends Slot {
    public LargeSlot(String slotId, SlotPosition position) {
        super(slotId, position);
    }

    @Override
    public SlotType getType() {
        return SlotType.LARGE ;
    }
}