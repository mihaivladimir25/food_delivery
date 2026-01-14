import java.util.concurrent.*;

public class CommunicationHub {
    public static BlockingQueue<Integer> ch_place;
    public static BlockingQueue<Integer> ch_ready;
    public static BlockingQueue<Integer> ch_deliv;

    public static BlockingQueue<Object[]> ch_req = new LinkedBlockingQueue<>();
    public static BlockingQueue<Object[]>[] ch_grant;

    public static void init(int nOrders, int nCouriers) {
        ch_place = new LinkedBlockingQueue<>(nOrders);
        ch_ready = new LinkedBlockingQueue<>(nOrders);
        ch_deliv = new LinkedBlockingQueue<>(nOrders);
        ch_grant = new LinkedBlockingQueue[nCouriers];
        for (int i = 0; i < nCouriers; i++) ch_grant[i] = new LinkedBlockingQueue<>(1);
    }
}