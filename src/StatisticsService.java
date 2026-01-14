import java.util.concurrent.atomic.AtomicInteger;

public class StatisticsService {
    private static final AtomicInteger totalDelivered = new AtomicInteger(0);

    public static void incrementDelivered() {
        totalDelivered.incrementAndGet();
    }

    public static void printReport() {
        OrderLogger.log("STATS", "Total orders delivered: " + totalDelivered.get() + "/" + AppConfig.N_ORDERS);
        for (int i = 0; i < AppConfig.N_COURIERS; i++) {
            String status = MainApplication.courierBusy[i] ? "BUSY" : "IDLE";
            OrderLogger.log("STATS", "Courier " + i + " status: " + status); // 
        }
    }
}