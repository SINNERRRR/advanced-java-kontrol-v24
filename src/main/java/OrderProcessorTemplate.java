import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public abstract class OrderProcessorTemplate {

    private static final Logger log = LoggerFactory.getLogger(OrderProcessorTemplate.class);

    protected final OrderRepository orderRepository;

    public OrderProcessorTemplate(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public final void process(String orderId, PaymentMethod paymentMethod) {
        log.info("Starting to process order");
        Optional<Order> optionalOrder = orderRepository.findById(orderId);
        if (optionalOrder.isEmpty()) {
            log.error("Order {} not found", orderId);
            throw new AppException("Order not found");
        }
        Order order = optionalOrder.get();

    try {
        validate(order);
        validateDeliveryAddress(order);
        calculateTotal(order);
        executePayment(order, paymentMethod);
        completeOrder(order);
    } catch(AppException e) {
        log.warn("Business validation failed for order {}: {}", orderId, e.getMessage());
        throw e;
    } catch(Exception e) {
        log.error("Infrastructure failure during processing", e);
        throw new AppException("Processing failed due to system error", new InfrastructureException(e.getMessage()));
    }
}

    protected void validate(Order order) {
    int totalQuantity = 0;
    for (OrderItem item : order.getItems()) {
        totalQuantity += item.getQuantity();
    }
    if (totalQuantity > 30) {
        throw new IllegalArgumentException("Total items quantity exceeds maximum limit of 30");
    }
}
    protected abstract void validateDeliveryAddress(Order order);

    protected void calculateTotal(Order order) {
        double total = 0;
        int quantity = 0;
        for (OrderItem item : order.getItems()) {
            total += (item.getPrice() * item.getQuantity());
            quantity += item.getQuantity();
        }

        if (quantity >= 10) {
            total = total * 0.88;
            log.info("Applied 12% discount. New total: {}", total);
        }
        order.setTotalAmount(total);
    }

    protected void executePayment(Order order, PaymentMethod paymentMethod) {
    double finalCharged = paymentMethod.processPayment(order.getTotalAmount());
    log.info("Payment successful. Charged: {}", finalCharged);
    }

    protected void completeOrder(Order order) {
    order.setStatus(OrderStatus.PAID);
    orderRepository.save(order);
    log.info("Order {} successfully completed and saved", order.getId());
    }
}
