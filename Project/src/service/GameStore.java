package service;

import dao.GameItemDao;
import model.GameItem;

import java.util.List;

/**
 * GameStore — DIUPDATE
 *
 * Perubahan dari versi lama:
 *   - Data hardcode di initializeCatalog() DIHAPUS
 *   - Katalog sekarang diambil dari tabel game_items via GameItemDAO
 *   - getCatalog() dan displayCatalog() tetap ada (MainForm tidak perlu diubah)
 */
public class GameStore {

    private final GameItemDao itemDAO;
    private List<GameItem> catalog;

    public GameStore() {
        this.itemDAO = new GameItemDao();
        this.catalog = itemDAO.getAllItems();
        System.out.println("[GameStore] " + catalog.size() + " item dimuat dari database.");
    }

    /** Kembalikan list katalog — dipakai MainForm untuk isi JTable. */
    public List<GameItem> getCatalog() { return catalog; }

    /** Reload katalog dari DB (jika ada perubahan data). */
    public void refreshCatalog() { this.catalog = itemDAO.getAllItems(); }

    /** Cari item by ID — delegate ke DAO. */
    public GameItem findItemById(String itemId) { return itemDAO.findById(itemId); }

    /** Print katalog ke terminal (tetap ada untuk kompatibilitas). */
    public void displayCatalog() {
        System.out.println("\n  ╔══════════════════════════════════════════════════════╗");
        System.out.println("  ║            KATALOG ITEM GAME STORE            ║");
        System.out.println("  ╠══════════╦══════════════════════════╦═══════════════╣");
        System.out.println("  ║   ID   ║      Nama Item      ║   Harga    ║");
        System.out.println("  ╠══════════╬══════════════════════════╬═══════════════╣");
        String currentCategory = "";
        for (GameItem item : catalog) {
            if (!item.getCategory().equals(currentCategory)) {
                currentCategory = item.getCategory();
                System.out.println("  ║  [" + currentCategory + "]"
                    + " ".repeat(Math.max(0, 48 - currentCategory.length())) + "║");
            }
            System.out.printf("  ║  %-7s  ║ %-24s ║ Rp %,-9.0f ║%n",
                    item.getItemId(), item.getItemName(), item.getPrice());
        }
        System.out.println("  ╚══════════╩══════════════════════════╩═══════════════╝");
    }
}