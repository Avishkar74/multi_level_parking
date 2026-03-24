package com.Avishkar.ParkingLot.lot;

import com.Avishkar.ParkingLot.enums.SlotType;
import com.Avishkar.ParkingLot.floor.Floor;
import com.Avishkar.ParkingLot.gate.EntryGate;
import com.Avishkar.ParkingLot.gate.ExitGate;

import java.util.List;

public class ParkingLot {

    private final List<Floor> floors ;
    private final List<EntryGate> entryGates ;
    private final List<ExitGate> exitGates ;
    private boolean isOpen ;

    public ParkingLot(List<Floor> floors, List<EntryGate> entryGates, List<ExitGate> exitGates) {
        this.floors = floors;
        this.entryGates = entryGates;
        this.exitGates = exitGates;
        this.isOpen =true ;
    }

    public boolean isOpen(){ return isOpen; }
    public void open(){ isOpen = true ;}

    public List<Floor> getFloors() {
        return floors;
    }

    public List<EntryGate> getEntryGates() {
        return entryGates;
    }

    public List<ExitGate> getExitGates() {
        return exitGates;
    }

    public void showStatus() {
        System.out.println("========== Parking Lot Status ==========");
        System.out.println("Status: " + (isOpen ? "OPEN" : "CLOSED"));
        for (Floor floor : floors) {
            floor.showStatus();
        }

        // Summary across all floors
        System.out.println("  ---- Total Available ----");
        for (SlotType type : SlotType.values()) {
            long total = floors.stream()
                    .mapToLong(f -> f.getAvailableCount(type))
                    .sum();
            System.out.println("  " + type + ": " + total);
        }
        System.out.println("========================================");
    }
}