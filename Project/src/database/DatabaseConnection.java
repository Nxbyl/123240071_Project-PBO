package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DatabaseConnection — DIPERBAIKI
 *
 * Bug lama: instance.isClosed() tidak cukup untuk deteksi koneksi
 * yang mati setelah aplikasi ditutup dan dibuka lagi.
 *
 * Fix: pakai isValid(2) — MySQL akan benar-benar ping server
 * untuk memastikan koneksi masih hidup sebelum dipakai.
 */
public class DatabaseConnection {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/game_store";
    private static final String DB_USER = "root"; // ← sesuaikan
    private static final String DB_PASSWORD = "";     // ← sesuaikan

    private static Connection instance = null;

    private DatabaseConnection() {}

    /**
     * Kembalikan koneksi yang valid.
     * isValid(2) → ping ke server MySQL dengan timeout 2 detik.
     * Jika koneksi mati / belum ada → buat baru otomatis.
     */
    public static Connection getConnection() throws SQLException {
        if (instance == null || !instance.isValid(2)) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                instance = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                System.out.println("[DB] Koneksi ke 'game_store' berhasil.");
            } catch (ClassNotFoundException e) {
                throw new SQLException(
                    "Driver MySQL tidak ditemukan!\n" +
                    "Tambahkan mysql-connector-java.jar ke Libraries di NetBeans.", e);
            }
        }
        return instance;
    }

    public static void closeConnection() {
        if (instance != null) {
            try {
                instance.close();
                instance = null; // ← reset agar getConnection() bisa buat baru
                System.out.println("[DB] Koneksi ditutup.");
            } catch (SQLException e) {
                System.err.println("[DB] Gagal tutup koneksi: " + e.getMessage());
            }
        }
    }
}