# Low Level Design: Multi-Level Parking Lot System
### Complete Learning Notes with Design Evolution, Patterns & Interview Prep

---

## Table of Contents

1. [Problem Understanding](#1-problem-understanding)
2. [Initial Naive Design — Version 0](#2-initial-naive-design--version-0)
3. [Design Improvement — Version 1: Introducing Abstraction](#3-design-improvement--version-1-introducing-abstraction)
4. [Design Improvement — Version 2: Factory Pattern for Construction](#4-design-improvement--version-2-factory-pattern-for-construction)
5. [Design Improvement — Version 3: Strategy Pattern for Pricing](#5-design-improvement--version-3-strategy-pattern-for-pricing)
6. [Design Pattern Introduction: Full Pattern Mapping](#6-design-pattern-introduction-full-pattern-mapping)
7. [Final Design — Version 4: Complete Architecture](#7-final-design--version-4-complete-architecture)
8. [getNearestSlot — DSA Deep Dive](#8-getnearestslot--dsa-deep-dive)
9. [Concurrency Design](#9-concurrency-design)
10. [Extensibility Analysis](#10-extensibility-analysis)
11. [SOLID Principle Analysis](#11-solid-principle-analysis)
12. [Mental Model / Interview Thinking](#12-mental-model--interview-thinking)
13. [Interview Questions and Solutions](#13-interview-questions-and-solutions)

---

## 1. Problem Understanding

### What Are We Building?

Imagine a large multi-storey parking lot like the ones you find at airports or malls. It has multiple floors, multiple entry gates (possibly on different floors), and three sizes of parking spaces for different vehicle types.

When a vehicle arrives, the system should:
- Find the nearest available slot to the entry gate the vehicle entered from
- Issue a parking ticket with all relevant details
- When the vehicle leaves, calculate the bill based on how long they parked and what slot type was used

A human attendant is assumed to be present at each entry gate, looking at a dashboard showing available slots.

---

### Functional Requirements

| # | Requirement |
|---|-------------|
| F1 | Accept a vehicle at an entry gate and generate a parking ticket |
| F2 | Assign the nearest available slot from the entry gate to the vehicle |
| F3 | Support three slot types: Small (two-wheelers), Medium (cars), Large (buses) |
| F4 | Generate a bill when the vehicle exits, based on slot type and duration |
| F5 | Show current available slot counts by type on a dashboard |
| F6 | Support multiple floors with multiple entry and exit gates |
| F7 | The parking lot can be open or closed |

---

### Non-Functional Requirements

| # | Requirement |
|---|-------------|
| NF1 | Thread-safety: two vehicles at different gates must not be assigned the same slot |
| NF2 | The system should be extensible for new slot types or pricing strategies |
| NF3 | The system should be configurable at startup |
| NF4 | Nearest-slot logic should be efficient |

---

### Hidden Design Constraints

- Pricing is by slot type and duration, NOT by vehicle type. A motorcycle in a large slot pays the large slot rate.
- Distance is per gate, not per floor. Each entry gate needs its own distance data to every slot.
- Entry and Exit are separate concerns. They may be on different floors and have different responsibilities.
- A Counter is the desk at a gate. Entry counter generates tickets; exit counter generates bills.

---

### Possible Future Extensions

- Add EV charging slots
- Add reserved or VIP slots
- Add monthly subscription billing
- Add online pre-booking
- Dynamic pricing during peak hours

---

## 2. Initial Naive Design — Version 0

### How a Beginner Thinks About This

A beginner developer starts by mirroring the real world with classes and puts all logic inside a central class without thinking about extensibility.

```java
// Naive client code
ParkingLot lot = new ParkingLot(3, 2, 2); // 3 floors, 2 entry, 2 exit
lot.parkVehicle("KA01AB1234", "RED", "Activa", "SMALL", "GATE_1");
lot.generateBill("TICKET_001", exitTime);
lot.showStatus();
```

### Naive Class Diagram

```
+---------------------------+
|       ParkingLot          |
+---------------------------+
| - floors: Floor[]         |
| - entryGates: int         |
| - exitGates: int          |
+---------------------------+
| + parkVehicle(...)        |
| + generateBill(...)       |
| + showStatus()            |
| + findNearestSlot(...)    |
+---------------------------+
         |
         | contains
         v
+---------------------------+
|          Floor            |
+---------------------------+
| - floorId: int            |
| - smallSlots: Slot[]      |
| - mediumSlots: Slot[]     |
| - largeSlots: Slot[]      |
+---------------------------+

+---------------------------+
|           Slot            |
+---------------------------+
| - id: String              |
| - type: String            |
| - isAvailable: boolean    |
+---------------------------+
```

### Problems with the Naive Design

**1. God Class violation:** ParkingLot does everything — finding slots, creating tickets, calculating bills, showing status. One class knows too much.

**2. Hard-coded strings:** Using "SMALL", "MEDIUM", "LARGE" as strings invites typos and fragile comparisons.

**3. No gate concept:** The gate is just a string parameter. There is no way to model gate-specific distances to slots.

**4. No Ticket or Bill objects:** No structured way to pass vehicle information forward to billing.

**5. No slot abstraction:** Floor has separate arrays per slot type. Adding EV slots means modifying Floor — Open/Closed Principle violation.

**6. Concurrency nightmare:** parkVehicle() reads isAvailable, then sets it later. Two threads can both read true and assign the same slot to two vehicles.

**7. No pricing abstraction:** Billing is a giant if-else chain.

---

## 3. Design Improvement — Version 1: Introducing Abstraction

### Why Version 0 Failed

Every future change required modifying the central ParkingLot class. No separation of concerns.

### Improvements in Version 1

1. Abstract Slot class with SmallSlot, MediumSlot, LargeSlot subclasses
2. Separate EntryGate and ExitGate classes
3. Ticket and Bill as proper domain objects
4. Vehicle class

### Version 1 Class Diagram

```
     <<abstract>>
    +-----------+
    |   Slot    |
    +-----------+
    | - slotId  |
    | - type    |
    | - isAvail |
    +-----------+
    | +book()   |
    | +release()|
    | +getType()|
    +-----------+
         ^
   ______|________
  |      |        |
+-----++------++------+
|Small||Medium||Large |
|Slot ||Slot  ||Slot  |
+-----++------++------+


+--------------------+     +--------------------+
|    EntryGate       |     |    ExitGate        |
+--------------------+     +--------------------+
| - gateId           |     | - gateId           |
| - position         |     | - position         |
+--------------------+     +--------------------+
| + generateTicket() |     | + generateBill()   |
+--------------------+     +--------------------+


+--------------------+     +--------------------+
|      Ticket        |     |       Bill         |
+--------------------+     +--------------------+
| - ticketId         |     | - billId           |
| - vehicle          |     | - ticket           |
| - entryTime        |     | - exitTime         |
| - entryGateId      |     | - amount           |
| - assignedSlot     |     +--------------------+
+--------------------+


+--------------------+
|      Vehicle       |
+--------------------+
| - vehicleNumber    |
| - color            |
| - model            |
| - vehicleType      |
+--------------------+
```

### What Is Still Missing After Version 1

- Complex construction still falls on the client (Factory needed)
- EntryGate has no distance data to slots
- Pricing logic is still hardcoded
- Concurrency unresolved

---

## 4. Design Improvement — Version 2: Factory Pattern for Construction

### Why We Need a Factory

Without a factory, the client must manually wire up floors, slots, gates, and distance computations. This is error-prone and leaks construction logic into the client.

```java
// Without factory — messy client code
Floor f1 = new Floor(1);
f1.addSlot(new SmallSlot("S1-1"));
f1.addSlot(new MediumSlot("M1-1"));
// ... 50 more lines
ParkingLot lot = new ParkingLot();
lot.addFloor(f1);
// ... who computes distances? who wires the counters?
```

### Introducing ParkingLotFactory

```java
ParkingLotConfig config = new ParkingLotConfig();
config.setNumFloors(3);
config.setSmallSlotsPerFloor(10);
config.setMediumSlotsPerFloor(20);
config.setLargeSlotsPerFloor(5);
config.setEntryGatePositions(Arrays.asList(pos1, pos2));
config.setExitGatePositions(Arrays.asList(pos3));
config.setPricingStrategy(new HourlyPricing(20, 40, 80));

ParkingLot lot = ParkingLotFactory.createParkingLot(config);
```

### How the Factory Works Internally

```
ParkingLotFactory.createParkingLot(config):

  Step 1: Create all floors and slots
    for each floor (1..numFloors):
      create Floor(floorId)
      create SmallSlot x smallSlotsPerFloor, add to floor
      create MediumSlot x mediumSlotsPerFloor, add to floor
      create LargeSlot x largeSlotsPerFloor, add to floor
      add floor to parkingLot

  Step 2: Create entry gates with pre-sorted slot lists
    for each entryGatePosition:
      create EntryGate(gateId, position)
      distances = []
      for every Slot across all floors:
        d = computeDistance(gatePosition, slot.position)
        distances.add(new SlotWithDistance(slot, d))   <- Slot OBJECT, not id
      sort distances by d ascending                    <- ONE-TIME SORT
      create EntryCounter(sortedDistances)
      assign counter to gate
      add gate to parkingLot

  Step 3: Create exit gates
    for each exitGatePosition:
      create ExitGate, ExitCounter(pricingStrategy)
      add to parkingLot

  return parkingLot
```

The factory is the only place that has access to both gate positions and all slot positions at the same time — making it the natural and correct home for distance computation.

---

## 5. Design Improvement — Version 3: Strategy Pattern for Pricing

### The Problem with Hardcoded Billing

```java
// This is what we want to eliminate
if (slotType == SMALL)  amount = hours * 20;
else if (slotType == MEDIUM) amount = hours * 40;
else if (slotType == LARGE)  amount = hours * 80;
```

Adding a new slot type or a new pricing model (surge, flat rate, subscription) requires modifying this code — Open/Closed Principle violation.

### Introducing PricingStrategy

```
    <<interface>>
  +----------------+
  | PricingStrategy|
  +----------------+
  | + calculate(   |
  |   ticket,      |
  |   exitTime)    |
  |   : double     |
  +----------------+
          ^
   _______|________
  |               |
+---------------++----------------+
| HourlyPricing || FlatRatePricing|
+---------------++----------------+
| -smallRate    || -flatAmount    |
| -mediumRate   |+----------------+
| -largeRate    || +calculate()   |
+---------------++----------------+
| +calculate()  |
+---------------+
```

ExitCounter receives the strategy via constructor injection:

```java
class ExitCounter extends Counter {
    private final PricingStrategy pricingStrategy;

    public Bill generateBill(Ticket ticket, LocalDateTime exitTime) {
        ticket.getAssignedSlot().release();
        double amount = pricingStrategy.calculate(ticket, exitTime);
        return new Bill(generateBillId(), ticket, exitTime, amount);
    }
}
```

Adding surge pricing = add one new class implementing PricingStrategy. Zero modification to existing code.

---

## 6. Design Pattern Introduction: Full Pattern Mapping

### Pattern 1: Factory Method

```
Product         ->  ParkingLot
ConcreteProduct ->  ParkingLot (fully configured instance)
Creator         ->  ParkingLotFactory
Input           ->  ParkingLotConfig
```

### Pattern 2: Abstract Class for Slot (Template Method)

```
AbstractClass   ->  Slot
ConcreteClasses ->  SmallSlot, MediumSlot, LargeSlot
SharedBehavior  ->  book(), release(), isAvailable()
DifferentPart   ->  getType()
```

### Pattern 3: Strategy Pattern for Pricing

```
Strategy         ->  PricingStrategy (interface)
ConcreteStrategy ->  HourlyPricing, FlatRatePricing, SurgePricing
Context          ->  ExitCounter
```

### Pattern 4: Abstract Class for Counter

```
AbstractClass   ->  Counter
ConcreteClasses ->  EntryCounter, ExitCounter
SharedState     ->  counterId, position
DifferentOps    ->  generateTicket() vs generateBill()
```

---

## 7. Final Design — Version 4: Complete Architecture

### Complete Class Diagram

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

---

### Class Responsibilities

| Class | Single Responsibility |
|-------|-----------------------|
| ParkingLotFactory | Construct and wire the full object graph from config |
| ParkingLotConfig | Hold all input parameters for construction |
| ParkingLot | Top-level aggregate; open/closed state; access to floors and gates |
| Floor | Manage slots on one floor; report per-type availability |
| Slot (abstract) | Represent one space; atomic book and release |
| SmallSlot / MediumSlot / LargeSlot | Concrete type identity |
| SlotWithDistance | Value object pairing a Slot with its pre-computed distance from one specific gate |
| EntryGate | Physical entry point; delegate to EntryCounter |
| ExitGate | Physical exit point; delegate to ExitCounter |
| Counter (abstract) | Shared state (id, position) for any gate counter |
| EntryCounter | Find nearest slot; generate Ticket |
| ExitCounter | Release slot; apply pricing; generate Bill |
| PricingStrategy | Interface for all billing algorithms |
| HourlyPricing / FlatRatePricing | Concrete pricing calculations |
| Ticket | Immutable record of vehicle arrival and assigned slot |
| Bill | Immutable record of payment due on exit |
| Vehicle | Value object for vehicle identity |

---

### Interaction Flows

#### Flow 1: Vehicle Parks

```
Attendant at Entry Gate G2
  |
  v
entryGate2.getEntryCounter().generateTicket(vehicle, SlotType.MEDIUM, now)
  |
  +--> entryCounter.getNearestAvailableSlot(MEDIUM)
  |       |
  |       +--> scan sortedSlots (permanent sort, never changes)
  |       |       for each SlotWithDistance entry:
  |       |           if entry.slot.getType() == MEDIUM:
  |       |               if entry.slot.book()   <- atomic, returns true only once
  |       |                   return entry.slot  <- nearest, successfully booked
  |       |               // book() = false means another gate won the race
  |       |               // just move to next entry in the list
  |       +--> return null if no MEDIUM slots available
  |
  +--> new Ticket(ticketId, vehicle, now, "G2", slot)
  +--> return Ticket to attendant, print it
```

#### Flow 2: Vehicle Exits

```
Attendant at Exit Gate, scans ticket
  |
  v
exitGate.getExitCounter().generateBill(ticket, now)
  |
  +--> ticket.getAssignedSlot().release()
  |         -> isAvailable set to true on the shared Slot object
  |         -> ALL entry counters see this immediately (shared reference)
  |
  +--> pricingStrategy.calculate(ticket, now)
  |         -> duration = now - ticket.entryTime
  |         -> slotType = ticket.assignedSlot.getType()
  |         -> amount = duration.hours * rate[slotType]
  |
  +--> new Bill(billId, ticket, now, amount)
  +--> return Bill, print it, collect payment
```

#### Flow 3: Show Status

```
ParkingLot.showStatus()
  |
  +--> for each floor:
          floor.getAvailableCount(SMALL)    <- count slots where isAvailable = true
          floor.getAvailableCount(MEDIUM)
          floor.getAvailableCount(LARGE)
          print floor summary
```

---

## 8. getNearestSlot — DSA Deep Dive

This is where DSA meets LLD. The getNearestSlot method is one of the most interesting design and algorithmic challenges in this problem.

---

### First Question: Does EntryCounter Have What It Needs?

Before writing any code, ask: if I were this object, would I have everything needed to execute this method?

getNearestAvailableSlot needs:
1. The physical distance from this gate to every slot
2. A direct reference to each Slot object to call isAvailable() and book()
3. The slot type filter (passed as parameter, fine)

A common early mistake is storing `Map<String, Integer>` — slotId mapped to distance. When you find "M-2-4" is the nearest, you have a string. You cannot call `slot.isAvailable()` on a string. You cannot call `slot.book()` on a string.

The Slot object reference must be stored directly. This is why we use `List<SlotWithDistance>` where each entry holds the actual Slot object plus its pre-computed distance.

---

### Why Each EntryCounter Has Its Own Sorted List

Distances are physical. They are a property of where the gate sits in the building relative to each slot. Gate G1 on Floor 1 has completely different distances to every slot than Gate G2 on Floor 2.

```
Gate G1 (Floor 1, x=0, y=0):
  sortedSlots -> [M-1-3(dist=5), S-1-1(dist=3), M-1-5(dist=8), M-2-4(dist=15), ...]

Gate G2 (Floor 2, x=10, y=0):
  sortedSlots -> [M-2-4(dist=3), S-2-2(dist=4), M-2-7(dist=6), M-1-3(dist=18), ...]

Gate G3 (Floor 3, x=5, y=5):
  sortedSlots -> [S-3-5(dist=1), M-3-1(dist=2), M-2-4(dist=9), M-1-3(dist=22), ...]
```

The same slot M-2-4 appears in all three lists but at different distances and at different positions in the sort order. Each gate has its own view of nearest.

The factory computes this at startup for each gate:

```
for each EntryGate G:
    distances = []
    for each Floor F:
        for each Slot S on F:
            d = |G.x - S.x| + |G.y - S.y| + |G.floor - S.floor| * FLOOR_PENALTY
            distances.add(new SlotWithDistance(S, d))
    sort distances by d ascending    <- O(S log S), done ONCE per gate
    G.entryCounter.sortedSlots = distances
```

If you have 3 gates and 500 slots, the factory does 1500 distance computations and 3 sorts at startup. This cost is paid once and never again.

---

### Why the Sort Is Permanent

Slot availability changes at runtime. Slot distances do not.

M-2-4 is always 3 units from Gate G2 whether it is occupied or empty. The physical location of a slot does not change when a vehicle parks in it. The sort order is fixed forever after factory initialization.

At runtime, the only thing that changes is `slot.isAvailable()` — a property on the Slot object itself, not on the sorted list. The list never needs to be touched.

```
Runtime (vehicle arrives at G2 wanting MEDIUM):

sortedSlots = [M-2-4(dist=3), M-2-7(dist=6), M-1-3(dist=18), ...]
                    |
               book() -> false  (already taken by another gate)
                              |
                         book() -> true  (nearest available, assigned)

List order: never changed. We just stepped over one entry.
```

---

### Approach Comparison: Sorted List vs Priority Queue

A common alternative design uses a `PriorityQueue<Slot>` per gate per slot type. Here is a careful comparison.

#### The Priority Queue Approach

```
Gate G1, MEDIUM slots:
  PriorityQueue -> [M-1-3(dist=5), M-1-5(dist=8), M-2-4(dist=15)]  (min-heap)
```

Finding nearest: poll() the top, check if available. If not, poll() the next.

The critical bug: once you poll() a slot out of the heap, it is gone. When that slot is later released (vehicle exits), you must add() it back into the heap. Re-insertion costs O(log S).

More seriously: ExitCounter would need to know about all entry counters' priority queues for the released slot's type, and add the slot back into each one. That is tight coupling between ExitCounter and EntryCounter — a design smell.

If you use peek() instead of poll() to avoid destruction, you cannot skip to the next element when the top is unavailable.

#### Our Sorted List Approach

```
Gate G1: sortedSlots = [SlotWithDistance(M-1-3, 5), SlotWithDistance(M-1-5, 8), ...]
```

Finding nearest: scan linearly, call slot.book() on entries matching the requested type. The slot stays in the list forever. Release is simply `slot.release()` which sets isAvailable to true on the shared object. No list modification needed.

#### Head to Head

| Factor | Sorted List | Priority Queue |
|--------|-------------|----------------|
| Find nearest (best case, first slot free) | O(1) | O(log S) heap pop |
| Find nearest (k slots booked before finding one) | O(k) scan | O(k log S) pops |
| Release slot | O(1) flip boolean | O(log S) re-insert AND cross-counter coupling |
| Correctness on release | Automatic | Broken if you forget re-insert |
| Cross-counter coordination on book | Automatic via shared ref | Requires signaling |
| Implementation complexity | Simple | Error-prone |
| Space per gate | O(S) | O(S) |

Verdict: The Sorted List is strictly better. It is simpler, release is O(1) with no coupling, and correctness is guaranteed by the shared reference design. The Priority Queue creates a correctness trap on the release path with no performance advantage.

---

### Final Implementation of getNearestAvailableSlot

```java
// Value object — stored in EntryCounter's sorted list
public final class SlotWithDistance {
    public final Slot slot;
    public final int distance;

    public SlotWithDistance(Slot slot, int distance) {
        this.slot = slot;
        this.distance = distance;
    }
}

// Inside EntryCounter
public class EntryCounter extends Counter {

    // Pre-sorted at factory time by distance ascending.
    // Contains ALL slots across all floors and all types.
    // This list NEVER changes after initialization.
    private final List<SlotWithDistance> sortedSlots;

    public Slot getNearestAvailableSlot(SlotType type) {
        for (SlotWithDistance entry : sortedSlots) {
            if (entry.slot.getType() == type) {
                if (entry.slot.book()) {    // atomic check-and-set
                    return entry.slot;      // we won the race for this slot
                }
                // book() returned false: another counter booked it first
                // continue to next entry in the sorted list
            }
        }
        return null; // no slots of this type are available
    }

    public Ticket generateTicket(Vehicle vehicle, SlotType slotType,
                                  LocalDateTime entryTime) {
        Slot slot = getNearestAvailableSlot(slotType);
        if (slot == null) {
            throw new ParkingLotFullException(
                "No available " + slotType + " slots");
        }
        return new Ticket(generateTicketId(), vehicle,
                          entryTime, this.counterId, slot);
    }
}
```

---

### How Cross-Counter Coordination Happens Automatically

All entry counters hold references to the same Slot objects in memory. This is the key insight.

```
Gate G1's sortedSlots  ->  [..., SlotWithDistance(slot = M-2-4, dist=15), ...]
Gate G2's sortedSlots  ->  [..., SlotWithDistance(slot = M-2-4, dist=3),  ...]
Gate G3's sortedSlots  ->  [..., SlotWithDistance(slot = M-2-4, dist=9),  ...]
                                                        ^
                                            SAME Java object in memory
```

When Gate G2 calls `M-2-4.book()` and it returns true, the isAvailable flag is flipped on the shared object. Gate G1 and G3 then reach M-2-4 in their own scans, call `book()`, and get false back — because they are calling the method on the same object.

No message passing. No cache invalidation. No signals between counters. The shared reference is the coordination mechanism.

The same works in reverse for release: `slot.release()` sets isAvailable to true on the shared object, and all counters immediately see it as available.

---

### Time and Space Complexity Summary

| Operation | Complexity | Notes |
|-----------|-----------|-------|
| Factory: distance computation | O(G x S) | G = gates, S = total slots |
| Factory: sort per gate | O(S log S) per gate | One-time at startup |
| getNearestAvailableSlot (best case) | O(1) | First matching slot is free |
| getNearestAvailableSlot (k slots booked) | O(k) | Scan past k unavailable |
| getNearestAvailableSlot (lot full for type) | O(S) | Full scan, return null |
| slot.book() | O(1) | AtomicBoolean compareAndSet |
| slot.release() | O(1) | Set boolean; no list changes |
| Space per gate | O(S) | One SlotWithDistance per slot |
| Total space | O(G x S) | Each gate has its own list |

---

## 9. Concurrency Design

### The Race Condition

Two vehicles arrive at Gates G1 and G2 simultaneously. Both counters scan their lists. Both find M-2-4 as nearest available medium slot. Both see isAvailable = true. Without proper synchronization, both book the same slot.

### Wrong: Coarse Lock on the Counter

```java
public synchronized Slot getNearestAvailableSlot(SlotType type) { ... }
```

This serializes ALL vehicle entries across the entire parking lot. Gates processing entirely different slots still block each other. Very poor concurrency.

### Correct: Atomic Slot Booking

Lock only at the individual slot level. The check-and-set must be a single atomic operation.

```java
public class Slot {
    private final AtomicBoolean isAvailable = new AtomicBoolean(true);

    // Returns true ONLY for the one thread that flips true -> false
    // All other concurrent threads get false
    public boolean book() {
        return isAvailable.compareAndSet(true, false);
    }

    // Sets true; AtomicBoolean guarantees visibility across all threads
    public void release() {
        isAvailable.set(true);
    }

    public boolean isAvailable() {
        return isAvailable.get();
    }
}
```

### Why This Works Perfectly

```
Thread A (Gate G1): reaches M-2-4, calls book()
Thread B (Gate G2): reaches M-2-4, calls book()

compareAndSet is a hardware-level atomic instruction (CAS).
Only one thread can flip true -> false. The other sees the state is already false.

Thread A wins -> book() returns true -> A gets the slot
Thread B loses -> book() returns false -> B moves to next entry in its sorted list

No double booking. No synchronized blocks on the counter itself.
No blocking between gates processing different slots.
```

Fine-grained locking means two gates can concurrently assign different slots with zero contention. Contention only occurs when two gates compete for the exact same slot — and even then, the loser simply moves on to the next nearest.

---

## 10. Extensibility Analysis

### Adding a New Slot Type (EV Charging Slot)

| What Changes | What Does NOT Change |
|-------------|----------------------|
| Add EVSlot extends Slot | ParkingLot, Floor, EntryCounter |
| Add SlotType.EV to enum | ExitCounter, Ticket, Bill |
| Add EV rate to HourlyPricing | PricingStrategy interface |
| Update ParkingLotConfig | getNearestAvailableSlot logic |
| Update factory to create EV slots | Concurrency mechanism |

Impact: Minimal. Only a new subclass, one enum value, one config field, and a factory line.

---

### Adding a New Pricing Model (Surge Pricing)

```java
public class SurgePricing implements PricingStrategy {
    private final PricingStrategy base;
    private final double multiplier;

    @Override
    public double calculate(Ticket ticket, LocalDateTime exitTime) {
        return base.calculate(ticket, exitTime) * multiplier;
    }
}
```

Inject via config. Zero changes to any existing class.

---

### Adding Online Pre-booking

```java
// New classes
class Reservation { vehicleNumber, slotType, reservedFrom, reservedUntil, assignedSlot }
class ReservationService { Map<String, Reservation> activeReservations }

// Small change to EntryCounter.generateTicket()
Reservation res = reservationService.find(vehicle.getVehicleNumber());
Slot slot = (res != null && res.isValid(time))
    ? res.getReservedSlot()
    : getNearestAvailableSlot(type);
```

Impact: Two new classes. One method modification.

---

## 11. SOLID Principle Analysis

### S — Single Responsibility Principle

| Class | Its One Reason to Change |
|-------|--------------------------|
| ParkingLotFactory | Construction logic changes |
| EntryCounter | Ticket generation or slot-finding changes |
| ExitCounter | Bill generation process changes |
| HourlyPricing | Hourly rate formula changes |
| Ticket | Fields captured at entry change |
| SlotWithDistance | How slot-gate pairing is represented changes |

### O — Open/Closed Principle

- New slot type: extend Slot, no modification to existing classes
- New pricing model: implement PricingStrategy, ExitCounter untouched
- New gate type: extend Counter, ParkingLot untouched

### L — Liskov Substitution Principle

Any Slot subtype substitutes for Slot. getNearestAvailableSlot works correctly with SmallSlot, MediumSlot, LargeSlot, or any future subtype. Any PricingStrategy implementation substitutes for another in ExitCounter.

### I — Interface Segregation Principle

PricingStrategy is a single-method interface. Implementors are not forced to implement unrelated methods.

### D — Dependency Inversion Principle

- ExitCounter depends on PricingStrategy (abstraction), not HourlyPricing (concrete)
- EntryCounter depends on Slot (abstraction), not MediumSlot (concrete)
- All dependencies are injected by the factory; high-level modules never call new on their dependencies

---

## 12. Mental Model / Interview Thinking

### Step 1: Clarify Before Designing

| Question | Why It Matters |
|----------|---------------|
| Is pricing by vehicle type or slot type? | Core billing model |
| Are gates on specific floors or all ground floor? | Affects distance formula |
| Is nearest by physical distance or slot id? | Core algorithm decision |
| Do we need concurrency handling? | Determines locking strategy |
| Can a vehicle park in a larger slot than needed? | Simplifies slot assignment |

### Step 2: Identify Nouns as Candidate Classes

Underline all nouns: Parking lot, Floor, Slot, Small slot, Medium slot, Large slot, Entry gate, Exit gate, Ticket, Bill, Vehicle, Counter, Distance.

### Step 3: Identify Verbs as Methods

Generate ticket, generate bill, find nearest slot, book slot, release slot, show status, compute distance.

Assign each verb to the class most responsible for it.

### Step 4: Audit Each Method

For every important method, ask: does this object have everything it needs?

- EntryCounter.getNearestAvailableSlot() — needs sorted list with Slot references, not just ids
- ExitCounter.generateBill() — needs ticket (parameter) and pricing strategy (injected)
- Slot.book() — needs only its own AtomicBoolean state

### Step 5: Spot Design Smells

| Smell | Solution |
|-------|----------|
| Giant if-else for pricing | Strategy Pattern |
| God class doing everything | Split responsibilities |
| Adding slot type breaks five classes | Abstract Slot + Open/Closed |
| Client code full of new keywords | Factory Pattern |
| Same slot booked twice | AtomicBoolean on Slot |
| Re-sorting on every vehicle arrival | Pre-sort once at factory time |

### Step 6: Narrate Your Thinking in the Interview

"I will start with core domain objects: Slot, Floor, ParkingLot. Creating the lot with floors, gates, and distance data is complex, so I will introduce a Factory that takes a config object and handles all construction.

The key insight for getNearestSlot is that distances are physical and permanent — I will pre-sort once at startup per gate and just scan at runtime. Each entry counter gets its own sorted list because distances are gate-specific. All counters share the same Slot objects in memory, so booking a slot in one counter automatically makes it unavailable to all others.

For pricing I see clear variation, so I will use the Strategy pattern to keep ExitCounter clean. For concurrency I will use AtomicBoolean compareAndSet on the Slot level — no coarse locks on the counter."

---

## 13. Interview Questions and Solutions

### Q1. Why use ParkingLotFactory instead of a constructor?

A constructor should only initialize state. Computing distances, sorting lists, and wiring object graphs is business logic — putting it in a constructor violates SRP. A factory also allows swapping construction strategies: a DBParkingLotFactory loads config from a database, a TestParkingLotFactory builds a minimal lot for unit tests. Neither requires changing ParkingLot itself.

---

### Q2. Does EntryCounter have all the information it needs to find the nearest slot?

It needs two things: distance from this gate to every slot, and a direct reference to each Slot object to call isAvailable() and book(). Storing only Map<String, Integer> (slotId to distance) is insufficient — you have a string but cannot call methods on it. The correct design is List<SlotWithDistance> where each entry contains the actual Slot reference and its pre-computed distance. The factory injects this at construction time since it is the only place that knows both gate positions and slot positions simultaneously.

---

### Q3. Why is the sorted list computed once and never re-sorted?

Distances are physical properties. The distance between a gate and a slot depends on their physical locations in the building, which never change. A slot being occupied does not move it. Only isAvailable changes at runtime, and that is a property on the Slot object itself, not on the list. Pre-sorting gives a permanent ordering that stays valid forever, making every runtime lookup a simple linear scan with no re-sort cost.

---

### Q4. How do multiple entry counters avoid assigning the same slot to two vehicles?

All entry counters hold references to the same Slot objects in memory. When Gate G2 calls M-2-4.book() and it returns true, isAvailable is flipped to false on the shared object. When Gate G1 reaches M-2-4 in its own scan and calls book(), it reads the same false and moves on. The shared reference is the coordination mechanism. The only additional requirement is that book() is atomic using AtomicBoolean.compareAndSet so two threads cannot both read true and both believe they won.

---

### Q5. Why is the Sorted List better than a Priority Queue?

A Priority Queue requires poll() to skip unavailable slots, which permanently removes them from the heap. When a slot is released, you must add() it back (O(log S)) and ExitCounter would need to reach into every entry counter's queues — tight coupling. If you use peek() instead, you cannot skip to the next element without polling. The sorted list avoids all of this: slots are never removed, release is O(1) (just set a boolean), and no cross-object coordination is needed. The sorted list is simpler, more correct by default, and faster on the release path.

---

### Q6. How does the distance formula handle gates on different floors?

```
distance = |gate.x - slot.x| + |gate.y - slot.y| + |gate.floor - slot.floor| * FLOOR_PENALTY
```

FLOOR_PENALTY is a constant representing the cost of traveling between floors via ramp or elevator, expressed in the same units as horizontal distance. This is computed once per gate-slot pair at factory time and never again.

---

### Q7. How would you add surge pricing without changing any existing class?

```java
public class SurgePricing implements PricingStrategy {
    private final PricingStrategy base;
    private final double multiplier;

    @Override
    public double calculate(Ticket ticket, LocalDateTime exitTime) {
        return base.calculate(ticket, exitTime) * multiplier;
    }
}
```

Inject new SurgePricing(new HourlyPricing(...), 1.5) into ExitCounter via the factory config. Zero changes to ExitCounter, Bill, Ticket, or any other class.

---

### Q8. What happens when the parking lot is full for a given slot type?

getNearestAvailableSlot() scans the entire sorted list and finds no slot where book() returns true. It returns null. generateTicket() checks for null and throws ParkingLotFullException. The attendant's dashboard (driven by showStatus()) would already show zero available slots of that type before the vehicle commits to entering.

---

### Q9. Walk through the full lifecycle of a vehicle from entry to exit.

Entry: Car KA01CD5678 arrives at Gate G2. Attendant inputs vehicle details, selects MEDIUM. entryGate2.getEntryCounter().generateTicket(vehicle, MEDIUM, now) is called. EntryCounter scans its pre-sorted list. Finds M-2-4, calls M-2-4.book() — AtomicBoolean flips false, returns true. Ticket T001 is created with vehicle, now, G2, and slot M-2-4. Printed and given to driver.

Parking: Vehicle parks in M-2-4. M-2-4.isAvailable = false. All other counters see this immediately via the shared object reference.

Exit: Driver arrives at Exit Gate, presents Ticket T001. exitCounter.generateBill(T001, now) is called. T001.getAssignedSlot().release() — M-2-4.isAvailable = true. All counters can now assign this slot again. HourlyPricing computes: 3.5 hours × 40 (MEDIUM rate) = 140. Bill B001 created. Printed. Driver pays and exits.

---

### Q10. How would you support pre-booking?

Add a Reservation class: vehicleNumber, slotType, reservedFrom, reservedUntil, assignedSlot. Add a ReservationService holding a Map<String, Reservation>. Inject ReservationService into EntryCounter at factory time. In generateTicket(), check for an active reservation first: if one exists and is valid, book the reserved slot directly; otherwise fall back to getNearestAvailableSlot(). Add a background job that releases slots for expired reservations where the vehicle never arrived. The core design — getNearestAvailableSlot, Slot.book(), ExitCounter.generateBill() — all unchanged.

---

## 14. Complete Implementation Code

### Folder Structure

```
parking-lot/
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── parkinglot/
│                   ├── Main.java
│                   │
│                   ├── enums/
│                   │   ├── SlotType.java
│                   │   └── VehicleType.java
│                   │
│                   ├── models/
│                   │   ├── GatePosition.java
│                   │   ├── SlotPosition.java
│                   │   ├── Vehicle.java
│                   │   ├── Ticket.java
│                   │   └── Bill.java
│                   │
│                   ├── slot/
│                   │   ├── Slot.java
│                   │   ├── SmallSlot.java
│                   │   ├── MediumSlot.java
│                   │   ├── LargeSlot.java
│                   │   └── SlotWithDistance.java
│                   │
│                   ├── floor/
│                   │   └── Floor.java
│                   │
│                   ├── counter/
│                   │   ├── Counter.java
│                   │   ├── EntryCounter.java
│                   │   └── ExitCounter.java
│                   │
│                   ├── gate/
│                   │   ├── EntryGate.java
│                   │   └── ExitGate.java
│                   │
│                   ├── pricing/
│                   │   ├── PricingStrategy.java
│                   │   ├── HourlyPricing.java
│                   │   └── FlatRatePricing.java
│                   │
│                   ├── factory/
│                   │   ├── ParkingLotConfig.java
│                   │   └── ParkingLotFactory.java
│                   │
│                   ├── lot/
│                   │   └── ParkingLot.java
│                   │
│                   └── exception/
│                       └── ParkingLotFullException.java
```

---

### enums/SlotType.java

```java
package com.parkinglot.enums;

public enum SlotType {
    SMALL,
    MEDIUM,
    LARGE
}
```

---

### enums/VehicleType.java

```java
package com.parkinglot.enums;

public enum VehicleType {
    TWO_WHEELER,
    FOUR_WHEELER,
    BUS
}
```

---

### models/GatePosition.java

```java
package com.parkinglot.models;

/**
 * Represents the physical coordinates of a gate in the parking lot building.
 * floor is 1-indexed. x and y are horizontal coordinates in arbitrary units.
 */
public class GatePosition {

    private final int floor;
    private final int x;
    private final int y;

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
        return "GatePosition{floor=" + floor + ", x=" + x + ", y=" + y + "}";
    }
}
```

---

### models/SlotPosition.java

```java
package com.parkinglot.models;

/**
 * Represents the physical coordinates of a parking slot in the building.
 */
public class SlotPosition {

    private final int floor;
    private final int x;
    private final int y;

    public SlotPosition(int floor, int x, int y) {
        this.floor = floor;
        this.x = x;
        this.y = y;
    }

    public int getFloor() { return floor; }
    public int getX()     { return x; }
    public int getY()     { return y; }

    @Override
    public String toString() {
        return "SlotPosition{floor=" + floor + ", x=" + x + ", y=" + y + "}";
    }
}
```

---

### models/Vehicle.java

```java
package com.parkinglot.models;

import com.parkinglot.enums.VehicleType;

/**
 * Value object representing a vehicle entering the parking lot.
 * Immutable after creation.
 */
public class Vehicle {

    private final String vehicleNumber;
    private final String color;
    private final String model;
    private final VehicleType vehicleType;

    public Vehicle(String vehicleNumber, String color,
                   String model, VehicleType vehicleType) {
        this.vehicleNumber = vehicleNumber;
        this.color         = color;
        this.model         = model;
        this.vehicleType   = vehicleType;
    }

    public String      getVehicleNumber() { return vehicleNumber; }
    public String      getColor()         { return color; }
    public String      getModel()         { return model; }
    public VehicleType getVehicleType()   { return vehicleType; }

    @Override
    public String toString() {
        return vehicleNumber + " (" + model + ", " + color + ")";
    }
}
```

---

### models/Ticket.java

```java
package com.parkinglot.models;

import com.parkinglot.slot.Slot;
import java.time.LocalDateTime;

/**
 * Immutable record created at entry.
 * Carries everything needed by ExitCounter to generate a Bill.
 */
public class Ticket {

    private final String        ticketId;
    private final Vehicle       vehicle;
    private final LocalDateTime entryTime;
    private final String        entryGateId;
    private final Slot          assignedSlot;

    public Ticket(String ticketId, Vehicle vehicle,
                  LocalDateTime entryTime, String entryGateId,
                  Slot assignedSlot) {
        this.ticketId     = ticketId;
        this.vehicle      = vehicle;
        this.entryTime    = entryTime;
        this.entryGateId  = entryGateId;
        this.assignedSlot = assignedSlot;
    }

    public String        getTicketId()     { return ticketId; }
    public Vehicle       getVehicle()      { return vehicle; }
    public LocalDateTime getEntryTime()    { return entryTime; }
    public String        getEntryGateId()  { return entryGateId; }
    public Slot          getAssignedSlot() { return assignedSlot; }

    @Override
    public String toString() {
        return "Ticket{id=" + ticketId
                + ", vehicle=" + vehicle
                + ", slot="    + assignedSlot.getSlotId()
                + ", entry="   + entryTime + "}";
    }
}
```

---

### models/Bill.java

```java
package com.parkinglot.models;

import java.time.LocalDateTime;

/**
 * Immutable record created at exit.
 * Contains the final amount due based on duration and slot type.
 */
public class Bill {

    private final String        billId;
    private final Ticket        ticket;
    private final LocalDateTime exitTime;
    private final double        amount;

    public Bill(String billId, Ticket ticket,
                LocalDateTime exitTime, double amount) {
        this.billId   = billId;
        this.ticket   = ticket;
        this.exitTime = exitTime;
        this.amount   = amount;
    }

    public String        getBillId()  { return billId; }
    public Ticket        getTicket()  { return ticket; }
    public LocalDateTime getExitTime(){ return exitTime; }
    public double        getAmount()  { return amount; }

    @Override
    public String toString() {
        return "Bill{id=" + billId
                + ", vehicle=" + ticket.getVehicle().getVehicleNumber()
                + ", amount=₹" + amount
                + ", exit="    + exitTime + "}";
    }
}
```

---

### slot/Slot.java

```java
package com.parkinglot.slot;

import com.parkinglot.enums.SlotType;
import com.parkinglot.models.SlotPosition;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Abstract base for all parking slot types.
 *
 * Key design decisions:
 *   - isAvailable is an AtomicBoolean so book() is a single atomic CAS operation.
 *     This prevents two EntryCounters from double-booking the same slot.
 *   - All EntryCounters hold references to the SAME Slot objects in memory.
 *     When one counter books a slot, all other counters see isAvailable=false
 *     immediately — no messaging or signaling needed.
 */
public abstract class Slot {

    private final String        slotId;
    private final SlotPosition  position;
    // AtomicBoolean guarantees thread-safe check-and-set without synchronized blocks
    private final AtomicBoolean isAvailable = new AtomicBoolean(true);

    protected Slot(String slotId, SlotPosition position) {
        this.slotId   = slotId;
        this.position = position;
    }

    /**
     * Attempts to book this slot atomically.
     *
     * Returns true  if this thread successfully flipped isAvailable true -> false.
     * Returns false if the slot was already booked (another thread won the race).
     *
     * The caller (EntryCounter) simply moves to the next slot in its sorted list
     * when this returns false.
     */
    public boolean book() {
        return isAvailable.compareAndSet(true, false);
    }

    /**
     * Releases the slot when the vehicle exits.
     * Sets isAvailable to true on the shared object, immediately visible
     * to all EntryCounters across all gates.
     */
    public void release() {
        isAvailable.set(true);
    }

    public boolean isAvailable() {
        return isAvailable.get();
    }

    public String       getSlotId()  { return slotId; }
    public SlotPosition getPosition(){ return position; }

    /** Concrete subclasses define their type identity. */
    public abstract SlotType getType();

    @Override
    public String toString() {
        return getType() + "-" + slotId + "[" + (isAvailable() ? "FREE" : "BOOKED") + "]";
    }
}
```

---

### slot/SmallSlot.java

```java
package com.parkinglot.slot;

import com.parkinglot.enums.SlotType;
import com.parkinglot.models.SlotPosition;

/** Slot for two-wheelers. */
public class SmallSlot extends Slot {

    public SmallSlot(String slotId, SlotPosition position) {
        super(slotId, position);
    }

    @Override
    public SlotType getType() {
        return SlotType.SMALL;
    }
}
```

---

### slot/MediumSlot.java

```java
package com.parkinglot.slot;

import com.parkinglot.enums.SlotType;
import com.parkinglot.models.SlotPosition;

/** Slot for cars. */
public class MediumSlot extends Slot {

    public MediumSlot(String slotId, SlotPosition position) {
        super(slotId, position);
    }

    @Override
    public SlotType getType() {
        return SlotType.MEDIUM;
    }
}
```

---

### slot/LargeSlot.java

```java
package com.parkinglot.slot;

import com.parkinglot.enums.SlotType;
import com.parkinglot.models.SlotPosition;

/** Slot for buses. */
public class LargeSlot extends Slot {

    public LargeSlot(String slotId, SlotPosition position) {
        super(slotId, position);
    }

    @Override
    public SlotType getType() {
        return SlotType.LARGE;
    }
}
```

---

### slot/SlotWithDistance.java

```java
package com.parkinglot.slot;

/**
 * Value object pairing a Slot with its pre-computed distance
 * from one specific entry gate.
 *
 * Why store Slot directly (not slotId)?
 *   EntryCounter needs to call slot.isAvailable() and slot.book().
 *   Storing only a String id would require a lookup — and there is no
 *   reason to pay that cost when the reference itself can be stored.
 *
 * One SlotWithDistance list exists per EntryCounter.
 * The distances in each list are specific to that gate's physical position.
 * The Slot objects themselves are SHARED across all lists.
 */
public final class SlotWithDistance {

    public final Slot slot;
    public final int  distance;

    public SlotWithDistance(Slot slot, int distance) {
        this.slot     = slot;
        this.distance = distance;
    }

    @Override
    public String toString() {
        return slot.getSlotId() + "(dist=" + distance + ")";
    }
}
```

---

### floor/Floor.java

```java
package com.parkinglot.floor;

import com.parkinglot.enums.SlotType;
import com.parkinglot.slot.Slot;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents one physical floor in the parking lot.
 * Owns and manages the slots on that floor.
 * Responsibility: slot storage and availability reporting per floor.
 */
public class Floor {

    private final int        floorId;
    private final List<Slot> slots;

    public Floor(int floorId) {
        this.floorId = floorId;
        this.slots   = new ArrayList<>();
    }

    public void addSlot(Slot slot) {
        slots.add(slot);
    }

    public List<Slot> getSlots() {
        return slots;
    }

    public int getFloorId() {
        return floorId;
    }

    /**
     * Counts available slots of a given type on this floor.
     * Called by ParkingLot.showStatus().
     */
    public long getAvailableCount(SlotType type) {
        return slots.stream()
                .filter(s -> s.getType() == type && s.isAvailable())
                .count();
    }

    public void showStatus() {
        System.out.println("  Floor " + floorId + ":");
        for (SlotType type : SlotType.values()) {
            System.out.println("    " + type + " available: " + getAvailableCount(type));
        }
    }
}
```

---

### counter/Counter.java

```java
package com.parkinglot.counter;

import com.parkinglot.models.GatePosition;

/**
 * Abstract base for EntryCounter and ExitCounter.
 *
 * Both counters are physical desks at a gate. They share:
 *   - a unique id
 *   - the physical position they sit at
 *
 * Their operations are completely different:
 *   EntryCounter -> find nearest slot, generate Ticket
 *   ExitCounter  -> release slot, calculate price, generate Bill
 */
public abstract class Counter {

    protected final String      counterId;
    protected final GatePosition position;

    protected Counter(String counterId, GatePosition position) {
        this.counterId = counterId;
        this.position  = position;
    }

    public String      getCounterId() { return counterId; }
    public GatePosition getPosition() { return position; }
}
```

---

### counter/EntryCounter.java

```java
package com.parkinglot.counter;

import com.parkinglot.enums.SlotType;
import com.parkinglot.exception.ParkingLotFullException;
import com.parkinglot.models.GatePosition;
import com.parkinglot.models.Ticket;
import com.parkinglot.models.Vehicle;
import com.parkinglot.slot.Slot;
import com.parkinglot.slot.SlotWithDistance;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * The desk at an entry gate. Responsible for:
 *   1. Finding the nearest available slot of the requested type
 *   2. Booking that slot atomically
 *   3. Issuing a Ticket
 *
 * sortedSlots is injected by ParkingLotFactory at construction time.
 * It contains ALL slots across ALL floors, sorted by distance from THIS gate.
 * This list is PERMANENT — it is never modified after initialization.
 *
 * Why is the sort permanent?
 *   Distances are physical properties of the building. A slot being occupied
 *   does not change its location. Only slot.isAvailable() changes at runtime,
 *   and that lives on the Slot object itself, not on this list.
 *
 * Why no re-sort at runtime?
 *   The factory pays O(S log S) once per gate at startup.
 *   Every vehicle arrival is then just a O(k) linear scan where k is the
 *   number of already-booked slots before finding a free one.
 */
public class EntryCounter extends Counter {

    // Pre-sorted by distance ascending. Never modified after construction.
    // Each SlotWithDistance holds a DIRECT REFERENCE to the Slot object —
    // not a string id — so we can call slot.book() immediately.
    private final List<SlotWithDistance> sortedSlots;

    public EntryCounter(String counterId,
                        GatePosition position,
                        List<SlotWithDistance> sortedSlots) {
        super(counterId, position);
        this.sortedSlots = sortedSlots;
    }

    /**
     * Finds the nearest available slot of the requested type.
     *
     * Algorithm:
     *   Iterate the pre-sorted list (ascending distance).
     *   For each entry matching the requested type, call slot.book().
     *   book() is atomic (AtomicBoolean.compareAndSet).
     *   If book() returns true  -> we won the race, return this slot.
     *   If book() returns false -> another gate booked it first, try next.
     *
     * Cross-counter coordination:
     *   All EntryCounters point to the SAME Slot objects in memory.
     *   When one counter books a slot, the isAvailable flag on the shared
     *   object flips to false. All other counters then get book()=false
     *   automatically — no messaging or signaling needed.
     *
     * @return the nearest available Slot, or null if none exist for this type
     */
    public Slot getNearestAvailableSlot(SlotType type) {
        for (SlotWithDistance entry : sortedSlots) {
            if (entry.slot.getType() == type) {
                if (entry.slot.book()) {
                    // Atomic CAS succeeded — we own this slot
                    return entry.slot;
                }
                // book() returned false: another counter booked it between
                // our isAvailable check and our CAS. Move to next entry.
            }
        }
        return null; // No slot of this type is available
    }

    /**
     * Generates a parking ticket for an arriving vehicle.
     * Throws ParkingLotFullException if no slot of the requested type is free.
     */
    public Ticket generateTicket(Vehicle vehicle,
                                  SlotType slotType,
                                  LocalDateTime entryTime) {
        Slot slot = getNearestAvailableSlot(slotType);

        if (slot == null) {
            throw new ParkingLotFullException(
                    "No available " + slotType + " slots in the parking lot.");
        }

        String ticketId = "TKT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new Ticket(ticketId, vehicle, entryTime, this.counterId, slot);
    }
}
```

---

### counter/ExitCounter.java

```java
package com.parkinglot.counter;

import com.parkinglot.models.Bill;
import com.parkinglot.models.GatePosition;
import com.parkinglot.models.Ticket;
import com.parkinglot.pricing.PricingStrategy;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * The desk at an exit gate. Responsible for:
 *   1. Releasing the slot so other vehicles can use it
 *   2. Calculating the bill via the injected PricingStrategy
 *   3. Issuing a Bill
 *
 * pricingStrategy is injected at construction time (Dependency Inversion).
 * ExitCounter depends on the PricingStrategy abstraction, not any concrete
 * pricing class. Swapping HourlyPricing for SurgePricing requires zero
 * changes to this class.
 */
public class ExitCounter extends Counter {

    private final PricingStrategy pricingStrategy;

    public ExitCounter(String counterId,
                       GatePosition position,
                       PricingStrategy pricingStrategy) {
        super(counterId, position);
        this.pricingStrategy = pricingStrategy;
    }

    /**
     * Generates a bill for a departing vehicle.
     *
     * Steps:
     *   1. Release the slot — sets isAvailable=true on the shared Slot object.
     *      All EntryCounters immediately see this slot as bookable again.
     *   2. Delegate amount calculation to the injected PricingStrategy.
     *   3. Return the Bill.
     *
     * Note: slot release happens BEFORE billing so that even if billing
     * logic takes time, the slot is freed as early as possible.
     */
    public Bill generateBill(Ticket ticket, LocalDateTime exitTime) {
        // Release slot — shared object, visible to all counters immediately
        ticket.getAssignedSlot().release();

        // Delegate pricing — ExitCounter does not know or care about rates
        double amount = pricingStrategy.calculate(ticket, exitTime);

        String billId = "BILL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new Bill(billId, ticket, exitTime, amount);
    }
}
```

---

### gate/EntryGate.java

```java
package com.parkinglot.gate;

import com.parkinglot.counter.EntryCounter;
import com.parkinglot.models.GatePosition;

/**
 * Represents a physical entry gate in the parking lot.
 * Delegates all business logic to its EntryCounter.
 *
 * The gate is just a named entry point. The counter does the work.
 * This separation allows future gates to have multiple counters (lanes)
 * without changing the gate abstraction.
 */
public class EntryGate {

    private final String       gateId;
    private final GatePosition position;
    private final EntryCounter entryCounter;

    public EntryGate(String gateId,
                     GatePosition position,
                     EntryCounter entryCounter) {
        this.gateId       = gateId;
        this.position     = position;
        this.entryCounter = entryCounter;
    }

    public String       getGateId()      { return gateId; }
    public GatePosition getPosition()    { return position; }
    public EntryCounter getEntryCounter(){ return entryCounter; }

    @Override
    public String toString() {
        return "EntryGate{id=" + gateId + ", pos=" + position + "}";
    }
}
```

---

### gate/ExitGate.java

```java
package com.parkinglot.gate;

import com.parkinglot.counter.ExitCounter;
import com.parkinglot.models.GatePosition;

/**
 * Represents a physical exit gate in the parking lot.
 * Delegates all business logic to its ExitCounter.
 */
public class ExitGate {

    private final String      gateId;
    private final GatePosition position;
    private final ExitCounter exitCounter;

    public ExitGate(String gateId,
                    GatePosition position,
                    ExitCounter exitCounter) {
        this.gateId      = gateId;
        this.position    = position;
        this.exitCounter = exitCounter;
    }

    public String      getGateId()     { return gateId; }
    public GatePosition getPosition()  { return position; }
    public ExitCounter getExitCounter(){ return exitCounter; }

    @Override
    public String toString() {
        return "ExitGate{id=" + gateId + ", pos=" + position + "}";
    }
}
```

---

### pricing/PricingStrategy.java

```java
package com.parkinglot.pricing;

import com.parkinglot.models.Ticket;
import java.time.LocalDateTime;

/**
 * Strategy interface for bill calculation.
 *
 * Why a strategy?
 *   Pricing algorithms change independently of the exit process.
 *   HourlyPricing, FlatRatePricing, SurgePricing are all valid strategies.
 *   ExitCounter depends on this interface — adding a new pricing model
 *   requires zero changes to ExitCounter (Open/Closed Principle).
 */
public interface PricingStrategy {

    /**
     * Calculates the amount due for a parked vehicle.
     *
     * @param ticket   the entry ticket (contains slot type and entry time)
     * @param exitTime the time the vehicle is leaving
     * @return         the amount to charge in local currency units
     */
    double calculate(Ticket ticket, LocalDateTime exitTime);
}
```

---

### pricing/HourlyPricing.java

```java
package com.parkinglot.pricing;

import com.parkinglot.enums.SlotType;
import com.parkinglot.models.Ticket;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Charges per hour based on slot type.
 * Partial hours are rounded up to the next full hour.
 *
 * Pricing is by SLOT TYPE, not vehicle type.
 * A two-wheeler parked in a LARGE slot pays the LARGE rate.
 */
public class HourlyPricing implements PricingStrategy {

    private final double smallRate;   // per hour for SMALL slots
    private final double mediumRate;  // per hour for MEDIUM slots
    private final double largeRate;   // per hour for LARGE slots

    public HourlyPricing(double smallRate, double mediumRate, double largeRate) {
        this.smallRate  = smallRate;
        this.mediumRate = mediumRate;
        this.largeRate  = largeRate;
    }

    @Override
    public double calculate(Ticket ticket, LocalDateTime exitTime) {
        Duration duration = Duration.between(ticket.getEntryTime(), exitTime);
        // Round up to next full hour — minimum charge is 1 hour
        long hours = Math.max(1, (long) Math.ceil(duration.toMinutes() / 60.0));

        double rate = getRateForSlotType(ticket.getAssignedSlot().getType());
        return hours * rate;
    }

    private double getRateForSlotType(SlotType type) {
        switch (type) {
            case SMALL:  return smallRate;
            case MEDIUM: return mediumRate;
            case LARGE:  return largeRate;
            default: throw new IllegalArgumentException("Unknown slot type: " + type);
        }
    }
}
```

---

### pricing/FlatRatePricing.java

```java
package com.parkinglot.pricing;

import com.parkinglot.models.Ticket;
import java.time.LocalDateTime;

/**
 * Charges a fixed flat rate regardless of duration or slot type.
 * Useful for short-term lots, airport drop-off zones, etc.
 */
public class FlatRatePricing implements PricingStrategy {

    private final double flatAmount;

    public FlatRatePricing(double flatAmount) {
        this.flatAmount = flatAmount;
    }

    @Override
    public double calculate(Ticket ticket, LocalDateTime exitTime) {
        return flatAmount;
    }
}
```

---

### exception/ParkingLotFullException.java

```java
package com.parkinglot.exception;

/**
 * Thrown when no available slot of the requested type exists in the parking lot.
 * EntryCounter.generateTicket() throws this when getNearestAvailableSlot() returns null.
 */
public class ParkingLotFullException extends RuntimeException {

    public ParkingLotFullException(String message) {
        super(message);
    }
}
```

---

### factory/ParkingLotConfig.java

```java
package com.parkinglot.factory;

import com.parkinglot.models.GatePosition;
import com.parkinglot.pricing.PricingStrategy;

import java.util.List;

/**
 * All the input parameters needed to build a ParkingLot.
 * Passed to ParkingLotFactory.createParkingLot().
 *
 * Using a Config object (instead of a long constructor parameter list)
 * makes it easy to add new configuration options in future without
 * breaking existing call sites.
 */
public class ParkingLotConfig {

    private int                 numFloors;
    private int                 smallSlotsPerFloor;
    private int                 mediumSlotsPerFloor;
    private int                 largeSlotsPerFloor;
    private List<GatePosition>  entryGatePositions;
    private List<GatePosition>  exitGatePositions;
    private PricingStrategy     pricingStrategy;

    // Cost of traveling between floors, in the same units as x/y coordinates.
    // A higher value makes same-floor slots much more attractive than
    // equidistant slots on a different floor.
    private int floorTravelPenalty = 30;

    public int                getNumFloors()            { return numFloors; }
    public int                getSmallSlotsPerFloor()   { return smallSlotsPerFloor; }
    public int                getMediumSlotsPerFloor()  { return mediumSlotsPerFloor; }
    public int                getLargeSlotsPerFloor()   { return largeSlotsPerFloor; }
    public List<GatePosition> getEntryGatePositions()   { return entryGatePositions; }
    public List<GatePosition> getExitGatePositions()    { return exitGatePositions; }
    public PricingStrategy    getPricingStrategy()      { return pricingStrategy; }
    public int                getFloorTravelPenalty()   { return floorTravelPenalty; }

    public ParkingLotConfig setNumFloors(int n)                        { numFloors = n; return this; }
    public ParkingLotConfig setSmallSlotsPerFloor(int n)               { smallSlotsPerFloor = n; return this; }
    public ParkingLotConfig setMediumSlotsPerFloor(int n)              { mediumSlotsPerFloor = n; return this; }
    public ParkingLotConfig setLargeSlotsPerFloor(int n)               { largeSlotsPerFloor = n; return this; }
    public ParkingLotConfig setEntryGatePositions(List<GatePosition> l){ entryGatePositions = l; return this; }
    public ParkingLotConfig setExitGatePositions(List<GatePosition> l) { exitGatePositions = l; return this; }
    public ParkingLotConfig setPricingStrategy(PricingStrategy p)      { pricingStrategy = p; return this; }
    public ParkingLotConfig setFloorTravelPenalty(int p)               { floorTravelPenalty = p; return this; }
}
```

---

### factory/ParkingLotFactory.java

```java
package com.parkinglot.factory;

import com.parkinglot.counter.EntryCounter;
import com.parkinglot.counter.ExitCounter;
import com.parkinglot.floor.Floor;
import com.parkinglot.gate.EntryGate;
import com.parkinglot.gate.ExitGate;
import com.parkinglot.lot.ParkingLot;
import com.parkinglot.models.GatePosition;
import com.parkinglot.models.SlotPosition;
import com.parkinglot.slot.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Constructs and fully wires a ParkingLot from a ParkingLotConfig.
 *
 * This is the ONLY place in the system that:
 *   - Knows the physical positions of both gates AND slots simultaneously
 *   - Computes distances between gates and slots
 *   - Sorts those distances to produce each EntryCounter's sortedSlots list
 *
 * Key insight:
 *   The sort is done ONCE per gate here at startup — O(S log S) per gate.
 *   At runtime, EntryCounter just scans the pre-sorted list — O(k) per vehicle.
 *   This is possible because distances are physical constants that never change.
 *
 * Space: O(G x S) — each of G gates stores a sorted list of all S slots.
 * The Slot objects themselves are SHARED across all lists (not copied).
 */
public class ParkingLotFactory {

    public static ParkingLot createParkingLot(ParkingLotConfig config) {
        // Step 1: Build all floors and collect every slot in one flat list
        List<Floor> floors   = new ArrayList<>();
        List<Slot>  allSlots = new ArrayList<>();

        for (int f = 1; f <= config.getNumFloors(); f++) {
            Floor floor = new Floor(f);

            // Slots are laid out left-to-right on each floor starting at x=0
            int slotX = 0;

            for (int i = 0; i < config.getSmallSlotsPerFloor(); i++) {
                String      id  = "S-" + f + "-" + (i + 1);
                SlotPosition pos = new SlotPosition(f, slotX++, 0);
                SmallSlot   slot = new SmallSlot(id, pos);
                floor.addSlot(slot);
                allSlots.add(slot);
            }
            for (int i = 0; i < config.getMediumSlotsPerFloor(); i++) {
                String      id  = "M-" + f + "-" + (i + 1);
                SlotPosition pos = new SlotPosition(f, slotX++, 0);
                MediumSlot  slot = new MediumSlot(id, pos);
                floor.addSlot(slot);
                allSlots.add(slot);
            }
            for (int i = 0; i < config.getLargeSlotsPerFloor(); i++) {
                String      id  = "L-" + f + "-" + (i + 1);
                SlotPosition pos = new SlotPosition(f, slotX++, 0);
                LargeSlot   slot = new LargeSlot(id, pos);
                floor.addSlot(slot);
                allSlots.add(slot);
            }

            floors.add(floor);
        }

        // Step 2: Build entry gates — each gets its own sorted slot list
        List<EntryGate> entryGates = new ArrayList<>();
        int gateIndex = 1;

        for (GatePosition gatePos : config.getEntryGatePositions()) {
            String gateId    = "EG-" + gateIndex;
            String counterId = "EC-" + gateIndex;
            gateIndex++;

            // Compute distance from THIS gate to every slot
            List<SlotWithDistance> sortedSlots = buildSortedSlots(
                    gatePos, allSlots, config.getFloorTravelPenalty());

            EntryCounter counter  = new EntryCounter(counterId, gatePos, sortedSlots);
            EntryGate    gate     = new EntryGate(gateId, gatePos, counter);
            entryGates.add(gate);
        }

        // Step 3: Build exit gates
        List<ExitGate> exitGates = new ArrayList<>();
        int exitIndex = 1;

        for (GatePosition gatePos : config.getExitGatePositions()) {
            String gateId    = "XG-" + exitIndex;
            String counterId = "XC-" + exitIndex;
            exitIndex++;

            ExitCounter counter = new ExitCounter(
                    counterId, gatePos, config.getPricingStrategy());
            ExitGate    gate    = new ExitGate(gateId, gatePos, counter);
            exitGates.add(gate);
        }

        return new ParkingLot(floors, entryGates, exitGates);
    }

    /**
     * Computes the distance from a gate to every slot and returns a list
     * sorted by distance ascending.
     *
     * Distance formula (Manhattan + floor penalty):
     *   d = |gate.x - slot.x| + |gate.y - slot.y|
     *       + |gate.floor - slot.floor| * floorPenalty
     *
     * The floor penalty represents the extra cost of using a ramp or elevator.
     * A value of 30 means traveling one floor costs as much as
     * moving 30 units horizontally.
     *
     * This sort runs ONCE per gate at startup. The result is permanent
     * because physical distances never change.
     */
    private static List<SlotWithDistance> buildSortedSlots(
            GatePosition gatePos,
            List<Slot> allSlots,
            int floorPenalty) {

        List<SlotWithDistance> result = new ArrayList<>();

        for (Slot slot : allSlots) {
            SlotPosition sp = slot.getPosition();
            int distance = Math.abs(gatePos.getX()     - sp.getX())
                         + Math.abs(gatePos.getY()     - sp.getY())
                         + Math.abs(gatePos.getFloor() - sp.getFloor()) * floorPenalty;
            result.add(new SlotWithDistance(slot, distance));
        }

        // Sort ascending by distance — this order is permanent
        result.sort(Comparator.comparingInt(e -> e.distance));
        return result;
    }
}
```

---

### lot/ParkingLot.java

```java
package com.parkinglot.lot;

import com.parkinglot.enums.SlotType;
import com.parkinglot.floor.Floor;
import com.parkinglot.gate.EntryGate;
import com.parkinglot.gate.ExitGate;

import java.util.List;

/**
 * Top-level aggregate representing the entire parking lot.
 *
 * Responsibilities:
 *   - Hold the list of floors, entry gates, and exit gates
 *   - Track open/closed state
 *   - Provide the showStatus() dashboard view
 *
 * ParkingLot does NOT know about slot finding, ticket generation,
 * or billing — those belong to EntryCounter and ExitCounter.
 * ParkingLot is just the root of the object graph.
 */
public class ParkingLot {

    private final List<Floor>      floors;
    private final List<EntryGate>  entryGates;
    private final List<ExitGate>   exitGates;
    private boolean                isOpen;

    public ParkingLot(List<Floor> floors,
                      List<EntryGate> entryGates,
                      List<ExitGate> exitGates) {
        this.floors     = floors;
        this.entryGates = entryGates;
        this.exitGates  = exitGates;
        this.isOpen     = true;
    }

    public boolean        isOpen()       { return isOpen; }
    public void           open()         { isOpen = true; }
    public void           close()        { isOpen = false; }
    public List<Floor>    getFloors()    { return floors; }
    public List<EntryGate>getEntryGates(){ return entryGates; }
    public List<ExitGate> getExitGates() { return exitGates; }

    /**
     * Shows the current availability dashboard.
     * In a real system this would feed a UI; here it prints to stdout.
     */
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
```

---

### Main.java

```java
package com.parkinglot;

import com.parkinglot.enums.SlotType;
import com.parkinglot.enums.VehicleType;
import com.parkinglot.factory.ParkingLotConfig;
import com.parkinglot.factory.ParkingLotFactory;
import com.parkinglot.gate.EntryGate;
import com.parkinglot.gate.ExitGate;
import com.parkinglot.lot.ParkingLot;
import com.parkinglot.models.Bill;
import com.parkinglot.models.GatePosition;
import com.parkinglot.models.Ticket;
import com.parkinglot.models.Vehicle;
import com.parkinglot.pricing.HourlyPricing;

import java.time.LocalDateTime;
import java.util.Arrays;

/**
 * Demonstrates the full lifecycle of the parking lot system.
 *
 * Scenario:
 *   - 2 floors, 2 entry gates (on different floors), 1 exit gate
 *   - 3 small, 3 medium, 2 large slots per floor
 *   - Hourly pricing: SMALL=20, MEDIUM=40, LARGE=80
 *   - Two vehicles arrive at different gates simultaneously
 *   - One vehicle exits, bill is generated, slot is freed
 */
public class Main {

    public static void main(String[] args) {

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
        Vehicle car1 = new Vehicle("KA01CD5678", "RED", "Honda City", VehicleType.FOUR_WHEELER);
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
        Vehicle car2 = new Vehicle("MH02AB1234", "BLUE", "Maruti Swift", VehicleType.FOUR_WHEELER);
        LocalDateTime entry2 = LocalDateTime.of(2024, 6, 15, 10, 5);

        Ticket ticket2 = gate2.getEntryCounter().generateTicket(car2, SlotType.MEDIUM, entry2);
        System.out.println("\n--- Vehicle 2 Parked ---");
        System.out.println(ticket2);

        // ----------------------------------------------------------------
        // 5. Vehicle 3 arrives at Gate 1, wants SMALL slot (two-wheeler)
        // ----------------------------------------------------------------
        Vehicle bike = new Vehicle("KA03EF9999", "BLACK", "Royal Enfield", VehicleType.TWO_WHEELER);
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
        // 3.5 hours -> ceil to 4 hours -> 4 * 40 (MEDIUM rate) = 160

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
        Vehicle car4 = new Vehicle("DL04GH7777", "WHITE", "Hyundai i20", VehicleType.FOUR_WHEELER);
        LocalDateTime entry4 = LocalDateTime.of(2024, 6, 15, 14, 0);

        Ticket ticket4 = gate1.getEntryCounter().generateTicket(car4, SlotType.MEDIUM, entry4);
        System.out.println("\n--- Vehicle 4 Parked (reusing freed slot) ---");
        System.out.println(ticket4);
        System.out.println("Same slot as Vehicle 1? "
                + ticket4.getAssignedSlot().getSlotId().equals(
                        ticket1.getAssignedSlot().getSlotId()));
    }
}
```

---

### Expected Output

```
--- Initial Status ---
========== Parking Lot Status ==========
Status: OPEN
  Floor 1:
    SMALL available: 3
    MEDIUM available: 3
    LARGE available: 2
  Floor 2:
    SMALL available: 3
    MEDIUM available: 3
    LARGE available: 2
  ---- Total Available ----
  SMALL: 6
  MEDIUM: 6
  LARGE: 4
========================================

--- Vehicle 1 Parked ---
Ticket{id=TKT-XXXXXXXX, vehicle=KA01CD5678 (Honda City, RED), slot=M-1-1, entry=2024-06-15T10:00}

--- Vehicle 2 Parked ---
Ticket{id=TKT-YYYYYYYY, vehicle=MH02AB1234 (Maruti Swift, BLUE), slot=M-2-1, entry=2024-06-15T10:05}

--- Vehicle 3 Parked ---
Ticket{id=TKT-ZZZZZZZZ, vehicle=KA03EF9999 (Royal Enfield, BLACK), slot=S-1-1, entry=2024-06-15T10:10}

--- Status After 3 Vehicles ---
========== Parking Lot Status ==========
  Floor 1:
    SMALL available: 2
    MEDIUM available: 2
    LARGE available: 2
  Floor 2:
    SMALL available: 3
    MEDIUM available: 2
    LARGE available: 2
  ---- Total Available ----
  SMALL: 5
  MEDIUM: 4
  LARGE: 4
========================================

--- Vehicle 1 Exited ---
Bill{id=BILL-XXXXXXXX, vehicle=KA01CD5678, amount=₹160.0, exit=2024-06-15T13:30}

--- Status After Vehicle 1 Exit ---
========== Parking Lot Status ==========
  Floor 1:
    MEDIUM available: 3   <- M-1-1 is free again
========================================

--- Vehicle 4 Parked (reusing freed slot) ---
Ticket{id=TKT-WWWWWWWW, vehicle=DL04GH7777 (Hyundai i20, WHITE), slot=M-1-1, entry=2024-06-15T14:00}
Same slot as Vehicle 1? true
```

---

*End of LLD Notes — Multi-Level Parking Lot System*

---
*Patterns: Factory, Strategy, Template Method, Abstract Class hierarchy*
*Principles: All five SOLID principles*
*DSA: Pre-sorted list with shared object references, AtomicBoolean CAS*
*Key insight: Distances are permanent so sort once. Availability is volatile so use atomic boolean.*
