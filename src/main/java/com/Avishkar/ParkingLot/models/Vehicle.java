package com.Avishkar.ParkingLot.models;

import com.Avishkar.ParkingLot.enums.VehicleType;

public class Vehicle {

    private final String vehicleNumber ;
    private final String color ;
    private final String model ;
    private final VehicleType vehicleType ;

    public Vehicle(String vehicleNumber, String color, String model, VehicleType vehicleType) {
        this.vehicleNumber = vehicleNumber;
        this.color = color;
        this.model = model;
        this.vehicleType = vehicleType;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public String getColor() {
        return color;
    }

    public String getModel() {
        return model;
    }

    public VehicleType getVehicleType() {
        return vehicleType;
    }

    @Override
    public String toString() {
        return "Vehicle{" +
                "vehicleNumber='" + vehicleNumber + '\'' +
                ", color='" + color + '\'' +
                ", model='" + model + '\'' +
                ", vehicleType='" + vehicleType + '\'' +
                '}';
    }

}