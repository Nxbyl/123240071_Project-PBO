package dao;

import database.DatabaseConnection;
import model.GameItem;
import model.Transaction;
import model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * TransactionDao — DIPERBAIKI
 *
 * Bug: "Operation not allowed after ResultSet closed"
 *
 * Penyebab: loadHistoryIntoUser() memanggil itemDAO.findById()
 * di DALAM loop ResultSet yang masih terbuka. Karena keduanya
 * pakai koneksi singleton yang sama, query ke-2 (findById)
 * menutup ResultSet pertama → error.
 *
 * Fix: ganti 2 query terpisah (N+1 problem) menjadi SATU query
 * dengan JOIN ke tabel game_items, sehingga tidak ada query
 * bersarang dan tidak perlu GameItemDao sama sekali.
 */
public class TransactionDao {

    /**
     * Menyimpan satu transaksi ke tabel transactions.
     */
    public boolean save(Transaction transaction,
                        String paymentType,
                        String accountSource,
                        String gatewayDetail,
                        String virtualAccount) {

        String sql = "INSERT INTO transactions " +
                     "(transaction_id, user_id, item_id, payment_method_type, " +
                     " base_amount, admin_fee, total_amount, status, " +
                     " payment_account_source, payment_gateway_detail, virtual_account_number) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, transaction.getTransactionId());
            ps.setString(2, transaction.getUser().getUserId());
            ps.setString(3, transaction.getItem().getItemId());
            ps.setString(4, paymentType);
            ps.setDouble(5, transaction.getBaseAmount());
            ps.setDouble(6, transaction.getAdminFee());
            ps.setDouble(7, transaction.getTotalAmount());
            ps.setString(8, transaction.getStatus());
            ps.setString(9, accountSource);
            ps.setString(10, gatewayDetail);
            if (virtualAccount != null) {
                ps.setString(11, virtualAccount);
            } else {
                ps.setNull(11, Types.VARCHAR);
            }

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("[TransactionDAO] Gagal simpan transaksi: " + e.getMessage());
            return false;
        }
    }

    /**
     * Memuat riwayat transaksi milik user dari database.
     *
     * FIX: Sebelumnya memanggil itemDAO.findById() di dalam loop
     * ResultSet → menyebabkan "ResultSet closed" karena koneksi
     * singleton dipakai untuk 2 query sekaligus.
     *
     * Sekarang: 1 query JOIN yang mengambil semua data sekaligus
     * (data transaksi + data item), tidak ada query bersarang,
     * tidak perlu GameItemDao sama sekali.
     */
    public void loadHistoryIntoUser(User user) {
        // Bersihkan riwayat in-memory dulu agar tidak duplikat
        user.getTransactionHistory().clear();

        // JOIN ke game_items → semua data didapat dalam 1 query
        // Tidak ada nested query → tidak ada risiko ResultSet closed
        String sql = "SELECT t.transaction_id, t.payment_method_type, " +
                     "       t.base_amount, t.admin_fee, t.status, " +
                     "       g.item_id, g.item_name, g.description, g.price, g.category " +
                     "FROM transactions t " +
                     "JOIN game_items g ON t.item_id = g.item_id " +
                     "WHERE t.user_id = ? " +
                     "ORDER BY t.created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getUserId());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // Bangun GameItem langsung dari kolom JOIN — tanpa query tambahan
                    GameItem item = new GameItem(
                        rs.getString("item_id"),
                        rs.getString("item_name"),
                        rs.getString("description"),
                        rs.getDouble("price"),
                        rs.getString("category")
                    );

                    Transaction t = new Transaction(
                        rs.getString("transaction_id"),
                        user,
                        item,
                        rs.getString("payment_method_type"),
                        rs.getDouble("base_amount"),
                        rs.getDouble("admin_fee"),
                        rs.getString("status")
                    );
                    user.addTransaction(t);
                }
            }

        } catch (SQLException e) {
            System.err.println("[TransactionDAO] Gagal muat riwayat user '"
                               + user.getUserId() + "': " + e.getMessage());
        }
    }

    /**
     * Ambil semua transaksi (semua user) untuk ringkasan / laporan.
     *
     * @return List<String[]>: {txId, username, itemName, total, status, tanggal}
     */
    public List<String[]> getAllSummary() {
        List<String[]> result = new ArrayList<>();
        String sql = "SELECT t.transaction_id, u.username, g.item_name, " +
                     "       t.total_amount, t.status, t.created_at " +
                     "FROM transactions t " +
                     "JOIN users      u ON t.user_id = u.user_id " +
                     "JOIN game_items g ON t.item_id = g.item_id " +
                     "ORDER BY t.created_at DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(new String[]{
                    rs.getString("transaction_id"),
                    rs.getString("username"),
                    rs.getString("item_name"),
                    String.format("Rp %,.0f", rs.getDouble("total_amount")),
                    rs.getString("status"),
                    rs.getString("created_at")
                });
            }

        } catch (SQLException e) {
            System.err.println("[TransactionDAO] Gagal ambil semua transaksi: " + e.getMessage());
        }
        return result;
    }
}