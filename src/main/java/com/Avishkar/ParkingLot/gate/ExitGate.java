package com.Avishkar.ParkingLot.gate;

import com.Avishkar.ParkingLot.counter.ExitCounter;
import com.Avishkar.ParkingLot.models.GatePosition;

public class ExitGate {
    private final String gateId ;
    private final GatePosition position ;
    private final ExitCounter exitCounter ;

    public ExitGate(String gateId, GatePosition position, ExitCounter exitCounter) {
        this.gateId = gateId;
        this.position = position;
        this.exitCounter = exitCounter;
    }

    public String getGateId() {
        return gateId;
    }

    public GatePosition getPosition() {
        return position;
    }

    public ExitCounter getExitCounter() {
        return exitCounter;
    }

    @Override
    public String toString(){
        return "ExitGate{id=" + gateId + ", position=" + position + "}" ;
    }
}