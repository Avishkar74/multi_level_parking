package com.Avishkar.ParkingLot.floor;

import com.Avishkar.ParkingLot.enums.SlotType;
import com.Avishkar.ParkingLot.slot.Slot;

import java.util.ArrayList;
import java.util.List;

public class Floor {

    private final int floorId ;
    private final List<Slot> slots ;

    public Floor(int floorId) {
        this.floorId = floorId;
        this.slots = new ArrayList<>();
    }

    public int getFloorId() {
        return floorId;
    }

    public List<Slot> getSlots() {
        return slots;
    }

    public void addSlot( Slot slot){
        slots.add(slot);
    }

    public long getAvailableCount(SlotType type ){
        return
                slots.stream()
                        .filter( s -> s.getType() == type && s.isAvailable() )
                        .count() ;
    }

    public void showStatus(){
        System.out.println(" Floor " + floorId + ":");
        for( SlotType type : SlotType.values() ){
            System.out.println("    " + type + " available: " + getAvailableCount(type));
        }
    }
}