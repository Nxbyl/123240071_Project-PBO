package main;

import view.MainForm;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * ============================================================
 *  Main.java — Entry Point Aplikasi Top-Up Game 2026
 *
 *  File ini hanya bertugas:
 *    1. Memilih Look & Feel (tampilan visual Swing)
 *    2. Menjalankan MainForm di Event Dispatch Thread (EDT)
 *
 *  Semua logika GUI ada di MainForm.java (package view).
 *  Semua logika bisnis ada di package service, model, payment.
 *
 *  Cara menjalankan di NetBeans:
 *    Klik kanan file ini → Run File
 *    atau set sebagai Main Class di Project Properties.
 * ============================================================
 */
public class Main {

    public static void main(String[] args) {
        // ── Set Look & Feel sebelum membuat komponen apapun ──────────
        // Nimbus memberi tampilan lebih modern dari default Metal L&F.
        // Jika tidak tersedia (misal di beberapa JDK), program tetap
        // jalan dengan L&F default — tidak akan crash.
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception ignored) {
            // Biarkan pakai L&F default jika Nimbus tidak ada
        }

        // ── Jalankan GUI di Event Dispatch Thread (EDT) ───────────────
        // Semua operasi Swing WAJIB dijalankan di EDT agar thread-safe.
        // SwingUtilities.invokeLater() adalah cara yang benar untuk ini.
        SwingUtilities.invokeLater(() -> new MainForm());
    }
}