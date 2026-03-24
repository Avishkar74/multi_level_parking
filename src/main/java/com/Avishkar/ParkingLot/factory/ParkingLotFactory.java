package com.Avishkar.ParkingLot.factory;

import com.Avishkar.ParkingLot.counter.EntryCounter;
import com.Avishkar.ParkingLot.counter.ExitCounter;
import com.Avishkar.ParkingLot.floor.Floor;
import com.Avishkar.ParkingLot.gate.EntryGate;
import com.Avishkar.ParkingLot.gate.ExitGate;
import com.Avishkar.ParkingLot.lot.ParkingLot;
import com.Avishkar.ParkingLot.models.GatePosition;
import com.Avishkar.ParkingLot.models.SlotPosition;
import com.Avishkar.ParkingLot.slot.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ParkingLotFactory {


    public static ParkingLot createParkingLot( ParkingLotConfig config ){

        List<Floor> floors = new ArrayList<>();
        List<Slot> allSlots = new ArrayList<>();



        for( int f = 1 ; f <= config.getNumFloors() ; f++ ){

            Floor floor = new Floor(f) ;

            int slotX = 0 ;

            for(  int i = 0 ; i < config.getSmallSlotsPerFloor() ; i++ ){

                String id = "S-" + f + "-" + (i+1) ;
                SlotPosition pos = new SlotPosition(f , slotX++ , 0);
                SmallSlot slot = new SmallSlot(id,pos);
                floor.addSlot(slot);
                allSlots.add(slot);
            }

            for( int i = 0 ; i < config.getMediumSlotsPerFloor() ; i++ ){
                String id = "M-" + f + "-" + (i+1) ;
                SlotPosition pos = new SlotPosition(f,slotX++,1) ;
                MediumSlot slot = new MediumSlot(id,pos) ;
                floor.addSlot(slot);
                allSlots.add(slot);
            }

            for( int i = 0 ; i < config.getLargeSlotsPerFloor() ; i++ ){
                String id = "L-" + f + "-" + (i+1) ;
                SlotPosition pos = new SlotPosition(f,slotX++,2);
                LargeSlot slot = new LargeSlot(id,pos) ;
                floor.addSlot(slot);
                allSlots.add(slot) ;
            }

            floors.add(floor) ;
        }

        List<EntryGate> entryGates = new ArrayList<>() ;
        int gateIndex = 1 ;

        for( GatePosition gatePos : config.getEntryGatePositions() ){

            String gateId = "EG-" + gateIndex ;
            String counterId = "EC-" + gateIndex ;
            gateIndex++ ;

            List<SlotWithDistance> sortedSlots = buildSortedSlots(
                    gatePos,allSlots,config.getFloorTravelPenalty()
            );

            EntryCounter counter = new EntryCounter(counterId,gatePos,sortedSlots );
            EntryGate gate = new EntryGate(gateId,gatePos,counter);
            entryGates.add(gate);
        }

        List<ExitGate> exitGates = new ArrayList<>();
        int exitIndex = 1 ;

        for( GatePosition gatePos : config.getExitGatePositions() ){

            String gateId = "XG-" + exitIndex ;
            String counterId = "XC-" + exitIndex ;
            exitIndex++ ;

            ExitCounter counter = new ExitCounter(counterId,gatePos,config.getPricingStrategy());
            ExitGate gate = new ExitGate(gateId,gatePos,counter) ;
            exitGates.add(gate);
        }

        return new ParkingLot(floors,entryGates,exitGates);



    }

    private static List<SlotWithDistance> buildSortedSlots(GatePosition gatePos, List<Slot> allSlots, int floorTravelPenalty) {

        List<SlotWithDistance> result = new ArrayList<>() ;


        for(Slot slot : allSlots ){

            SlotPosition sp = slot.getPosition() ;
            int distance =
                      Math.abs(gatePos.getX() - sp.getX() )
                    + Math.abs(gatePos.getY() - sp.getY() )
                    + Math.abs(gatePos.getFloor() - sp.getFloor() ) * floorTravelPenalty ;

            result.add( new SlotWithDistance(slot,distance) );
        }

        result.sort(Comparator.comparingInt(e -> e.distance));

        return result ;

    }
}