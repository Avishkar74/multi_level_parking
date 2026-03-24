package com.Avishkar.ParkingLot.factory;

import com.Avishkar.ParkingLot.models.GatePosition;
import com.Avishkar.ParkingLot.pricing.PricingStrategy;

import java.util.List;

public class ParkingLotConfig {

    private PricingStrategy pricingStrategy;
    private int numFloors ;
    private int smallSlotsPerFloor ;
    private int mediumSlotsPerFloor ;
    private int largeSlotsPerFloor ;
    private List<GatePosition> entryGatePositions ;
    private List<GatePosition> exitGatePositions ;

    private int floorTravelPenalty = 30 ;

    public PricingStrategy getPricingStrategy() {
        return pricingStrategy;
    }

    public ParkingLotConfig setPricingStrategy(PricingStrategy pricingStrategy) {
        this.pricingStrategy = pricingStrategy;
        return this;
    }

    public List<GatePosition> getExitGatePositions() {
        return exitGatePositions;
    }

    public ParkingLotConfig setExitGatePositions(List<GatePosition> exitGatePositions) {
        this.exitGatePositions = exitGatePositions;
        return this;
    }

    public List<GatePosition> getEntryGatePositions() {
        return entryGatePositions;
    }

    public ParkingLotConfig setEntryGatePositions(List<GatePosition> entryGatePositions) {
        this.entryGatePositions = entryGatePositions;
        return this;
    }

    public int getLargeSlotsPerFloor() {
        return largeSlotsPerFloor;
    }

    public ParkingLotConfig setLargeSlotsPerFloor(int largeSlotsPerFloor) {
        this.largeSlotsPerFloor = largeSlotsPerFloor;
        return this;
    }

    public int getMediumSlotsPerFloor() {
        return mediumSlotsPerFloor;
    }

    public ParkingLotConfig setMediumSlotsPerFloor(int mediumSlotsPerFloor) {
        this.mediumSlotsPerFloor = mediumSlotsPerFloor;
        return this;
    }

    public int getSmallSlotsPerFloor() {
        return smallSlotsPerFloor;
    }

    public ParkingLotConfig setSmallSlotsPerFloor(int smallSlotsPerFloor) {
        this.smallSlotsPerFloor = smallSlotsPerFloor;
        return this;
    }

    public int getNumFloors() {
        return numFloors;
    }

    public ParkingLotConfig setNumFloors(int numFloors) {
        this.numFloors = numFloors;
        return this;
    }

    public int getFloorTravelPenalty() {
        return floorTravelPenalty;
    }

    public ParkingLotConfig setFloorTravelPenalty(int floorTravelPenalty) {
        this.floorTravelPenalty = floorTravelPenalty;
        return this;
    }
}