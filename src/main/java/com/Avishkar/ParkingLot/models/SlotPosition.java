package com.Avishkar.ParkingLot.models;

public class SlotPosition {
    private final int floor ;
    private final int x ;
    private final int y ;
    public SlotPosition(int floor, int x, int y) {
        this.floor = floor;
        this.x = x;
        this.y = y;
    }

    public int getFloor() {
        return floor;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    @Override
    public String toString() {
        return "Slotpostion{" +
                "floor=" + floor +
                ", x=" + x +
                ", y=" + y +
                '}';
    }
}
