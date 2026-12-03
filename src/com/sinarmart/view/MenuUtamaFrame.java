
package com.sinarmart.view;

import com.sinarmart.model.Pengguna;

import javax.swing.*;
import java.awt.*;

public class MenuUtamaFrame extends JFrame {

    private final Pengguna pengguna;

    private final Color warnaLatar = new Color(245, 247, 250);
    private final Color warnaUtama = new Color(25, 55, 100);

    public MenuUtamaFrame(Pengguna pengguna) {
        this.pengguna = pengguna;

        buatTampilan();

        setTitle("Sinar Mart POS - Menu Utama");
        setSize(850, 650);
        setMinimumSize(new Dimension(650, 500));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private void buatTampilan() {

        JPanel utama = new JPanel(new BorderLayout(15, 20));
        utama.setBorder(
                BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );
        utama.setBackground(warnaLatar);

        // HEADER
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(warnaLatar);

        JLabel judul = new JLabel("SINAR MART POS");
        judul.setFont(new Font("Arial", Font.BOLD, 28));
        judul.setForeground(warnaUtama);
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel deskripsi = new JLabel(
                "Sistem Point of Sale dan Manajemen Toko"
        );
        deskripsi.setFont(new Font("Arial", Font.PLAIN, 13));
        deskripsi.setForeground(Color.GRAY);
        deskripsi.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel info = new JLabel(
                "Login sebagai: " + pengguna.getUsername()
                + "  |  Peran: " + pengguna.getPeran()
        );
        info.setFont(new Font("Arial", Font.BOLD, 14));
        info.setForeground(new Color(60, 70, 85));
        info.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(judul);
        header.add(Box.createVerticalStrut(5));
        header.add(deskripsi);
        header.add(Box.createVerticalStrut(15));
        header.add(info);

        // DAFTAR MENU
        JPanel menu = new JPanel(new GridLayout(0, 2, 15, 15));
        menu.setBackground(warnaLatar);
        menu.setBorder(
                BorderFactory.createEmptyBorder(10, 0, 10, 0)
        );

        tambahMenu(menu, "Transaksi Kasir", "TRANSAKSI");
        tambahMenu(menu, "Kelola Barang", "BARANG");
        tambahMenu(menu, "Kelola Stok", "STOK");
        tambahMenu(menu, "Data Pemasok", "PEMASOK");
        tambahMenu(menu, "Penerimaan Barang", "PENERIMAAN");
        tambahMenu(menu, "Pengelolaan Shift", "SHIFT");
        tambahMenu(menu, "Cetak Struk", "STRUK");
        tambahMenu(menu, "Laporan Penjualan", "LAPORAN");
        tambahMenu(menu, "Retur Barang", "RETUR");
        tambahMenu(menu, "Jejak Perubahan", "AUDIT");
        tambahMenu(menu, "Riwayat Transaksi", "RIWAYAT");

        JScrollPane scrollMenu = new JScrollPane(menu);
        scrollMenu.setBorder(null);
        scrollMenu.getViewport().setBackground(warnaLatar);
        scrollMenu.getVerticalScrollBar().setUnitIncrement(16);

        // FOOTER
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(warnaLatar);

        JLabel keterangan = new JLabel(
                "Sinar Mart POS | Sistem Kasir"
        );
        keterangan.setFont(new Font("Arial", Font.PLAIN, 11));
        keterangan.setForeground(Color.GRAY);

        JButton tombolLogout = new JButton("LOGOUT");
        tombolLogout.setFont(
                new Font("Arial", Font.BOLD, 13)
        );
        tombolLogout.setBackground(new Color(185, 45, 45));
        tombolLogout.setForeground(Color.WHITE);
        tombolLogout.setFocusPainted(false);

        tombolLogout.addActionListener(e -> logout());

        footer.add(keterangan, BorderLayout.WEST);
        footer.add(tombolLogout, BorderLayout.EAST);

        utama.add(header, BorderLayout.NORTH);
        utama.add(scrollMenu, BorderLayout.CENTER);
        utama.add(footer, BorderLayout.SOUTH);

        add(utama);
    }

    private void tambahMenu(
            JPanel panel,
            String nama,
            String hakAkses) {

        if (!pengguna.bolehAkses(hakAkses)) {
            return;
        }

        JButton tombol = new JButton(nama);

        tombol.setFont(new Font("Arial", Font.BOLD, 14));
        tombol.setBackground(Color.WHITE);
        tombol.setForeground(warnaUtama);
        tombol.setFocusPainted(false);
        tombol.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );
        tombol.setPreferredSize(new Dimension(250, 55));

        tombol.addActionListener(
                e -> bukaMenu(hakAkses)
        );

        panel.add(tombol);
    }

    private void bukaMenu(String hakAkses) {

        switch (hakAkses) {

            case "TRANSAKSI":
                new KasirFrame().setVisible(true);
                break;

            case "BARANG":
            case "STOK":
                new BarangFrame().setVisible(true);
                break;

            case "PEMASOK":
                new PemasokFrame().setVisible(true);
                break;

            case "PENERIMAAN":
                new PenerimaanBarangFrame().setVisible(true);
                break;

            case "SHIFT":
                new ShiftFrame(
                        pengguna.getUsername()
                ).setVisible(true);
                break;

            case "STRUK":
                new RiwayatTransaksiFrame().setVisible(true);
                break;

            case "LAPORAN":
                new LaporanPenjualanFrame().setVisible(true);
                break;

            case "RETUR":
                new ReturFrame().setVisible(true);
                break;

            case "AUDIT":
                new JejakPerubahanFrame().setVisible(true);
                break;

            case "RIWAYAT":
                new RiwayatTransaksiFrame().setVisible(true);
                break;

            default:
                JOptionPane.showMessageDialog(
                        this,
                        "Menu belum tersedia.",
                        "Sinar Mart POS",
                        JOptionPane.INFORMATION_MESSAGE
                );
        }
    }

    private void logout() {

        int pilihan = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin logout?",
                "Konfirmasi Logout",
                JOptionPane.YES_NO_OPTION
        );

        if (pilihan == JOptionPane.YES_OPTION) {
            new LoginFrame().setVisible(true);
            dispose();
        }
    }
}
