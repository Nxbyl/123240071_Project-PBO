package view;

// ============================================================
//  IMPORT LIBRARY SWING & AWT
// ============================================================
import model.User;
import model.GameItem;
import model.Transaction;
import payment.PaymentMethod;
import payment.EWalletPayment;
import payment.BankTransferPayment;
import payment.CreditCardPayment;
import service.GameStore;
import service.TopUpService;
import database.DatabaseConnection;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.List;
import java.util.UUID;

/**
 * ============================================================
 *  MainForm.java — Aplikasi Top-Up Game 2026 (Java Swing GUI)
 *  Menggantikan Main.java berbasis terminal/Scanner.
 *
 *  Disesuaikan dengan struktur class backend yang sesungguhnya:
 *    - User(userId, username, email, gameId)          ← 4 param
 *    - GameStore.getCatalog()                         ← bukan getAvailableItems()
 *    - TopUpService() tanpa parameter                 ← tidak menerima GameStore
 *    - EWalletPayment(walletName, phone, balance)     ← 3 param (ada balance)
 *    - BankTransferPayment(bankName, accountNumber)   ← 2 param
 *    - Transaction.printReceipt()  → void             ← di-capture via PrintStream
 *    - User.printTransactionHistory() → void          ← di-capture via PrintStream
 *
 *  Struktur Panel (BorderLayout):
 *    NORTH  → Header (judul aplikasi)
 *    WEST   → Panel Data User & Pembayaran
 *    CENTER → Panel Katalog Game (JTable)
 *    SOUTH  → Tombol "PROSES TOP-UP"
 *    EAST   → Panel Output Struk & Riwayat (JTextArea)
 * ============================================================
 */
public class MainForm extends JFrame {

    // ─────────────────────────────────────────────
    //  KONSTANTA WARNA & FONT (Tema Visual)
    // ─────────────────────────────────────────────
    private static final Color COLOR_BG_DARK   = new Color(10, 14, 26);
    private static final Color COLOR_BG_PANEL  = new Color(18, 24, 42);
    private static final Color COLOR_BG_CARD   = new Color(26, 35, 60);
    private static final Color COLOR_ACCENT    = new Color(0, 212, 255);
    private static final Color COLOR_ACCENT2   = new Color(120, 80, 255);
    private static final Color COLOR_SUCCESS   = new Color(0, 230, 120);
    private static final Color COLOR_ERROR     = new Color(255, 75, 90);
    private static final Color COLOR_TEXT      = new Color(220, 230, 255);
    private static final Color COLOR_TEXT_DIM  = new Color(120, 140, 180);
    private static final Color COLOR_BORDER    = new Color(40, 60, 100);
    private static final Color COLOR_TABLE_SEL = new Color(0, 212, 255, 60);
    private static final Color COLOR_BTN_HOVER = new Color(0, 180, 220);

    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font FONT_SUB   = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_LABEL = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FONT_MONO  = new Font("Consolas", Font.PLAIN, 12);
    private static final Font FONT_BTN   = new Font("Segoe UI", Font.BOLD, 14);

    // ─────────────────────────────────────────────
    //  KOMPONEN — Panel Kiri (Data User)
    // ─────────────────────────────────────────────
    private JTextField txtUserId;       // ← BARU: User butuh userId
    private JTextField txtUsername;
    private JTextField txtEmail;
    private JTextField txtGameId;
    private JComboBox<String> cmbPayment;

    // Panel dinamis untuk detail pembayaran (CardLayout)
    private JPanel     pnlPaymentDetail;
    private CardLayout cardPayment;

    // E-Wallet fields
    private JTextField txtWalletName;
    private JTextField txtPhoneNumber;
    private JTextField txtBalance;      // ← BARU: EWalletPayment butuh balance

    // Bank Transfer fields
    private JTextField txtBankName;
    private JTextField txtAccountNumber; // ← BARU: BankTransferPayment butuh accountNumber

    // Credit Card fields
    private JTextField txtCardNumber;
    private JTextField txtCardHolder;

    // ─────────────────────────────────────────────
    //  KOMPONEN — Panel Tengah (Katalog)
    // ─────────────────────────────────────────────
    private JTable            tblCatalog;
    private DefaultTableModel tableModel;

    // ─────────────────────────────────────────────
    //  KOMPONEN — Panel Kanan (Output)
    // ─────────────────────────────────────────────
    private JTextArea txtOutput;

