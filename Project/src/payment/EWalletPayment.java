package payment;

import java.util.UUID;

/**
 * Implementasi PaymentMethod dengan E-Wallet (GoPay / OVO / Dana)
 * Polymorphism: perilaku processPayment berbeda dari CreditCard
 */
public class EWalletPayment implements PaymentMethod {
    private String walletName;
    private String phoneNumber;
    private double balance;
    private String transactionId;

    public EWalletPayment(String walletName, String phoneNumber, double balance) {
        this.walletName = walletName;
        this.phoneNumber = phoneNumber;
        this.balance = balance;
    }

    @Override
    public String getMethodName() {
        return walletName + " (" + phoneNumber + ")";
    }

    @Override
    public boolean processPayment(double amount) {
        double totalAmount = amount + getAdminFee(amount);
        System.out.println("  [" + walletName + "] Memeriksa saldo...");
        System.out.println("  [" + walletName + "] Saldo saat ini: Rp " + String.format("%,.0f", balance));

        if (balance < totalAmount) {
            System.out.println("  [" + walletName + "] GAGAL! Saldo tidak mencukupi.");
            return false;
        }

        balance -= totalAmount;
        this.transactionId = walletName.substring(0, 2).toUpperCase() + "-"
                + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        System.out.println("  [" + walletName + "] Pembayaran BERHASIL! Transaction ID: " + transactionId);
        System.out.println("  [" + walletName + "] Saldo tersisa: Rp " + String.format("%,.0f", balance));
        return true;
    }

    @Override
    public String getTransactionId() {
        return transactionId;
    }

    @Override
    public double getAdminFee(double amount) {
        return 1500; // Flat Rp 1.500 admin fee
    }
}
