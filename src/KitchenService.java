import java.util.concurrent.atomic.AtomicInteger;

public class KitchenService implements Runnable {
    private final AtomicInteger inKitchen = new AtomicInteger(0);
    private final int capacity;

    public KitchenService(int capacity) { this.capacity = capacity; }

    @Override
    public void run() {
        try {
            while (true) {
                int oid = CommunicationHub.ch_place.take();
                if (inKitchen.get() >= capacity) System.out.println("[ALERT] Kitchen Overflow!");

                inKitchen.incrementAndGet();
                System.out.println("[KITCHEN] Cooking order " + oid);
                MainApplication.orders[oid].setStatus(OrderStatus.COOKING);

                Thread.sleep(1000);

                MainApplication.orders[oid].setStatus(OrderStatus.READY);
                CommunicationHub.ch_ready.put(oid);
                inKitchen.decrementAndGet();
            }
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}