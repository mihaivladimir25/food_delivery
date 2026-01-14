public class MainApplication {
    public static Order[] orders = new Order[AppConfig.N_ORDERS];
    public static boolean[] courierBusy = new boolean[AppConfig.N_COURIERS];

    public static void main(String[] args) {
        CommunicationHub.init(AppConfig.N_ORDERS, AppConfig.N_COURIERS);
        for (int i = 0; i < AppConfig.N_ORDERS; i++) orders[i] = new Order(i);

        OrderLogger.log("SYSTEM", "=== FOOD DELIVERY WORKFLOW ===");

        new Thread(new KitchenService(AppConfig.KITCHEN_CAP)).start();
        new Thread(DeliveryServices.Dispatcher).start();
        for (int i = 0; i < AppConfig.N_COURIERS; i++) {
            new Thread(new DeliveryServices.Courier(i)).start();
        }

        new Thread(new SystemMonitor()).start();

        new Thread(() -> {
            try {
                while(true) {
                    int oid = CommunicationHub.ch_deliv.take();
                    StatisticsService.incrementDelivered();
                    OrderLogger.log("CUSTOMER", "Received order: " + oid);
                }
            } catch (InterruptedException e) {}
        }).start();

        try {
            for (int i = 0; i < AppConfig.N_ORDERS; i++) {
                OrderLogger.log("SYSTEM", "New order placed: " + i);
                CommunicationHub.ch_place.put(i);
                Thread.sleep(300);
            }
        } catch (InterruptedException e) {}
    }
}