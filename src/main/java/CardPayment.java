public class CardPayment implements PaymentMethod {
    @Override
    public double processPayment(double amount) {
        if (amount > 45_000) {
            throw new PaymentException("Card payment limit is 45_000");
        }
        return amount;
    }
}
