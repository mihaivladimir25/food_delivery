public class Order {
    private final int id;
    private volatile OrderStatus status;

    public Order(int id) {
        this.id = id;
        this.status = OrderStatus.PLACED;
    }

    public int getId() {
        return id;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }
}
