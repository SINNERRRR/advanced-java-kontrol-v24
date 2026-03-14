public class PaypalPayment implements PaymentMethod {
    @Override
    public double processPayment(double amount) {
        if(amount < 600) {
            throw new PaymentException("Amount must be greater than 600");
        }
        return amount;
    }
}
