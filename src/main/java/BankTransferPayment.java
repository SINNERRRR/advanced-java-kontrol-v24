public class BankTransferPayment implements PaymentMethod {
    @Override
    public double processPayment(double amount) {
        double fee = 0;
        if (amount >= 50_000) {
            fee = 0.005;
        } else {
            fee = 0.02;
        }
        return amount + (amount * fee);
    }
}
