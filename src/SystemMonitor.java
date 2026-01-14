public class SystemMonitor implements Runnable {
    @Override
    public void run() {
        try {
            while (true) {
                Thread.sleep(5000);
                OrderLogger.log("MONITOR", "Checking system health...");

                boolean allDelivered = true;
                for (Order o : MainApplication.orders) {
                    if (o.getStatus() != OrderStatus.DELIVERED) {
                        allDelivered = false;
                        break;
                    }
                }

                if (allDelivered) {
                    OrderLogger.log("MONITOR", "All orders processed successfully. Shutting down.");
                    StatisticsService.printReport();
                    System.exit(0);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}