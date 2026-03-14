import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class OrderProcessorTest {

    static class InMemoryRepo implements OrderRepository {
        private final Map<String, Order> store = new HashMap<>();

        @Override
        public Optional<Order> findById(String id) {
            return Optional.ofNullable(store.get(id));
        }

        @Override
        public void save(Order order) {
            store.put(order.getId(), order);
        }
    }

    private OrderRepository repo;
    private StandardOrderProcessor processor;

    @BeforeEach
    void setUp() {
        repo = new InMemoryRepo();
        processor = new StandardOrderProcessor(repo);
    }

    @Test
    void testSuccessfulProcessingWithDiscount() {
        OrderItem[] items = { new OrderItem("Laptop", 10, 1000.0) };
        Order order = new Order("1", items, "Kyiv, street");
        repo.save(order);

        processor.process("1", new CardPayment());

        Order saved = repo.findById("1").get();
        assertEquals(OrderStatus.PAID, saved.getStatus());
        assertEquals(8800.0, saved.getTotalAmount());
    }

    @Test
    void testDefensiveCopy() {
        OrderItem[] items = { new OrderItem("Mouse", 1, 50.0) };
        Order order = new Order("2", items, "Lviv, street");
        items[0] = new OrderItem("Bloody", 99, 1.0);
        assertEquals("Mouse", order.getItems()[0].getName());
    }

    @Test
    void testInvalidAddressThrowsException() {
        OrderItem[] items = { new OrderItem("Book", 1, 100.0) };
        Order order = new Order("3", items, "InvalidAddressWithoutComa");
        repo.save(order);

        assertThrows(InvalidAddressException.class, () -> processor.process("3", new CardPayment()));
    }

    @Test
    void testItemsQuantityExceedsLimitThrowsException() {
        OrderItem[] items = { new OrderItem("Pen", 31, 10.0) };
        Order order = new Order("4", items, "Kyiv, street");
        repo.save(order);

        assertThrows(AppException.class, () -> processor.process("4", new CardPayment()));
    }

    @Test
    void testCancelPaidOrderThrowsException() {
        OrderItem[] items = { new OrderItem("Phone", 1, 500.0) };
        Order order = new Order("5", items, "Dnipro, street", OrderStatus.PAID);

        assertThrows(IllegalStateException.class, order::cancel);
    }

    @Test
    void testCardPaymentLimitExceeded() {
        OrderItem[] items = { new OrderItem("Server", 1, 46000.0) };
        Order order = new Order("6", items, "Odessa, street");
        repo.save(order);

        assertThrows(PaymentException.class, () -> processor.process("6", new CardPayment()));
    }

    @Test
    void testPayPalMinimumNotMet() {
        OrderItem[] items = { new OrderItem("Cable", 1, 500.0) };
        Order order = new Order("7", items, "Kharkiv, street");
        repo.save(order);

        assertThrows(PaymentException.class, () -> processor.process("7", new PaypalPayment()));
    }

    @Test
    void testOrderNotFoundThrowsAppException() {
        assertThrows(AppException.class, () -> processor.process("999", new CardPayment()));
    }

    @ParameterizedTest
    @CsvSource({
            "1000.0, 1020.0",
            "40000.0, 40800.0",
            "50000.0, 50250.0",
            "100000.0, 100500.0"
    })
    void testBankTransferCommissionLogic(double inputAmount, double expectedCharged) {
        BankTransferPayment bankTransfer = new BankTransferPayment();
        assertEquals(expectedCharged, bankTransfer.processPayment(inputAmount));
    }

    @Test
    void testSuccessfulPayPalProcessing() {
        OrderItem[] items = { new OrderItem("Monitor", 1, 800.0) };
        Order order = new Order("8", items, "Zaporizhzhia, street");
        repo.save(order);

        assertDoesNotThrow(() -> processor.process("8", new PaypalPayment()));
        assertEquals(OrderStatus.PAID, repo.findById("8").get().getStatus());
    }
}