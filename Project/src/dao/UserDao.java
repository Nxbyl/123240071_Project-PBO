package dao;

import database.DatabaseConnection;
import model.User;

import java.sql.*;

/**
 * ============================================================
 *  UserDAO.java
 *  Operasi database untuk tabel: users
 *
 *  Skema tabel (sesuai SQL Anda):
 *    user_id   VARCHAR(50)  PK
 *    username  VARCHAR(100)
 *    email     VARCHAR(100) UNIQUE
 *    game_id   VARCHAR(50)
 * ============================================================
 */
public class UserDao {

    /**
     * Simpan user baru atau update jika user_id sudah ada.
     * Dipanggil setiap kali transaksi diproses di TopUpService.
     *
     * Menggunakan INSERT ... ON DUPLICATE KEY UPDATE agar:
     *   - User baru  → otomatis INSERT
     *   - User lama  → update username/email/game_id jika berubah
     */
    public boolean saveOrUpdate(User user) {
        String sql = "INSERT INTO users (user_id, username, email, game_id) " +
                     "VALUES (?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE " +
                     "  username = VALUES(username), " +
                     "  email    = VALUES(email),    " +
                     "  game_id  = VALUES(game_id)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getUserId());
            ps.setString(2, user.getUsername());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getGameId());

            ps.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("[UserDAO] Gagal simpan user: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cari user berdasarkan userId.
     * Catatan: transactionHistory TIDAK dimuat di sini
     * (di-load terpisah oleh TransactionDAO.loadHistoryIntoUser).
     */
    public User findById(String userId) {
        String sql = "SELECT user_id, username, email, game_id " +
                     "FROM users WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                        rs.getString("user_id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("game_id")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("[UserDAO] Gagal cari user '" + userId + "': " + e.getMessage());
        }
        return null;
    }
}