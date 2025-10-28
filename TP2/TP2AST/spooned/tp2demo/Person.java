package tp2demo;
public class Person {
    private tp2demo.Car car;

    private tp2demo.Bike bike;

    public void drive() {
        car = new tp2demo.Car();
        car.start();
    }

    public void ride() {
        bike = new tp2demo.Bike();
        bike.start();
    }
}
