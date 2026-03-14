public class StandardOrderProcessor extends OrderProcessorTemplate {

    public StandardOrderProcessor(OrderRepository repository) {
        super(repository);
    }

    @Override
    protected void validateDeliveryAddress(Order order) {
        String address = order.getDeliveryAddress();
        if (address == null || address.isEmpty() || !address.contains(",")) {
            throw new InvalidAddressException("Address must not be empty and must contain ',' ");
        }
    }
}
