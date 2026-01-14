

public class DispatcherService implements Runnable {
    @Override
    public void run() {
        try {
            while (true) {
                Object[] request = CommunicationHub.ch_req.take();
                int oid = (int) request[0];
                int cid = (int) request[1];

                boolean canGrant = (MainApplication.orders[oid].getStatus() == OrderStatus.READY
                        && !MainApplication.courierBusy[cid]);

                if (canGrant) {
                    MainApplication.orders[oid].setStatus(OrderStatus.PICKED);
                    MainApplication.courierBusy[cid] = true;

                    System.out.println("[DISPATCHER] GRANT order " + oid + " to courier " + cid);
                    CommunicationHub.ch_grant[cid].put(new Object[]{oid, true});
                } else {
                    System.out.println("[DISPATCHER] DENY order " + oid + " for courier " + cid);
                    CommunicationHub.ch_grant[cid].put(new Object[]{oid, false});
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}