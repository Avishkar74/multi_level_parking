package com.Avishkar.ParkingLot.gate;

import com.Avishkar.ParkingLot.counter.EntryCounter;
import com.Avishkar.ParkingLot.models.GatePosition;

public class EntryGate {
    private final String gateId ;
    private final GatePosition position ;
    private final EntryCounter entryCounter ;

    public EntryGate(String gateId, GatePosition position, EntryCounter entryCounter) {
        this.gateId = gateId;
        this.position = position;
        this.entryCounter = entryCounter;
    }

    public String getGateId() {
        return gateId;
    }

    public GatePosition getPosition() {
        return position;
    }

    public EntryCounter getEntryCounter() {
        return entryCounter;
    }

    @Override
    public String toString(){
        return "EntryGate{id=" + gateId + ", position=" + position + "}" ;
    }
}