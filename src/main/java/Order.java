import java.util.Arrays;
import java.util.Objects;

public class Order extends BaseForOrder {

    private OrderItem[] items;
    private String deliveryAddress;
    private double totalAmount;
    private OrderStatus status;


    public Order(String id, OrderItem[] items, String deliveryAddress, OrderStatus status) {
        super(id);
        if (items == null) {
            this.items = new OrderItem[0];
        } else {
            this.items = Arrays.copyOf(items, items.length);
        }
        this.deliveryAddress = deliveryAddress;
        this.status = status;
    }

    public OrderItem[] getItems() {
        return Arrays.copyOf(items, items.length);
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }
    public double getTotalAmount() {
        return totalAmount;
    }

    public Order(String id, OrderItem[] items, String deliveryAddress) {
        this(id, items, deliveryAddress, OrderStatus.PENDING);
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }
    public OrderStatus getStatus() {
        return status;
    }
    public void setStatus (OrderStatus status) {
        this.status = status;
    }

    public void cancel() {
        if (this.status == OrderStatus.PAID) {
            throw new IllegalStateException("Cannot cancel this order that is already paid");
        }
        this.status = OrderStatus.CANCELED;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Order order = (Order) o;
        return Objects.equals(getId(), order.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }

    @Override
    public String toString() {
        return "Order{id=" + getId() + ", status=" + status + "address=" + deliveryAddress;
    }
}
