package ThreadedApplications;

public class Solution {
}

/*
*
* */


/*
* Entities
* VendingMachie (Facade)
* Product:                  ID | Name | Price
* ProductManager:           ConcurrentMap for products | getAllAvailableProducts() | addProduct() | buyProduct()
* Enum Denominations        1 5 20 100 500
* AdminProvider             collectMoney() added to ConcurrentList<> | AtomicInteger
* Strategy: IDespenceStrategy | DescIDespenceStrategy, AscIDespenceStrategy
*
* Task: TransactionTask: VendingMachine, Product
*
* What I missed
* State of the machine
* Factory for product creation | the time someone says support multiple something at that time only you
* should understand create a factory for this
*
*
*
* */


// Parking Lot Application
// Requirements
// Parking Lot
    // Multiple Levels
            // Parking Spots (Make the Parking Spot based on the Vehicle Type)
    //Vehicles
            // Cars
            // Motors
            // Trucks
    // Entry -> Assign Parking Spot
    // Exit  -> Remove the Entry
    // Provide RealTime information to the customer
    // Multiple Entry and Exit support and concurrent access


// Strategies
    // ParkingStrategy
    // NearestSpotStrategy
    // CheapSpotStrategy
    // EVPriorityStrategy
    // VIPPriorityStrategy

// Entities
// Enums
// VehicleType - CAR TRUCK BIKE                           Methods
// SpotType    - CAR_SPOT TRUCK_SPOT BIKE_SPOT            Methods
// Vehicle     -
// Factory Design Pattern for creation of vehicle
// if(type == Vehicle.Car) return new Car(String name, String number)
// ParkingSpot - Id | SpotType | isFilled |               synchronized fillSpot()
// Levels      - Id | Number | List<Spots>                    Methods: get | set |
// ParkingLotApplication  - Map<Integer, Level> |         Methods:
// IObserver | DisplayObserver | Etc
// ObserverManager | List<IObserver> observers
// Ticket  - ID | SPOT | Vehicle | StartTime
// TicketManager - SingelTon | Map<Id, Ticket>

// EntryGate
// ExitGate
// ParkingManager

// All in all the basic flow of application is like this and I know we can move forward and put this
//  into code
// Let's read about the solution
/*
*  public synchronized(Vehicle vehicle){
*   lock.lock();
*   // fill the spot
*   // release the lock
* }
*
* class VehicleEntryTask implements Runnable{
*   private ParkingLot parkingLot;
*   private Vehicle vehicle;
*
*   add a constructor her
*
*   public void run(){
*       try{
*           Ticket ticket = this.parkingLot.parkVehicle(vehicle);
*           if(ticket == null)  vehicle not parked
*           if(ticket != null)  vehicle is parked all good
*       }catch(Exception){}
*   }
* }
*   Map<UUID, Ticket> map = new ConcurrentHashMap<>();
*   public synchronized PrakingLot getInstance(){
*       if(this.instance == null) instance = new ParkingLot();
*       return this.instance;
*   }
*
*  Entry and Exits will be called as a task so for all we will be implementing a thread for that
*
*
*   Thread t1 = new Thread(new VehicleEntryTask(lot, "Car1"));
*   Thread t2 = new Thread(new VehicleEntryTask(lot, "Car-2"));
*   Thread t3 = new Thread(new VehicleEntryTask(lot, "Car-3"));
*   t1.start();
*   t2.start();
*   t3.start();
* */