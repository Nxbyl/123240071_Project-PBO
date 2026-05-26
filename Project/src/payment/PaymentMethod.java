package payment;

/**
 * Interface PaymentMethod — Kontrak untuk semua metode pembayaran
 * Digunakan untuk menerapkan DIP (Dependency Inversion Principle):
 * modul tingkat tinggi bergantung pada abstraksi, bukan implementasi konkret.
 */
public interface PaymentMethod {
    String getMethodName();
    boolean processPayment(double amount);
    String getTransactionId();
    double getAdminFee(double amount);
}
