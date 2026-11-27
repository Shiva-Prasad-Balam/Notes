### Functional Requirements
1. Parking lot has multiple floors, each floor has spots of sizes: Small, Medium, Large
2. Vehicle types: Motorcycle, Car, Truck
3. Motorcycle fits in any spot. Car fits in Medium/Large. Truck needs Large only.
4. On entry: assign nearest available matching spot, issue ticket 
5. On exit: calculate fee based on duration and vehicle type, process payment
6. Strategy-based pricing - hourly, flat-rate, or weekend pricing (swappable)

### Non-Functional Requirements
1. Thread-safety - two vehicles shouldn’t be assigned the same spot concurrently
2. O(1) spot lookup - use appropriate data structures for fast spot assignment
3. Extensibility - adding new vehicle types, spot types, or pricing = minimal code changes

### LLD
1. classes - ParkingLot, Floor, Spot, Ticket
2. Enums -> vehicleType, spotType

1. ParkingLot ( List<Floor (number, List<Spot (number, spotType, available)>) )
2. Ticket (vehicleType, Floor, Spot, entryTime, exitTime, bill)