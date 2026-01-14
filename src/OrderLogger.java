import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class OrderLogger {
    private static final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    public static void log(String component, String message) {
        String timestamp = LocalDateTime.now().format(dtf);
        System.out.printf("[%s] [%-10s] %s%n", timestamp, component.toUpperCase(), message);
    }

    public static void alert(String component, String message) {
        String timestamp = LocalDateTime.now().format(dtf);
        System.err.printf("[%s] [%-10s] ALERT: %s%n", timestamp, component.toUpperCase(), message);
    }
}