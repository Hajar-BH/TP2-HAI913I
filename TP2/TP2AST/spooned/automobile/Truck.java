package automobile;
public class Truck extends automobile.Car {
    private int capacity;

    public Truck(java.lang.String model, int capacity) {
        super(model, 0);
        this.capacity = capacity;
    }

    public void load(int weight) {
        if (weight <= capacity) {
            java.lang.System.out.println(("Loading " + weight) + " kg");
        } else {
            java.lang.System.out.println("Over capacity!");
        }
    }

    public int getCapacity() {
        return capacity;
    }
}
