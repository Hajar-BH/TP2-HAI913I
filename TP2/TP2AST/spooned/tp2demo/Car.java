package tp2demo;
public class Car {
    private tp2demo.Engine engine;

    public void start() {
        engine = new tp2demo.Engine();
        engine.run();
    }

    public void park() {
        java.lang.System.out.println("Car parked.");
    }
}
