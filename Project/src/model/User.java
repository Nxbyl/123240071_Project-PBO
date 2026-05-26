package model;

import java.util.ArrayList;
import java.util.List;

/**
 * Model User
 * Association: User memiliki List<Transaction> (One-to-Many)
 * User ↔ Transaksi: User bisa melihat riwayat transaksinya sendiri
 */
public class User {
    private String userId;
    private String username;
    private String email;
    private String gameId;          // ID karakter dalam game

    // Association: satu user bisa punya banyak transaksi
    private List<Transaction> transactionHistory;

    public User(String userId, String username, String email, String gameId) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.gameId = gameId;
        this.transactionHistory = new ArrayList<>();
    }

    /**
     * Menambahkan transaksi ke riwayat user (arah balik asosiasi)
     */
    public void addTransaction(Transaction transaction) {
        transactionHistory.add(transaction);
    }

    /**
     * Menampilkan seluruh riwayat transaksi milik user ini
     */
    public void printTransactionHistory() {
        System.out.println("\n  ┌─────────────────────────────────────────────────┐");
        System.out.println("  │       RIWAYAT TRANSAKSI: " + username);
        System.out.println("  ├─────────────────────────────────────────────────┤");
        if (transactionHistory.isEmpty()) {
            System.out.println("  │  Belum ada transaksi.                           │");
        } else {
            for (int i = 0; i < transactionHistory.size(); i++) {
                Transaction t = transactionHistory.get(i);
                System.out.printf("  │  %d. [%s] %-20s Rp %,.0f      │%n",
                        i + 1, t.getStatus(), t.getItem().getItemName(), t.getTotalAmount());
            }
        }
        System.out.println("  └─────────────────────────────────────────────────┘");
    }

    // Getters
    public String getUserId()    { return userId; }
    public String getUsername()  { return username; }
    public String getEmail()     { return email; }
    public String getGameId()    { return gameId; }
    public List<Transaction> getTransactionHistory() { return transactionHistory; }

    @Override
    public String toString() {
        return String.format("User[%s | %s | Game ID: %s]", userId, username, gameId);
    }
}
