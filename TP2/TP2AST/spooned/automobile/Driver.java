package automobile;
public class Driver {
    private java.lang.String name;

    public Driver(java.lang.String name) {
        this.name = name;
    }

    public void drive(automobile.Car car) {
        java.lang.System.out.println((name + " is driving ") + car.getModel());
        car.accelerate(10);
    }

    public void testTruck(automobile.Truck truck) {
        java.lang.System.out.println(name + " is testing the truck...");
        truck.load(500);// appel vers Truck.load

        truck.brake();// appel hérité de Car

    }
}
