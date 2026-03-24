
```mermaid
classDiagram

    class ParkingLotFactory {
        +createParkingLot(config) ParkingLot
        -createFloors(config) List~Floor~
        -createEntryGates(config, allSlots) List~EntryGate~
        -createExitGates(config) List~ExitGate~
        -computeSortedSlots(gatePos, allSlots) List~SlotWithDistance~
        -computeDistance(gatePos, slotPos) int
    }

    class ParkingLotConfig {
        +numFloors: int
        +smallSlotsPerFloor: int
        +mediumSlotsPerFloor: int
        +largeSlotsPerFloor: int
        +entryGatePositions: List~GatePosition~
        +exitGatePositions: List~GatePosition~
        +pricingStrategy: PricingStrategy
    }

    class ParkingLot {
        -floors: List~Floor~
        -entryGates: List~EntryGate~
        -exitGates: List~ExitGate~
        -isOpen: boolean
        +isOpen() boolean
        +showStatus() void
        +getEntryGates() List~EntryGate~
        +getExitGates() List~ExitGate~
    }

    class Floor {
        -floorId: int
        -slots: List~Slot~
        +getSlots() List~Slot~
        +getAvailableCount(type SlotType) int
        +showStatus() void
    }

    class Slot {
        <<abstract>>
        -slotId: String
        -type: SlotType
        -isAvailable: AtomicBoolean
        -position: SlotPosition
        +book() boolean
        +release() void
        +isAvailable() boolean
        +getType() SlotType
        +getSlotId() String
        +getPosition() SlotPosition
    }

    class SmallSlot { +getType() SlotType }
    class MediumSlot { +getType() SlotType }
    class LargeSlot  { +getType() SlotType }

    class SlotWithDistance {
        +slot: Slot
        +distance: int
    }

    class EntryGate {
        -gateId: String
        -position: GatePosition
        -entryCounter: EntryCounter
        +getEntryCounter() EntryCounter
    }

    class ExitGate {
        -gateId: String
        -position: GatePosition
        -exitCounter: ExitCounter
        +getExitCounter() ExitCounter
    }

    class Counter {
        <<abstract>>
        -counterId: String
        -position: GatePosition
    }

    class EntryCounter {
        -sortedSlots: List~SlotWithDistance~
        +getNearestAvailableSlot(type SlotType) Slot
        +generateTicket(vehicle, slotType, time) Ticket
    }

    class ExitCounter {
        -pricingStrategy: PricingStrategy
        +generateBill(ticket Ticket, exitTime DateTime) Bill
    }

    class PricingStrategy {
        <<interface>>
        +calculate(ticket Ticket, exitTime DateTime) double
    }

    class HourlyPricing {
        -smallRate: double
        -mediumRate: double
        -largeRate: double
        +calculate(ticket, exitTime) double
    }

    class FlatRatePricing {
        -flatAmount: double
        +calculate(ticket, exitTime) double
    }

    class Ticket {
        -ticketId: String
        -vehicle: Vehicle
        -entryTime: DateTime
        -entryGateId: String
        -assignedSlot: Slot
        +getAssignedSlot() Slot
        +getEntryTime() DateTime
    }

    class Bill {
        -billId: String
        -ticket: Ticket
        -exitTime: DateTime
        -amount: double
        +getAmount() double
    }

    class Vehicle {
        -vehicleNumber: String
        -color: String
        -model: String
        -vehicleType: VehicleType
    }

    class GatePosition { -floor: int; -x: int; -y: int }
    class SlotPosition  { -floor: int; -x: int; -y: int }
    class SlotType      { <<enumeration>> SMALL; MEDIUM; LARGE }
    class VehicleType   { <<enumeration>> TWO_WHEELER; FOUR_WHEELER; BUS }

    ParkingLotFactory --> ParkingLot : creates
    ParkingLotFactory --> ParkingLotConfig : uses
    ParkingLot --> Floor : contains
    ParkingLot --> EntryGate : contains
    ParkingLot --> ExitGate : contains
    Floor --> Slot : contains
    Slot <|-- SmallSlot
    Slot <|-- MediumSlot
    Slot <|-- LargeSlot
    EntryGate --> EntryCounter : has
    ExitGate --> ExitCounter : has
    Counter <|-- EntryCounter
    Counter <|-- ExitCounter
    EntryCounter --> SlotWithDistance : holds sorted list of
    SlotWithDistance --> Slot : references (shared object)
    EntryCounter --> Ticket : creates
    ExitCounter --> Bill : creates
    ExitCounter --> PricingStrategy : uses
    PricingStrategy <|.. HourlyPricing
    PricingStrategy <|.. FlatRatePricing
    Ticket --> Vehicle : references
    Ticket --> Slot : references
    Bill --> Ticket : references
```