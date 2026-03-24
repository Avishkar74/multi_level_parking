package com.Avishkar.ParkingLot.counter;

import com.Avishkar.ParkingLot.models.GatePosition;

public abstract class Counter {

    protected final String counterId ;
    protected final GatePosition position ;

    protected  Counter( String counterId , GatePosition position){
        this.counterId = counterId ;
        this.position = position ;
    }

    public String getCounterId() {
        return counterId ;

    }

    public GatePosition getPosition() {
        return position ;
    }

}