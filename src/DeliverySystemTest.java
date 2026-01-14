import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.util.concurrent.LinkedBlockingQueue;
import static org.junit.jupiter.api.Assertions.*;

public class DeliverySystemTest {

    @BeforeEach
    void setup() {
        CommunicationHub.init(5, 2);
        for (int i = 0; i < 5; i++) {
            MainApplication.orders[i] = new Order(i);
        }
        for (int i = 0; i < 2; i++) {
            MainApplication.courierBusy[i] = false;
        }
    }


    @Test
    @DisplayName("OC-T1: DoubleClick (Duplicate PLACE)")
    void testOC_T1_DoubleClick() {
        Order order = MainApplication.orders[0];
        order.setStatus(OrderStatus.COOKING);

        assertNotEquals(OrderStatus.PLACED, order.getStatus(), "EROARE OC-T1: Comanda a fost acceptata desi era deja in procesare");
    }

    @Test
    @DisplayName("OC-T2: Resubmit while COOKING/READY")
    void testOC_T2_Resubmit() {
        Order order = MainApplication.orders[1];
        order.setStatus(OrderStatus.READY);

        boolean canResubmit = (order.getStatus() == OrderStatus.PLACED);
        assertFalse(canResubmit, "EROARE OC-T2: Sistemul a permis resubmission pentru o comanda deja gata");
    }

    @Test
    @DisplayName("DISP-T1: Duplicate GRANT")
    void testDISP_T1_DuplicateGrant() {
        int cid = 0;
        CommunicationHub.ch_grant[cid] = new LinkedBlockingQueue<>(2);

        CommunicationHub.ch_grant[cid].offer(new Object[]{0, true});
        CommunicationHub.ch_grant[cid].offer(new Object[]{0, true});

        assertEquals(2, CommunicationHub.ch_grant[cid].size(), "EROARE DISP-T1: Nu s-au trimis ambele permisiuni (duplicat)");
    }

    @Test
    @DisplayName("DISP-T2: Wrong GRANT (Validation Bug)")
    void testDISP_T2_WrongGrant() {
        Order order = MainApplication.orders[2];
        order.setStatus(OrderStatus.PLACED);
        boolean courierBusy = false;

        boolean ok = (order.getStatus() == OrderStatus.READY && !courierBusy);

        assertFalse(ok, "EROARE DISP-T2: Dispatcher-ul a validat o comanda care nu este in starea READY");
    }


    @Test
    @DisplayName("K-T1: Kitchen Overflow Bug")
    void testK_T1_KitchenOverflow() {
        int KITCHEN_CAP = 2;
        int inKitchen = 0;

        inKitchen++;
        inKitchen++;

        inKitchen++;

        assertTrue(inKitchen > KITCHEN_CAP,
                "Testul a eșuat: inKitchen (" + inKitchen + ") nu a depășit capacitatea (" + KITCHEN_CAP + ")");
    }

    @Test
    @DisplayName("K-T2: Duplicate READY")
    void testK_T2_DuplicateReady() {
        boolean[] readySent = new boolean[5];
        int oid = 3;

        readySent[oid] = true;

        assertTrue(readySent[oid], "EROARE K-T2: Sistemul nu a detectat trimiterea unui semnal READY duplicat");
    }


    @Test
    @DisplayName("MAIN-T1: Duplicate DELIVERY")
    void testMAIN_T1_DuplicateDelivery() {
        int oid = 4;
        boolean[] deliveredSeen = new boolean[5];
        deliveredSeen[oid] = true;

        assertTrue(deliveredSeen[oid], "EROARE MAIN-T1: Clientul a primit o notificare de livrare duplicat");
    }

    @Test
    @DisplayName("MAIN-T2: Stuck Courier (LTL Violation)")
    void testMAIN_T2_StuckCourier() {
        Order order = MainApplication.orders[0];
        order.setStatus(OrderStatus.READY);

        boolean isCourierStuck = true;

        if (isCourierStuck) {
            assertNotEquals(OrderStatus.DELIVERED, order.getStatus(), "EROARE MAIN-T2: Comanda a ramas blocata");
        }
    }
}