package analyzer.loggers;

// Implémentation du Logger qui écrit sur la console (System.out).
public class ConsoleLogger extends Logger {

    public ConsoleLogger(LogLevel minimumLevel) {
        super(minimumLevel);
    }

    @Override
    protected void write(String formattedMessage) {
        System.out.println(formattedMessage);
    }
}