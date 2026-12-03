
package com.sinarmart.view;

import com.sinarmart.model.Barang;
import com.sinarmart.model.DataToko;
import com.sinarmart.model.JejakPerubahan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class BarangFrame extends JFrame {

    private JTable tabelBarang;
    private DefaultTableModel model;

    private List<Barang> daftarBarang;

    private final NumberFormat rupiah =
        NumberFormat.getCurrencyInstance(
            new Locale("id", "ID")
        );

    public BarangFrame() {

        setTitle("Sinar Mart POS - Kelola Barang");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        buatTampilan();
        tampilkanBarang();
    }

    private void buatTampilan() {

        JPanel utama = new JPanel(new BorderLayout(10, 10));
        utama.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );
        utama.setBackground(new Color(245, 247, 250));

        JLabel judul = new JLabel("KELOLA BARANG");
        judul.setFont(new Font("Arial", Font.BOLD, 25));
        judul.setForeground(new Color(30, 60, 110));

        JLabel subjudul = new JLabel(
            "Tambah, edit, dan kelola stok barang Sinar Mart"
        );

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(new Color(245, 247, 250));

        header.add(judul);
        header.add(Box.createVerticalStrut(5));
        header.add(subjudul);

        String[] kolom = {
            "Kode", "Nama Barang", "Kategori", "Satuan",
            "Harga Beli", "Harga Jual", "Stok",
            "Stok Minimum", "Status"
        };

        model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelBarang = new JTable(model);
        tabelBarang.setRowHeight(28);
        tabelBarang.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scroll = new JScrollPane(tabelBarang);

        JPanel panelTabel = new JPanel(new BorderLayout());
        panelTabel.setBorder(
            BorderFactory.createTitledBorder("Data Barang")
        );
        panelTabel.add(scroll, BorderLayout.CENTER);

        JButton tambahButton = new JButton("Tambah Barang");
        JButton editButton = new JButton("Edit Barang");
        JButton nonaktifButton = new JButton("Nonaktifkan Barang");
        JButton refreshButton = new JButton("Refresh");

        tambahButton.setBackground(new Color(37, 99, 235));
        tambahButton.setForeground(Color.WHITE);

        editButton.setBackground(new Color(22, 163, 74));
        editButton.setForeground(Color.WHITE);

        nonaktifButton.setBackground(new Color(185, 45, 45));
        nonaktifButton.setForeground(Color.WHITE);

        JPanel panelTombol = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );
        panelTombol.setBackground(new Color(245, 247, 250));

        panelTombol.add(refreshButton);
        panelTombol.add(tambahButton);
        panelTombol.add(editButton);
        panelTombol.add(nonaktifButton);

        utama.add(header, BorderLayout.NORTH);
        utama.add(panelTabel, BorderLayout.CENTER);
        utama.add(panelTombol, BorderLayout.SOUTH);

        add(utama);

        tambahButton.addActionListener(e -> tambahBarang());
        editButton.addActionListener(e -> editBarang());
        nonaktifButton.addActionListener(e -> nonaktifkanBarang());
        refreshButton.addActionListener(e -> tampilkanBarang());
    }

    private void tampilkanBarang() {

        daftarBarang = DataToko.getDaftarBarang();

        model.setRowCount(0);

        for (Barang barang : daftarBarang) {

            model.addRow(new Object[]{
                barang.getKode(),
                barang.getNama(),
                barang.getKategori(),
                barang.getSatuan(),
                rupiah.format(barang.getHargaBeli()),
                rupiah.format(barang.getHargaJual()),
                barang.getStok(),
                barang.getStokMinimum(),
                barang.isAktif() ? "Aktif" : "Nonaktif"
            });
        }
    }

    private void tambahBarang() {

        JTextField kode = new JTextField();
        JTextField nama = new JTextField();
        JTextField kategori = new JTextField();
        JTextField satuan = new JTextField();
        JTextField hargaBeli = new JTextField();
        JTextField hargaJual = new JTextField();
        JTextField stok = new JTextField();
        JTextField stokMinimum = new JTextField();

        Object[] form = {
            "Kode Barang:", kode,
            "Nama Barang:", nama,
            "Kategori:", kategori,
            "Satuan:", satuan,
            "Harga Beli:", hargaBeli,
            "Harga Jual:", hargaJual,
            "Stok:", stok,
            "Stok Minimum:", stokMinimum
        };

        int hasil = JOptionPane.showConfirmDialog(
            this,
            form,
            "Tambah Barang Baru",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (hasil != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            if (kode.getText().trim().isEmpty()
                    || nama.getText().trim().isEmpty()
                    || kategori.getText().trim().isEmpty()
                    || satuan.getText().trim().isEmpty()) {

                throw new IllegalArgumentException(
                    "Semua data wajib diisi!"
                );
            }

            double beli = Double.parseDouble(
                hargaBeli.getText().trim()
            );

            double jual = Double.parseDouble(
                hargaJual.getText().trim()
            );

            int jumlahStok = Integer.parseInt(
                stok.getText().trim()
            );

            int minimum = Integer.parseInt(
                stokMinimum.getText().trim()
            );

            validasiAngka(beli, jual, jumlahStok, minimum);

            Barang barang = new Barang(
                kode.getText().trim(),
                nama.getText().trim(),
                kategori.getText().trim(),
                satuan.getText().trim(),
                beli,
                jual,
                jumlahStok,
                minimum
            );

            DataToko.tambahBarang(barang);

            tampilkanBarang();

            JOptionPane.showMessageDialog(
                this,
                "Barang berhasil ditambahkan!"
            );

        } catch (NumberFormatException ex) {

            tampilkanError(
                "Harga dan stok harus berupa angka!"
            );

        } catch (IllegalArgumentException
                | IllegalStateException ex) {

            tampilkanError(ex.getMessage());

        } catch (RuntimeException ex) {

            tampilkanError(
                "Gagal menyimpan barang: " + ex.getMessage()
            );
        }
    }

    private void editBarang() {

        int baris = tabelBarang.getSelectedRow();

        if (baris == -1) {
            tampilkanError("Pilih barang yang ingin diedit!");
            return;
        }

        int indeks = tabelBarang.convertRowIndexToModel(baris);
        Barang barang = daftarBarang.get(indeks);

        if (!barang.isAktif()) {
            tampilkanError("Barang nonaktif tidak dapat diedit!");
            return;
        }

        String namaLama = barang.getNama();
        String kategoriLama = barang.getKategori();
        String satuanLama = barang.getSatuan();

        double beliLama = barang.getHargaBeli();
        double jualLama = barang.getHargaJual();

        int stokLama = barang.getStok();
        int minimumLama = barang.getStokMinimum();

        JTextField nama = new JTextField(namaLama);
        JTextField kategori = new JTextField(kategoriLama);
        JTextField satuan = new JTextField(satuanLama);

        JTextField hargaBeli = new JTextField(
            String.valueOf((long) beliLama)
        );

        JTextField hargaJual = new JTextField(
            String.valueOf((long) jualLama)
        );

        JTextField stok = new JTextField(
            String.valueOf(stokLama)
        );

        JTextField minimum = new JTextField(
            String.valueOf(minimumLama)
        );

        Object[] form = {
            "Nama Barang:", nama,
            "Kategori:", kategori,
            "Satuan:", satuan,
            "Harga Beli:", hargaBeli,
            "Harga Jual:", hargaJual,
            "Stok:", stok,
            "Stok Minimum:", minimum
        };

        int hasil = JOptionPane.showConfirmDialog(
            this,
            form,
            "Edit Barang",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (hasil != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            if (nama.getText().trim().isEmpty()
                    || kategori.getText().trim().isEmpty()
                    || satuan.getText().trim().isEmpty()) {

                throw new IllegalArgumentException(
                    "Data tidak boleh kosong!"
                );
            }

            double beli = Double.parseDouble(
                hargaBeli.getText().trim()
            );

            double jual = Double.parseDouble(
                hargaJual.getText().trim()
            );

            int jumlahStok = Integer.parseInt(
                stok.getText().trim()
            );

            int stokMin = Integer.parseInt(
                minimum.getText().trim()
            );

            validasiAngka(beli, jual, jumlahStok, stokMin);

            barang.setNama(nama.getText().trim());
            barang.setKategori(kategori.getText().trim());
            barang.setSatuan(satuan.getText().trim());
            barang.setHargaBeli(beli);
            barang.setHargaJual(jual);
            barang.setStok(jumlahStok);
            barang.setStokMinimum(stokMin);

            try {

                DataToko.simpanData();

                JejakPerubahan.catat(
                    "Sistem",
                    "Edit Barang",
                    barang.getKode() + " - " + barang.getNama()
                );

            } catch (RuntimeException ex) {

                barang.setNama(namaLama);
                barang.setKategori(kategoriLama);
                barang.setSatuan(satuanLama);
                barang.setHargaBeli(beliLama);
                barang.setHargaJual(jualLama);
                barang.setStok(stokLama);
                barang.setStokMinimum(minimumLama);

                throw ex;
            }

            tampilkanBarang();

            JOptionPane.showMessageDialog(
                this,
                "Data barang berhasil diperbarui!"
            );

        } catch (NumberFormatException ex) {

            tampilkanError(
                "Harga dan stok harus berupa angka!"
            );

        } catch (IllegalArgumentException
                | IllegalStateException ex) {

            tampilkanError(ex.getMessage());

        } catch (RuntimeException ex) {

            tampilkanError(
                "Gagal menyimpan perubahan: " + ex.getMessage()
            );
        }
    }

    private void nonaktifkanBarang() {

        int baris = tabelBarang.getSelectedRow();

        if (baris == -1) {
            tampilkanError("Pilih barang terlebih dahulu!");
            return;
        }

        int indeks = tabelBarang.convertRowIndexToModel(baris);
        Barang barang = daftarBarang.get(indeks);

        if (!barang.isAktif()) {
            tampilkanError("Barang sudah nonaktif!");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Nonaktifkan barang " + barang.getNama() + "?",
            "Konfirmasi",
            JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            barang.nonaktifkan();

            try {

                DataToko.simpanData();

                JejakPerubahan.catat(
                    "Sistem",
                    "Nonaktifkan Barang",
                    barang.getKode() + " - " + barang.getNama()
                );

            } catch (RuntimeException ex) {
                throw ex;
            }

            tampilkanBarang();

            JOptionPane.showMessageDialog(
                this,
                "Barang berhasil dinonaktifkan!"
            );

        } catch (RuntimeException ex) {

            tampilkanError(
                "Gagal menyimpan perubahan: " + ex.getMessage()
            );
        }
    }

    private void validasiAngka(
            double beli,
            double jual,
            int stok,
            int minimum) {

        if (beli < 0 || jual < 0 || stok < 0 || minimum < 0) {
            throw new IllegalArgumentException(
                "Harga dan stok tidak boleh negatif!"
            );
        }

        if (jual < beli) {
            throw new IllegalArgumentException(
                "Harga jual tidak boleh lebih rendah dari harga beli!"
            );
        }
    }

    private void tampilkanError(String pesan) {

        JOptionPane.showMessageDialog(
            this,
            pesan,
            "Peringatan",
            JOptionPane.WARNING_MESSAGE
        );
    }
}
