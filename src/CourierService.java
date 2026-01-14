
public class CourierService implements Runnable {
    private final int cid;

    public CourierService(int cid) {
        this.cid = cid;
    }

    @Override
    public void run() {
        try {
            while (true) {
                int oid = CommunicationHub.ch_ready.take();

                System.out.println("[COURIER " + cid + "] Requesting order " + oid);
                CommunicationHub.ch_req.put(new Object[]{oid, cid});

                Object[] response = CommunicationHub.ch_grant[cid].take();
                boolean isAccepted = (boolean) response[1];

                if (isAccepted) {
                    System.out.println("[COURIER " + cid + "] Delivering order " + oid);
                    Thread.sleep(800);

                    MainApplication.orders[oid].setStatus(OrderStatus.DELIVERED);

                    CommunicationHub.ch_deliv.put(oid);

                    MainApplication.courierBusy[cid] = false;
                    System.out.println("[COURIER " + cid + "] Finished delivery " + oid);
                } else {
                    System.out.println("[COURIER " + cid + "] Request denied for order " + oid);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}