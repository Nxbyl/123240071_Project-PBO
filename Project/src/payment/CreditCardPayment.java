package payment;

import java.util.UUID;

/**
 * Implementasi PaymentMethod dengan Kartu Kredit
 * Polymorphism: mengimplementasikan PaymentMethod secara konkret
 */
public class CreditCardPayment implements PaymentMethod {
    private String cardNumber;
    private String cardHolder;
    private String transactionId;

    public CreditCardPayment(String cardNumber, String cardHolder) {
        this.cardNumber = maskCardNumber(cardNumber);
        this.cardHolder = cardHolder;
    }

    private String maskCardNumber(String number) {
        // Tampilkan hanya 4 digit terakhir
        return "**** **** **** " + number.substring(number.length() - 4);
    }

    @Override
    public String getMethodName() {
        return "Kartu Kredit (" + cardNumber + ")";
    }

    @Override
    public boolean processPayment(double amount) {
        System.out.println("  [Kartu Kredit] Memproses pembayaran untuk " + cardHolder + "...");
        System.out.println("  [Kartu Kredit] Kartu: " + cardNumber);
        // Simulasi proses pembayaran berhasil
        this.transactionId = "CC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        System.out.println("  [Kartu Kredit] Pembayaran BERHASIL! Transaction ID: " + transactionId);
        return true;
    }

    @Override
    public String getTransactionId() {
        return transactionId;
    }

    @Override
    public double getAdminFee(double amount) {
        return amount * 0.025; // 2.5% admin fee
    }
}
