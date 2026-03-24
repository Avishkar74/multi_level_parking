package com.Avishkar.ParkingLot;

import com.Avishkar.ParkingLot.enums.SlotType;
import com.Avishkar.ParkingLot.enums.VehicleType;
import com.Avishkar.ParkingLot.factory.ParkingLotConfig;
import com.Avishkar.ParkingLot.factory.ParkingLotFactory;
import com.Avishkar.ParkingLot.gate.EntryGate;
import com.Avishkar.ParkingLot.gate.ExitGate;
import com.Avishkar.ParkingLot.lot.ParkingLot;
import com.Avishkar.ParkingLot.models.GatePosition;
import com.Avishkar.ParkingLot.models.Ticket;
import com.Avishkar.ParkingLot.models.Vehicle;
import com.Avishkar.ParkingLot.models.Bill;
import com.Avishkar.ParkingLot.pricing.HourlyPricing;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.time.LocalDateTime;
import java.util.Arrays;

@SpringBootApplication
public class ParkingLotApplication {

	public static void main(String[] args) {
		SpringApplication.run(ParkingLotApplication.class, args);

		// ----------------------------------------------------------------
		// 1. Build the parking lot via factory
		// ----------------------------------------------------------------
		ParkingLotConfig config = new ParkingLotConfig()
				.setNumFloors(2)



				.setSmallSlotsPerFloor(3)
				.setMediumSlotsPerFloor(3)
				.setLargeSlotsPerFloor(2)
				.setEntryGatePositions(Arrays.asList(
						new GatePosition(1, 0, 0),   // Entry Gate 1: Floor 1, far left
						new GatePosition(2, 10, 0)   // Entry Gate 2: Floor 2, right side
				))
				.setExitGatePositions(Arrays.asList(
						new GatePosition(1, 5, 0)    // Exit Gate: Floor 1, middle
				))
				.setPricingStrategy(new HourlyPricing(20.0, 40.0, 80.0))
				.setFloorTravelPenalty(30);

		ParkingLot lot = ParkingLotFactory.createParkingLot(config);

		// ----------------------------------------------------------------
		// 2. Show initial status
		// ----------------------------------------------------------------
		System.out.println("\n--- Initial Status ---");
		lot.showStatus();

		// ----------------------------------------------------------------
		// 3. Vehicle 1 arrives at Entry Gate 1 (Floor 1), wants MEDIUM slot
		// ----------------------------------------------------------------
		EntryGate gate1 = lot.getEntryGates().get(0);
		Vehicle car1 = new Vehicle("KA01CD5678", "RED", "Honda City", com.Avishkar.ParkingLot.enums.VehicleType.FOUR_WHEELER);
		LocalDateTime entry1 = LocalDateTime.of(2024, 6, 15, 10, 0);

		Ticket ticket1 = gate1.getEntryCounter().generateTicket(car1, SlotType.MEDIUM, entry1);
		System.out.println("\n--- Vehicle 1 Parked ---");
		System.out.println(ticket1);

		// ----------------------------------------------------------------
		// 4. Vehicle 2 arrives at Entry Gate 2 (Floor 2), also wants MEDIUM
		//    This tests that the nearest slot from Gate 2's perspective is chosen,
		//    NOT the same slot assigned to Vehicle 1
		// ----------------------------------------------------------------
		EntryGate gate2 = lot.getEntryGates().get(1);
		Vehicle car2 = new Vehicle("MH02AB1234", "BLUE", "Maruti Swift", com.Avishkar.ParkingLot.enums.VehicleType.FOUR_WHEELER);
		LocalDateTime entry2 = LocalDateTime.of(2024, 6, 15, 10, 5);

		Ticket ticket2 = gate2.getEntryCounter().generateTicket(car2, SlotType.MEDIUM, entry2);
		System.out.println("\n--- Vehicle 2 Parked ---");
		System.out.println(ticket2);

		// ----------------------------------------------------------------
		// 5. Vehicle 3 arrives at Gate 1, wants SMALL slot (two-wheeler)
		// ----------------------------------------------------------------
		Vehicle bike = new Vehicle("KA03EF9999", "BLACK", "Royal Enfield", com.Avishkar.ParkingLot.enums.VehicleType.TWO_WHEELER);
		LocalDateTime entry3 = LocalDateTime.of(2024, 6, 15, 10, 10);

		Ticket ticket3 = gate1.getEntryCounter().generateTicket(bike, SlotType.SMALL, entry3);
		System.out.println("\n--- Vehicle 3 Parked ---");
		System.out.println(ticket3);

		// ----------------------------------------------------------------
		// 6. Show status after 3 vehicles parked
		// ----------------------------------------------------------------
		System.out.println("\n--- Status After 3 Vehicles ---");
		lot.showStatus();

		// ----------------------------------------------------------------
		// 7. Vehicle 1 exits — bill generated, slot freed
		// ----------------------------------------------------------------
		ExitGate exitGate = lot.getExitGates().get(0);
		LocalDateTime exit1 = LocalDateTime.of(2024, 6, 15, 13, 30); // 3.5 hours later

		Bill bill1 = exitGate.getExitCounter().generateBill(ticket1, exit1);
		System.out.println("\n--- Vehicle 1 Exited ---");
		System.out.println(bill1);

		// ----------------------------------------------------------------
		// 8. Show status after Vehicle 1 exits (its slot should be freed)
		// ----------------------------------------------------------------
		System.out.println("\n--- Status After Vehicle 1 Exit ---");
		lot.showStatus();

		// ----------------------------------------------------------------
		// 9. Demonstrate that the freed slot is available again
		//    A new vehicle arriving at Gate 1 for MEDIUM should get
		//    the same slot that Vehicle 1 just freed (it's the nearest to Gate 1)
		// ----------------------------------------------------------------
		Vehicle car4 = new Vehicle("DL04GH7777", "WHITE", "Hyundai i20", com.Avishkar.ParkingLot.enums.VehicleType.FOUR_WHEELER);
		LocalDateTime entry4 = LocalDateTime.of(2024, 6, 15, 14, 0);

		Ticket ticket4 = gate1.getEntryCounter().generateTicket(car4, SlotType.MEDIUM, entry4);
		System.out.println("\n--- Vehicle 4 Parked (reusing freed slot) ---");
		System.out.println(ticket4);
		System.out.println("Same slot as Vehicle 1? "
				+ ticket4.getAssignedSlot().getSlotId().equals(
			ticket1.getAssignedSlot().getSlotId()));

	}
}
