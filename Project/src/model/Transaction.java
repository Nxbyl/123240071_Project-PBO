package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Model Transaksi — DIUPDATE
 *
 * Perubahan dari versi lama:
 *   + Getter getPaymentMethodName() → dibutuhkan TransactionDAO
 *   + Getter getBaseAmount()        → dibutuhkan TransactionDAO
 *   + Getter getAdminFee()          → dibutuhkan TransactionDAO
 *   (printReceipt() tidak berubah sama sekali)
 */
public class Transaction {
    private String transactionId;
    private User user;
    private GameItem item;
    private String paymentMethod;
    private double baseAmount;
    private double adminFee;
    private double totalAmount;
    private String status;
    private LocalDateTime timestamp;

    public Transaction(String transactionId, User user, GameItem item,
                       String paymentMethod, double baseAmount, double adminFee, String status) {
        this.transactionId = transactionId;
        this.user          = user;
        this.item          = item;
        this.paymentMethod = paymentMethod;
        this.baseAmount    = baseAmount;
        this.adminFee      = adminFee;
        this.totalAmount   = baseAmount + adminFee;
        this.status        = status;
        this.timestamp     = LocalDateTime.now();
    }

    // ── Getters lama (tidak berubah) ─────────────────────────
    public String   getTransactionId()     { return transactionId; }
    public User     getUser()              { return user; }
    public GameItem getItem()              { return item; }
    public String   getStatus()            { return status; }
    public double   getTotalAmount()       { return totalAmount; }

    // ── Getters baru (dibutuhkan TransactionDAO) ─────────────
    public String   getPaymentMethodName() { return paymentMethod; }
    public double   getBaseAmount()        { return baseAmount; }
    public double   getAdminFee()          { return adminFee; }

    // ── Print struk (tidak berubah dari versi lama) ──────────
    public void printReceipt() {
        String border = "═".repeat(50);
        System.out.println("\n");
        System.out.println("| TRUK PEMBELIAN GAME TOP-UP |");
        System.out.println("\n");
        System.out.printf( "| No. Transaksi: %-31s|%n", transactionId);
        System.out.printf( "| Tanggal      : %-31s|%n",
                timestamp.format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")));
        System.out.println("\n");
        System.out.printf( "| User         : %-31s|%n", user.getUsername());
        System.out.printf( "| Game ID      : %-31s|%n", user.getGameId());
        System.out.println("\n");
        System.out.printf( "| Item         : %-31s|%n", item.getItemName());
        System.out.printf( "| Kategori     : %-31s|%n", item.getCategory());
        System.out.println("\n");
        System.out.printf( "| Harga Item   : Rp %-28s|%n", String.format("%,.0f", baseAmount));
        System.out.printf( "| Biaya Admin  : Rp %-28s|%n", String.format("%,.0f", adminFee));
        System.out.printf( "| TOTAL BAYAR  : Rp %-28s|%n", String.format("%,.0f", totalAmount));
        System.out.println("\n");
        System.out.printf( "| Metode Bayar : %-31s|%n", paymentMethod);
        System.out.printf( "| Status       : %-31s|%n", status);
        System.out.println("\n");
    }
}