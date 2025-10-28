package automobile;
public class Garage {
    private java.util.List<automobile.Car> cars = new java.util.ArrayList<>();

    public void addCar(automobile.Car c) {
        cars.add(c);
    }

    public void showCars() {
        for (automobile.Car c : cars) {
            java.lang.System.out.println(c.getModel());
        }
    }
}
