/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;
 
import database.DatabaseConnection;
import model.GameItem;
 
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author Lenovo LOQ
 */
public class GameItemDao {
    public List<GameItem> getAllItems() {
        List<GameItem> list = new ArrayList<>();
        String sql = "SELECT item_id, item_name, description, price, category " +
                     "FROM game_items ORDER BY category, item_id";
 
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
 
            while (rs.next()) {
                list.add(new GameItem(
                    rs.getString("item_id"),
                    rs.getString("item_name"),
                    rs.getString("description"),
                    rs.getDouble("price"),
                    rs.getString("category")
                ));
            }
 
        } catch (SQLException e) {
            System.err.println("[GameItemDAO] Gagal mengambil katalog: " + e.getMessage());
        }
        return list;
    }
 
    /**
     * Cari satu item berdasarkan itemId.
     * Dipakai oleh TransactionDAO saat memuat riwayat transaksi.
     */
    public GameItem findById(String itemId) {
        String sql = "SELECT item_id, item_name, description, price, category " +
                     "FROM game_items WHERE item_id = ?";
 
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
 
            ps.setString(1, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new GameItem(
                        rs.getString("item_id"),
                        rs.getString("item_name"),
                        rs.getString("description"),
                        rs.getDouble("price"),
                        rs.getString("category")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("[GameItemDAO] Gagal cari item '" + itemId + "': " + e.getMessage());
        }
        return null;
    }
}
