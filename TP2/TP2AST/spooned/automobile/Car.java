package automobile;
public class Car {
    private java.lang.String model;

    private int speed;

    public Car(java.lang.String model, int speed) {
        this.model = model;
        this.speed = speed;
    }

    public void accelerate(int increment) {
        speed += increment;
    }

    public void brake() {
        speed -= 10;
    }

    public java.lang.String getModel() {
        return model;
    }
}
