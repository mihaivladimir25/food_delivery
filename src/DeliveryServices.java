class DeliveryServices {
    public static Runnable Dispatcher = () -> {
        try {
            while (true) {
                Object[] req = CommunicationHub.ch_req.take();
                int oid = (int) req[0];
                int cid = (int) req[1];

                boolean ok = (MainApplication.orders[oid].getStatus() == OrderStatus.READY
                        && !MainApplication.courierBusy[cid]);

                if (ok) {
                    MainApplication.courierBusy[cid] = true;
                    MainApplication.orders[oid].setStatus(OrderStatus.PICKED);
                    CommunicationHub.ch_grant[cid].put(new Object[]{oid, true});
                } else {
                    CommunicationHub.ch_grant[cid].put(new Object[]{oid, false});
                }
            }
        } catch (InterruptedException e) {
        }
    };

    public static class Courier implements Runnable {
        private int cid;

        public Courier(int cid) {
            this.cid = cid;
        }

        @Override
        public void run() {
            try {
                while (true) {
                    int oid = CommunicationHub.ch_ready.take();
                    CommunicationHub.ch_req.put(new Object[]{oid, cid});
                    Object[] res = CommunicationHub.ch_grant[cid].take();

                    if ((boolean) res[1]) {
                        System.out.println("[COURIER " + cid + "] Delivering " + oid);
                        Thread.sleep(500);
                        MainApplication.orders[oid].setStatus(OrderStatus.DELIVERED);
                        CommunicationHub.ch_deliv.put(oid);
                        MainApplication.courierBusy[cid] = false;
                    }
                }
            } catch (InterruptedException e) {
            }
        }
    }
}