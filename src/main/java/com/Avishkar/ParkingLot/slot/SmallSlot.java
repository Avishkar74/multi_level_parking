package com.Avishkar.ParkingLot.slot;

import com.Avishkar.ParkingLot.enums.SlotType;
import com.Avishkar.ParkingLot.models.SlotPosition;

public class SmallSlot extends Slot {

    public SmallSlot(String slotId , SlotPosition position){
        super(slotId,position);
    }

    @Override
    public SlotType getType() {
        return SlotType.SMALL ;
    }
}