    // ─────────────────────────────────────────────
    //  SERVICE OBJECTS (Backend Logic)
    // ─────────────────────────────────────────────
    private GameStore    gameStore;
    private TopUpService topUpService;
    private List<GameItem> itemList; // Cache katalog untuk akses index tabel

    // ─────────────────────────────────────────────
    //  KONSTRUKTOR UTAMA
    // ─────────────────────────────────────────────
    public MainForm() {
        // 1. Inisialisasi service backend
        initServices();

        // 2. Setup JFrame dasar
        setTitle("Aplikasi Top-Up Game 2026");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        // Tutup koneksi database saat window ditutup
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                DatabaseConnection.closeConnection();
                System.exit(0);
            }
        });
        setSize(1300, 780);
        setMinimumSize(new Dimension(1100, 660));
        setLocationRelativeTo(null);
        getContentPane().setBackground(COLOR_BG_DARK);

        // 3. Bangun semua panel GUI
        setLayout(new BorderLayout(10, 10));
        getRootPane().setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(buildHeaderPanel(), BorderLayout.NORTH);
        add(buildLeftPanel(),   BorderLayout.WEST);
        add(buildCenterPanel(), BorderLayout.CENTER);
        add(buildRightPanel(),  BorderLayout.EAST);
        add(buildBottomPanel(), BorderLayout.SOUTH);

        // 4. Isi katalog dari GameStore
        loadCatalogData();

        setVisible(true);
    }

    // ============================================================
    //  INISIALISASI SERVICE
    // ============================================================
    /**
     * Membuat objek GameStore dan TopUpService saat aplikasi dibuka.
     *
     * CATATAN PENYESUAIAN:
     *   - TopUpService() tidak menerima parameter (sesuai kode asli)
     *   - GameStore.getCatalog() menggantikan getAvailableItems()
     */
    private void initServices() {
        gameStore    = new GameStore();
        topUpService = new TopUpService();   // ← tidak ada parameter
        itemList     = gameStore.getCatalog(); // ← pakai getCatalog(), bukan getAvailableItems()
    }

    // ============================================================
    //  BUILDER — PANEL HEADER (NORTH)
    // ============================================================
    private JPanel buildHeaderPanel() {
        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setBackground(COLOR_BG_PANEL);
        pnl.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 2, 0, COLOR_ACCENT),
            new EmptyBorder(14, 20, 14, 20)
        ));

        JLabel lblTitle = new JLabel("⚡ APLIKASI TOP-UP GAME 2026", SwingConstants.CENTER);
        lblTitle.setFont(FONT_TITLE);
        lblTitle.setForeground(COLOR_ACCENT);

        JLabel lblSub = new JLabel(
            "Powered by GameStore Engine  •  Fast & Secure  •  " + itemList.size() + " item tersedia",
            SwingConstants.CENTER
        );
        lblSub.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblSub.setForeground(COLOR_TEXT_DIM);

        JPanel lblGroup = new JPanel(new GridLayout(2, 1, 0, 2));
        lblGroup.setOpaque(false);
        lblGroup.add(lblTitle);
        lblGroup.add(lblSub);

        pnl.add(lblGroup, BorderLayout.CENTER);
        return pnl;
    }

    // ============================================================
    //  BUILDER — PANEL KIRI (WEST) : Data User & Pembayaran
    // ============================================================
    private JPanel buildLeftPanel() {
        JPanel pnl = new JPanel();
        pnl.setLayout(new BoxLayout(pnl, BoxLayout.Y_AXIS));
        pnl.setBackground(COLOR_BG_PANEL);
        pnl.setPreferredSize(new Dimension(280, 0));
        pnl.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 0, 1, COLOR_BORDER),
            new EmptyBorder(16, 14, 16, 14)
        ));

        // ── Seksi: Data Pengguna ──
        pnl.add(buildSectionLabel("👤  DATA PENGGUNA"));
        pnl.add(Box.createVerticalStrut(10));

        // PENYESUAIAN: User butuh 4 parameter — userId ditambahkan
        txtUserId   = buildTextField("Contoh: USR-001");
        txtUsername = buildTextField("Masukkan username...");
        txtEmail    = buildTextField("Masukkan email...");
        txtGameId   = buildTextField("ID karakter dalam game...");

        pnl.add(buildFieldGroup("User ID", txtUserId));
        pnl.add(Box.createVerticalStrut(8));
        pnl.add(buildFieldGroup("Username", txtUsername));
        pnl.add(Box.createVerticalStrut(8));
        pnl.add(buildFieldGroup("Email", txtEmail));
        pnl.add(Box.createVerticalStrut(8));
        pnl.add(buildFieldGroup("Game ID", txtGameId));
        pnl.add(Box.createVerticalStrut(16));

        // ── Seksi: Metode Pembayaran ──
        pnl.add(buildSectionLabel("💳  METODE PEMBAYARAN"));
        pnl.add(Box.createVerticalStrut(10));

        String[] payMethods = {"E-Wallet", "Transfer Bank", "Kartu Kredit"};
        cmbPayment = new JComboBox<>(payMethods);
        styleComboBox(cmbPayment);
        pnl.add(cmbPayment);
        pnl.add(Box.createVerticalStrut(12));

        // ── Panel Detail Pembayaran Dinamis (CardLayout) ──
        cardPayment      = new CardLayout();
        pnlPaymentDetail = new JPanel(cardPayment);
        pnlPaymentDetail.setBackground(COLOR_BG_PANEL);
        pnlPaymentDetail.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));

        pnlPaymentDetail.add(buildEWalletCard(),   "E-Wallet");
        pnlPaymentDetail.add(buildBankCard(),       "Transfer Bank");
        pnlPaymentDetail.add(buildCreditCardPanel(), "Kartu Kredit");

        pnl.add(pnlPaymentDetail);

        // Event: ganti ComboBox → tampilkan card yang sesuai
        cmbPayment.addActionListener(e -> {
            String selected = (String) cmbPayment.getSelectedItem();
            cardPayment.show(pnlPaymentDetail, selected);
        });

        pnl.add(Box.createVerticalGlue());
        return pnl;
    }

    // ── Sub-builder: Card E-Wallet ──
    /**
     * PENYESUAIAN: EWalletPayment(walletName, phoneNumber, balance)
     * Perlu 3 field — ditambahkan input "Saldo E-Wallet"
     */
    private JPanel buildEWalletCard() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(COLOR_BG_PANEL);

        txtWalletName  = buildTextField("GoPay / OVO / DANA...");
        txtPhoneNumber = buildTextField("08xxxxxxxxxx");
        txtBalance     = buildTextField("Contoh: 500000"); // ← saldo untuk dicek

        p.add(buildFieldGroup("Nama E-Wallet", txtWalletName));
        p.add(Box.createVerticalStrut(7));
        p.add(buildFieldGroup("No. HP", txtPhoneNumber));
        p.add(Box.createVerticalStrut(7));
        p.add(buildFieldGroup("Saldo (Rp)", txtBalance));
        return p;
    }

    // ── Sub-builder: Card Transfer Bank ──
    /**
     * PENYESUAIAN: BankTransferPayment(bankName, accountNumber)
     * Perlu 2 field — ditambahkan input "No. Rekening"
     */
    private JPanel buildBankCard() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(COLOR_BG_PANEL);

        txtBankName      = buildTextField("BCA / BNI / Mandiri...");
        txtAccountNumber = buildTextField("Nomor rekening..."); // ← parameter ke-2

        p.add(buildFieldGroup("Nama Bank", txtBankName));
        p.add(Box.createVerticalStrut(7));
        p.add(buildFieldGroup("No. Rekening", txtAccountNumber));
        return p;
    }

    // ── Sub-builder: Card Kartu Kredit ──
    private JPanel buildCreditCardPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(COLOR_BG_PANEL);

        txtCardNumber = buildTextField("xxxx-xxxx-xxxx-xxxx");
        txtCardHolder = buildTextField("Nama sesuai kartu...");

        p.add(buildFieldGroup("No. Kartu", txtCardNumber));
        p.add(Box.createVerticalStrut(7));
        p.add(buildFieldGroup("Nama Pemilik", txtCardHolder));
        return p;
    }

    // ============================================================
    //  BUILDER — PANEL TENGAH (CENTER) : Katalog Game
    // ============================================================
    private JPanel buildCenterPanel() {
        JPanel pnl = new JPanel(new BorderLayout(0, 10));
        pnl.setBackground(COLOR_BG_DARK);
        pnl.setBorder(new EmptyBorder(0, 6, 0, 6));

        JLabel lbl = buildSectionLabel("🎮  KATALOG ITEM GAME");
        lbl.setBorder(new EmptyBorder(4, 0, 6, 0));
        pnl.add(lbl, BorderLayout.NORTH);

        // Kolom tabel: 4 kolom sesuai field GameItem yang relevan
        String[] columns = {"ID", "Nama Item", "Kategori", "Harga (Rp)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };

        tblCatalog = new JTable(tableModel);
        styleTable(tblCatalog);

        JScrollPane scroll = new JScrollPane(tblCatalog);
        scroll.getViewport().setBackground(COLOR_BG_CARD);
        scroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDER, 1));
        pnl.add(scroll, BorderLayout.CENTER);

        JLabel hint = new JLabel("  💡 Klik baris item untuk memilih, lalu tekan tombol PROSES TOP-UP di bawah");
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hint.setForeground(COLOR_TEXT_DIM);
        pnl.add(hint, BorderLayout.SOUTH);

        return pnl;
    }

    // ============================================================
    //  BUILDER — PANEL KANAN (EAST) : Output Struk & Riwayat
    // ============================================================
    private JPanel buildRightPanel() {
        JPanel pnl = new JPanel(new BorderLayout(0, 8));
        pnl.setBackground(COLOR_BG_PANEL);
        pnl.setPreferredSize(new Dimension(330, 0));
        pnl.setBorder(new CompoundBorder(
            new MatteBorder(0, 1, 0, 0, COLOR_BORDER),
            new EmptyBorder(16, 14, 16, 14)
        ));

        pnl.add(buildSectionLabel("🧾  STRUK & RIWAYAT TRANSAKSI"), BorderLayout.NORTH);

        // JTextArea: tidak bisa diedit, menampilkan output yang di-capture dari printReceipt()
        txtOutput = new JTextArea();
        txtOutput.setEditable(false);
        txtOutput.setFont(FONT_MONO);
        txtOutput.setBackground(COLOR_BG_CARD);
        txtOutput.setForeground(COLOR_SUCCESS);
        txtOutput.setCaretColor(COLOR_ACCENT);
        txtOutput.setLineWrap(false);   // ← mati: pakai scroll horizontal, tidak wrap
        txtOutput.setWrapStyleWord(false);
        txtOutput.setBorder(new EmptyBorder(10, 10, 10, 10));
        txtOutput.setText(
            "─────────────────────────────\n" +
            "  Selamat datang!\n" +
            "  1. Isi data pengguna di kiri\n" +
            "  2. Pilih item dari tabel\n" +
            "  3. Isi data pembayaran\n" +
            "  4. Klik PROSES TOP-UP\n" +
            "─────────────────────────────\n"
        );

        JScrollPane scroll = new JScrollPane(txtOutput);
        scroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDER, 1));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        pnl.add(scroll, BorderLayout.CENTER);

        JButton btnClear = buildSecondaryButton("🗑  Bersihkan Output");
        btnClear.addActionListener(e -> {
            txtOutput.setForeground(COLOR_SUCCESS);
            txtOutput.setText("");
        });
        pnl.add(btnClear, BorderLayout.SOUTH);

        return pnl;
    }

    // ============================================================
    //  BUILDER — PANEL BAWAH (SOUTH) : Tombol Aksi
    // ============================================================
    private JPanel buildBottomPanel() {
        JPanel pnl = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 8));
        pnl.setBackground(COLOR_BG_DARK);
        pnl.setBorder(new MatteBorder(1, 0, 0, 0, COLOR_BORDER));

        JButton btnProses = buildPrimaryButton("⚡  PROSES TOP-UP");
        btnProses.setPreferredSize(new Dimension(280, 46));

        // ── EVENT HANDLER UTAMA ──
        btnProses.addActionListener(e -> handleTopUp());

        pnl.add(btnProses);
        return pnl;
    }

    // ============================================================
    //  LOAD DATA KATALOG → JTable
    // ============================================================
    /**
     * Mengambil daftar item dari GameStore.getCatalog() dan
     * mengisi baris-baris di JTable (4 kolom: ID, Nama, Kategori, Harga).
     */
    private void loadCatalogData() {
        tableModel.setRowCount(0);
        for (GameItem item : itemList) {
            tableModel.addRow(new Object[]{
                item.getItemId(),
                item.getItemName(),
                item.getCategory(),
                String.format("Rp %,.0f", item.getPrice())
            });
        }
    }

    // ============================================================
    //  CAPTURE HELPER — Tangkap output System.out ke String
    // ============================================================
    /**
     * PENYESUAIAN KUNCI:
     * printReceipt() dan printTransactionHistory() di kode asli
     * return void dan langsung System.out.println ke terminal.
     *
     * Method ini mengalihkan System.out sementara ke buffer,
     * menjalankan aksi (Runnable), lalu mengembalikan hasilnya
     * sebagai String untuk ditampilkan di JTextArea.
     *
     * @param action  Lambda yang memanggil method print (void)
     * @return        String hasil output yang di-capture
     */
    private String captureOutput(Runnable action) {
        // Simpan System.out asli
        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            // Arahkan System.out ke buffer kita
            System.setOut(new PrintStream(buffer, true, "UTF-8"));
            action.run(); // jalankan printReceipt() / printTransactionHistory()
        } catch (Exception ex) {
            ex.printStackTrace(originalOut);
        } finally {
            // Kembalikan System.out ke terminal seperti semula
            System.setOut(originalOut);
        }
        return buffer.toString();
    }

    // ============================================================
    //  EVENT HANDLER UTAMA — PROSES TOP-UP
    // ============================================================
    /**
     * Dipanggil saat tombol "PROSES TOP-UP" diklik.
     *
     * Alur lengkap:
     *   1) Validasi semua field input tidak kosong
     *   2) Buat objek User (4 parameter sesuai constructor asli)
     *   3) Buat objek PaymentMethod konkret sesuai ComboBox (Polymorphism)
     *   4) Ambil GameItem yang dipilih dari JTable
     *   5) Panggil topUpService.purchaseItem(user, item, payment)
     *   6) Capture output printReceipt() + printTransactionHistory() → JTextArea
     */
    private void handleTopUp() {

        // ── LANGKAH 1: VALIDASI INPUT DATA USER ───────────────────────
        String userId   = txtUserId.getText().trim();
        String username = txtUsername.getText().trim();
        String email    = txtEmail.getText().trim();
        String gameId   = txtGameId.getText().trim();

        if (userId.isEmpty() || username.isEmpty() || email.isEmpty() || gameId.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "⚠️  Harap isi semua data pengguna!\n" +
                "(User ID, Username, Email, dan Game ID wajib diisi)",
                "Data Tidak Lengkap",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        // ── LANGKAH 1b: VALIDASI ITEM DIPILIH DI TABEL ────────────────
        int selectedRow = tblCatalog.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this,
                "⚠️  Pilih item game dari tabel katalog terlebih dahulu!",
                "Item Belum Dipilih",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        // ── LANGKAH 1c: VALIDASI FIELD PEMBAYARAN ─────────────────────
        String payMethod = (String) cmbPayment.getSelectedItem();
        String errPembayaran = validatePaymentFields(payMethod);
        if (errPembayaran != null) {
            JOptionPane.showMessageDialog(
                this,
                "⚠️  " + errPembayaran,
                "Data Pembayaran Tidak Lengkap",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        // ── LANGKAH 2: BUAT OBJEK USER ────────────────────────────────
        // PENYESUAIAN: constructor User membutuhkan 4 parameter
        //   User(String userId, String username, String email, String gameId)
        User currentUser = new User(userId, username, email, gameId);

        // ── LANGKAH 3: BUAT OBJEK PAYMENT (Polymorphism / DIP) ────────
        // buildPaymentMethod() membaca field sesuai card yang aktif dan
        // menginstansiasi objek konkret yang tepat. Hasilnya ditampung
        // ke interface PaymentMethod → Dependency Inversion Principle.
        PaymentMethod paymentMethod = buildPaymentMethod(payMethod);
        if (paymentMethod == null) {
            JOptionPane.showMessageDialog(this,
                "❌  Metode pembayaran tidak dikenali.",
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // ── LANGKAH 4: AMBIL GAME ITEM DARI LIST CACHE ────────────────
        // selectedRow di JTable cocok 1:1 dengan index di itemList
        // karena loadCatalogData() menambahkan row sesuai urutan getCatalog()
        GameItem selectedItem = itemList.get(selectedRow);

        // ── LANGKAH 5: EKSEKUSI SERVICE (Business Logic) ──────────────
        // TopUpService menerapkan DIP: tidak tahu implementasi konkret payment,
        // hanya bergantung pada interface PaymentMethod
        Transaction transaction = topUpService.purchaseItem(currentUser, selectedItem, paymentMethod);

        // ── LANGKAH 6: TAMPILKAN OUTPUT KE JTEXTAREA ──────────────────
        if (transaction != null && transaction.getStatus().equalsIgnoreCase("SUCCESS")) {

            // Muat riwayat dari DB ke dalam currentUser (in-memory)
            captureOutput(() -> topUpService.loadAndPrintHistory(currentUser));

            // Format struk & riwayat langsung sebagai teks GUI yang rapi
            txtOutput.setForeground(COLOR_SUCCESS);
            txtOutput.setText(buildReceiptText(transaction, currentUser));
            txtOutput.setCaretPosition(0);

            JOptionPane.showMessageDialog(
                this,
                "✅  Top-Up berhasil!\n" +
                "Item      : " + selectedItem.getItemName() + "\n" +
                "Pembayaran: " + paymentMethod.getMethodName() + "\n" +
                "Total     : Rp " + String.format("%,.0f", transaction.getTotalAmount()),
                "Transaksi Berhasil",
                JOptionPane.INFORMATION_MESSAGE
            );

        } else {
            txtOutput.setForeground(COLOR_ERROR);
            txtOutput.setText(buildFailedText(transaction));

            JOptionPane.showMessageDialog(
                this,
                "❌  Transaksi gagal!\n" +
                "Kemungkinan: saldo tidak cukup atau data tidak valid.",
                "Transaksi Gagal",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ============================================================
    //  HELPER — Validasi Field Pembayaran
    // ============================================================
    /**
     * Memeriksa field input sesuai metode yang dipilih.
     * Mengembalikan pesan error (String) jika ada field kosong,
     * atau null jika semua valid.
     */
    private String validatePaymentFields(String method) {
        switch (method) {
            case "E-Wallet":
                if (txtWalletName.getText().trim().isEmpty())  return "Nama E-Wallet tidak boleh kosong.";
                if (txtPhoneNumber.getText().trim().isEmpty())  return "Nomor HP tidak boleh kosong.";
                if (txtBalance.getText().trim().isEmpty())      return "Saldo tidak boleh kosong.";
                // Cek format angka
                try { Double.parseDouble(txtBalance.getText().trim()); }
                catch (NumberFormatException e) { return "Saldo harus berupa angka (contoh: 500000)."; }
                break;
            case "Transfer Bank":
                if (txtBankName.getText().trim().isEmpty())      return "Nama Bank tidak boleh kosong.";
                if (txtAccountNumber.getText().trim().isEmpty()) return "Nomor rekening tidak boleh kosong.";
                break;
            case "Kartu Kredit":
                if (txtCardNumber.getText().trim().isEmpty()) return "Nomor Kartu tidak boleh kosong.";
                if (txtCardHolder.getText().trim().isEmpty()) return "Nama Pemilik tidak boleh kosong.";
                // Kartu kredit butuh minimal 4 digit di akhir untuk masking
                String rawCard = txtCardNumber.getText().trim().replaceAll("[^0-9]", "");
                if (rawCard.length() < 4) return "Nomor kartu kredit minimal 4 digit.";
                break;
        }
        return null; // semua valid
    }

    // ============================================================
    //  HELPER — Factory Method: Instansiasi PaymentMethod Konkret
    // ============================================================
    /**
     * Polymorphism — Dependency Inversion Principle:
     * Berdasarkan pilihan ComboBox, method ini menginstansiasi
     * objek konkret yang tepat dan mengembalikannya sebagai
     * interface PaymentMethod.
     *
     * PENYESUAIAN constructor:
     *   EWalletPayment(walletName, phone, balance)       ← 3 param
     *   BankTransferPayment(bankName, accountNumber)     ← 2 param
     *   CreditCardPayment(cardNumber, cardHolder)        ← 2 param (sama)
     */
    private PaymentMethod buildPaymentMethod(String method) {
        switch (method) {
            case "E-Wallet":
                double balance = Double.parseDouble(txtBalance.getText().trim());
                return new EWalletPayment(
                    txtWalletName.getText().trim(),
                    txtPhoneNumber.getText().trim(),
                    balance                          // ← parameter ke-3 sesuai constructor asli
                );

            case "Transfer Bank":
                return new BankTransferPayment(
                    txtBankName.getText().trim(),
                    txtAccountNumber.getText().trim() // ← parameter ke-2 sesuai constructor asli
                );

            case "Kartu Kredit":
                return new CreditCardPayment(
                    txtCardNumber.getText().trim(),
                    txtCardHolder.getText().trim()
                );

            default:
                return null;
        }
    }

    // ============================================================
    //  STYLE HELPERS — Komponen GUI
    // ============================================================

    /** JLabel judul seksi dengan garis bawah aksen. */
    private JLabel buildSectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_SUB);
        lbl.setForeground(COLOR_ACCENT);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.setBorder(new MatteBorder(0, 0, 1, 0, COLOR_ACCENT2));
        return lbl;
    }

    /** Grup label + text field vertikal. */
    private JPanel buildFieldGroup(String labelText, JTextField field) {
        JPanel group = new JPanel();
        group.setLayout(new BoxLayout(group, BoxLayout.Y_AXIS));
        group.setOpaque(false);
        group.setAlignmentX(Component.LEFT_ALIGNMENT);
        group.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        JLabel lbl = new JLabel(labelText);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(COLOR_TEXT_DIM);

        group.add(lbl);
        group.add(Box.createVerticalStrut(3));
        group.add(field);
        return group;
    }

    /** JTextField bertemakan gelap dengan placeholder dan efek fokus. */
    private JTextField buildTextField(String placeholder) {
        JTextField tf = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                // Render placeholder jika kosong dan tidak fokus
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                        RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(COLOR_TEXT_DIM);
                    g2.setFont(new Font("Segoe UI", Font.ITALIC, 11));
                    Insets ins = getInsets();
                    g2.drawString(placeholder, ins.left + 2, getHeight() / 2 + 5);
                }
            }
        };
        tf.setBackground(COLOR_BG_CARD);
        tf.setForeground(COLOR_TEXT);
        tf.setCaretColor(COLOR_ACCENT);
        tf.setFont(FONT_LABEL);
        tf.setBorder(new CompoundBorder(
            new LineBorder(COLOR_BORDER, 1, true),
            new EmptyBorder(6, 8, 6, 8)
        ));
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        // Border berubah warna saat fokus
        tf.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                tf.setBorder(new CompoundBorder(
                    new LineBorder(COLOR_ACCENT, 1, true),
                    new EmptyBorder(6, 8, 6, 8)
                ));
            }
            @Override public void focusLost(FocusEvent e) {
                tf.setBorder(new CompoundBorder(
                    new LineBorder(COLOR_BORDER, 1, true),
                    new EmptyBorder(6, 8, 6, 8)
                ));
                tf.repaint();
            }
        });
        return tf;
    }

    /** Styling JComboBox bertemakan gelap. */
    private void styleComboBox(JComboBox<String> cmb) {
        cmb.setBackground(COLOR_BG_CARD);
        cmb.setForeground(COLOR_TEXT);
        cmb.setFont(FONT_LABEL);
        cmb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cmb.setAlignmentX(Component.LEFT_ALIGNMENT);
        cmb.setBorder(BorderFactory.createLineBorder(COLOR_BORDER, 1));
    }

    /** Styling JTable katalog. */
    private void styleTable(JTable table) {
        table.setBackground(COLOR_BG_CARD);
        table.setForeground(COLOR_TEXT);
        table.setFont(FONT_LABEL);
        table.setRowHeight(30);
        table.setShowGrid(true);
        table.setGridColor(COLOR_BORDER);
        table.setSelectionBackground(COLOR_TABLE_SEL);
        table.setSelectionForeground(COLOR_ACCENT);
        table.setFocusable(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader header = table.getTableHeader();
        header.setBackground(COLOR_BG_PANEL);
        header.setForeground(COLOR_ACCENT);
        header.setFont(FONT_SUB);
        header.setBorder(BorderFactory.createLineBorder(COLOR_BORDER));
        header.setReorderingAllowed(false);

        // Lebar kolom: ID kecil, Nama lebar, Kategori sedang, Harga sedang
        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(220);
        table.getColumnModel().getColumn(2).setPreferredWidth(90);
        table.getColumnModel().getColumn(3).setPreferredWidth(110);
    }

    /** JButton utama (aksen biru-cyan, teks gelap). */
    private JButton buildPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BTN);
        btn.setBackground(COLOR_ACCENT);
        btn.setForeground(COLOR_BG_DARK);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(COLOR_BTN_HOVER); }
            @Override public void mouseExited(MouseEvent e)  { btn.setBackground(COLOR_ACCENT); }
        });
        return btn;
    }

    // ============================================================
    //  FORMAT OUTPUT GUI — Struk & Riwayat
    // ============================================================
    /**
     * Menghasilkan teks struk + riwayat yang diformat khusus untuk
     * JTextArea panel kanan — tanpa border ASCII lebar terminal.
     */
    private String buildReceiptText(Transaction trx, User user) {
        String DIV  = "──────────────────────────────────────\n";
        String DIV2 = "══════════════════════════════════════\n";
        StringBuilder sb = new StringBuilder();

        // ── Header ──
        sb.append(DIV2);
        sb.append("   ✅  TRANSAKSI BERHASIL\n");
        sb.append(DIV2).append("\n");

        // ── Struk ──
        sb.append("  📄  STRUK PEMBELIAN\n");
        sb.append(DIV);
        sb.append(String.format("  No. Transaksi%n  %s%n%n", trx.getTransactionId()));
        sb.append(String.format("  Tanggal%n  %s%n%n",
            java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy  HH:mm:ss"))));

        // ── Data User ──
        sb.append(DIV);
        sb.append(String.format("  👤  %s%n", trx.getUser().getUsername()));
        sb.append(String.format("  Game ID  :  %s%n%n", trx.getUser().getGameId()));

        // ── Item ──
        sb.append(DIV);
        sb.append(String.format("  🎮  %s%n", trx.getItem().getItemName()));
        sb.append(String.format("  Kategori :  %s%n%n", trx.getItem().getCategory()));

        // ── Rincian Harga ──
        sb.append(DIV);
        sb.append(String.format("  Harga Item  :  Rp %,.0f%n",  trx.getBaseAmount()));
        sb.append(String.format("  Biaya Admin :  Rp %,.0f%n",  trx.getAdminFee()));
        sb.append(String.format("  TOTAL BAYAR :  Rp %,.0f%n%n", trx.getTotalAmount()));

        // ── Metode Pembayaran ──
        sb.append(DIV);
        sb.append(String.format("  💳  %s%n", trx.getPaymentMethodName()));
        sb.append(String.format("  Status      :  ✅ %s%n%n", trx.getStatus()));

        // ── Riwayat Transaksi ──
        sb.append(DIV2);
        sb.append("  📋  RIWAYAT TRANSAKSI\n");
        sb.append(String.format("  User: %s%n", user.getUsername()));
        sb.append(DIV);

        java.util.List<Transaction> history = user.getTransactionHistory();
        if (history.isEmpty()) {
            sb.append("  Belum ada riwayat.\n");
        } else {
            for (int i = 0; i < history.size(); i++) {
                Transaction t = history.get(i);
                String icon = t.getStatus().equals("SUCCESS") ? "✅" : "❌";
                sb.append(String.format("  %d. %s %s%n", i + 1, icon, t.getItem().getItemName()));
                sb.append(String.format("     Rp %,.0f%n%n", t.getTotalAmount()));
            }
        }
        sb.append(DIV2);
        return sb.toString();
    }

    /** Teks output saat transaksi gagal. */
    private String buildFailedText(Transaction trx) {
        String DIV2 = "══════════════════════════════════════\n";
        String DIV  = "──────────────────────────────────────\n";
        StringBuilder sb = new StringBuilder();
        sb.append(DIV2);
        sb.append("   ❌  TRANSAKSI GAGAL\n");
        sb.append(DIV2).append("\n");
        if (trx != null) {
            sb.append(String.format("  Item    :  %s%n",    trx.getItem().getItemName()));
            sb.append(String.format("  Total   :  Rp %,.0f%n", trx.getTotalAmount()));
            sb.append(String.format("  Metode  :  %s%n%n", trx.getPaymentMethodName()));
            sb.append(DIV);
        }
        sb.append("  Kemungkinan penyebab:\n");
        sb.append("  • Saldo E-Wallet tidak cukup\n");
        sb.append("  • Data pembayaran tidak valid\n");
        sb.append("\n  Silakan coba lagi.\n");
        sb.append(DIV2);
        return sb.toString();
    }

        /** JButton sekunder (border tipis, teks redup). */
    private JButton buildSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_LABEL);
        btn.setBackground(COLOR_BG_CARD);
        btn.setForeground(COLOR_TEXT_DIM);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createLineBorder(COLOR_BORDER, 1));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setForeground(COLOR_ACCENT); }
            @Override public void mouseExited(MouseEvent e)  { btn.setForeground(COLOR_TEXT_DIM); }
        });
        return btn;
    }

}