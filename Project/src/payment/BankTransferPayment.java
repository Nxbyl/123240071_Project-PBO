package payment;

import java.util.UUID;

/**
 * Implementasi PaymentMethod dengan Transfer Bank
 * Polymorphism: simulasi proses VA (Virtual Account) berbeda dari metode lain
 */
public class BankTransferPayment implements PaymentMethod {
    private String bankName;
    private String accountNumber;
    private String transactionId;
    private String virtualAccount;

    public BankTransferPayment(String bankName, String accountNumber) {
        this.bankName = bankName;
        this.accountNumber = accountNumber;
    }

    @Override
    public String getMethodName() {
        return "Transfer Bank " + bankName;
    }

    @Override
    public boolean processPayment(double amount) {
        // Generate Virtual Account number
        virtualAccount = "88" + (int)(Math.random() * 9000000 + 1000000);
        System.out.println("  [Bank " + bankName + "] Membuat Virtual Account...");
        System.out.println("  [Bank " + bankName + "] Nomor VA: " + virtualAccount);
        System.out.println("  [Bank " + bankName + "] Total tagihan: Rp " + String.format("%,.0f", amount + getAdminFee(amount)));
        System.out.println("  [Bank " + bankName + "] Simulasi konfirmasi transfer...");
        // Simulasi: selalu berhasil di demo
        this.transactionId = bankName.substring(0, 3).toUpperCase() + "-"
                + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        System.out.println("  [Bank " + bankName + "] Transfer BERHASIL! Transaction ID: " + transactionId);
        return true;
    }

    @Override
    public String getTransactionId() {
        return transactionId;
    }

    @Override
    public double getAdminFee(double amount) {
        return 4000; // Flat Rp 4.000 admin fee
    }
}
