package com.Avishkar.ParkingLot.models;

public class GatePosition {
    private final int floor ;
    private final int x ;
    private final int y ;

    public GatePosition(int floor, int x, int y) {
        this.floor = floor;
        this.x = x;
        this.y = y;
    }

    public int getFloor() { return floor; }
    public int getX()     { return x; }
    public int getY()     { return y; }

    @Override
    public String toString() {
        return"GatePostion{floor=" + floor + ", x=" + x + ", y=" + y + "}" ;
    }
}