
package com.sinarmart.view;

import com.sinarmart.model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ReturFrame extends JFrame {

    private JTextField nomorTransaksi;
    private JComboBox<String> comboBarang;
    private JTextField jumlah;
    private JTextField alasan;

    private JTable tabel;
    private DefaultTableModel model;

    private List<DetailTransaksi> daftarDetail;

    private final NumberFormat rupiah =
        NumberFormat.getCurrencyInstance(
            new Locale("id", "ID")
        );

    public ReturFrame() {
        setTitle("Sinar Mart POS - Retur Barang");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        buatTampilan();
        tampilkanData();
    }

    private void buatTampilan() {
        setLayout(new BorderLayout(10, 10));

        JLabel judul = new JLabel(
            "RETUR BARANG",
            SwingConstants.CENTER
        );

        judul.setFont(new Font("Arial", Font.BOLD, 22));
        judul.setForeground(new Color(25, 55, 100));
        judul.setBorder(
            BorderFactory.createEmptyBorder(15, 10, 10, 10)
        );

        JPanel panelAtas = new JPanel(new BorderLayout());
        panelAtas.add(judul, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));
        form.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(5, 20, 15, 20),
                BorderFactory.createTitledBorder("Form Retur")
            )
        );

        nomorTransaksi = new JTextField();
        comboBarang = new JComboBox<>();
        jumlah = new JTextField();
        alasan = new JTextField();

        JButton cari = new JButton("Cari Transaksi");
        JButton simpan = new JButton("Proses Retur");

        form.add(new JLabel("Nomor Transaksi:"));
        form.add(nomorTransaksi);

        form.add(new JLabel("Barang:"));
        form.add(comboBarang);

        form.add(new JLabel("Jumlah Retur:"));
        form.add(jumlah);

        form.add(new JLabel("Alasan Retur:"));
        form.add(alasan);

        form.add(cari);
        form.add(simpan);

        cari.addActionListener(e -> cariTransaksi());
        simpan.addActionListener(e -> prosesRetur());

        panelAtas.add(form, BorderLayout.CENTER);

        String[] kolom = {
            "No. Retur",
            "No. Transaksi",
            "Kode Barang",
            "Nama Barang",
            "Jumlah",
            "Alasan",
            "Tanggal"
        };

        model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        tabel = new JTable(model);
        tabel.setRowHeight(25);
        tabel.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 12)
        );

        JScrollPane scrollTabel = new JScrollPane(tabel);
        scrollTabel.setBorder(
            BorderFactory.createTitledBorder("Riwayat Retur")
        );

        add(panelAtas, BorderLayout.NORTH);
        add(scrollTabel, BorderLayout.CENTER);
    }

    private void cariTransaksi() {
        comboBarang.removeAllItems();
        daftarDetail = null;

        String nomor = nomorTransaksi.getText().trim();

        if (nomor.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Masukkan nomor transaksi terlebih dahulu!"
            );
            return;
        }

        Transaksi transaksi = null;

        for (Transaksi t : DataTransaksi.getDaftarTransaksi()) {
            if (t.getNomorTransaksi().equalsIgnoreCase(nomor)) {
                transaksi = t;
                break;
            }
        }

        if (transaksi == null || !transaksi.isLunas()) {
            JOptionPane.showMessageDialog(
                this,
                "Transaksi tidak ditemukan atau belum lunas!"
            );
            return;
        }

        daftarDetail = transaksi.getDaftarDetail();

        if (daftarDetail == null || daftarDetail.isEmpty()) {
            daftarDetail = null;

            JOptionPane.showMessageDialog(
                this,
                "Transaksi tidak memiliki detail barang!"
            );
            return;
        }

        for (DetailTransaksi detail : daftarDetail) {
            comboBarang.addItem(
                detail.getBarang().getKode()
                + " - "
                + detail.getBarang().getNama()
            );
        }

        JOptionPane.showMessageDialog(
            this,
            "Transaksi berhasil ditemukan!"
        );
    }

    private void prosesRetur() {
        if (daftarDetail == null
                || comboBarang.getSelectedIndex() == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Cari transaksi terlebih dahulu!"
            );
            return;
        }

        String nomor = nomorTransaksi.getText().trim();
        String alasanRetur = alasan.getText().trim();

        if (alasanRetur.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Alasan retur wajib diisi!"
            );
            return;
        }

        try {
            int index = comboBarang.getSelectedIndex();
            DetailTransaksi detail = daftarDetail.get(index);

            int qty = Integer.parseInt(jumlah.getText().trim());

            if (qty <= 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "Jumlah retur harus lebih dari 0!"
                );
                return;
            }

            int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin memproses retur barang ini?",
                "Konfirmasi Retur",
                JOptionPane.YES_NO_OPTION
            );

            if (konfirmasi != JOptionPane.YES_OPTION) {
                return;
            }

            DataRetur.prosesRetur(
                nomor,
                detail.getBarang().getKode(),
                qty,
                alasanRetur
            );

            tampilkanData();

            jumlah.setText("");
            alasan.setText("");

            JOptionPane.showMessageDialog(
                this,
                "Retur berhasil dicatat!\n"
                + "Stok barang telah bertambah."
            );

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Jumlah retur harus berupa angka!"
            );

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                this,
                ex.getMessage()
            );
        }
    }

    private void tampilkanData() {
        model.setRowCount(0);

        for (DataRetur.CatatanRetur retur :
                DataRetur.getDaftarRetur()) {

            model.addRow(new Object[]{
                retur.getNomorRetur(),
                retur.getNomorTransaksi(),
                retur.getKodeBarang(),
                retur.getNamaBarang(),
                retur.getJumlah(),
                retur.getAlasan(),
                retur.getTanggal()
            });
        }
    }
}
