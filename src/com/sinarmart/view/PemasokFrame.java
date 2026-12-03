
package com.sinarmart.view;

import com.sinarmart.model.DataPemasok;
import com.sinarmart.model.Pemasok;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PemasokFrame extends JFrame {

    private JTable tabel;
    private DefaultTableModel model;

    public PemasokFrame() {
        setTitle("Sinar Mart POS - Data Pemasok");
        setSize(850, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        buatTampilan();
        tampilkanData();
    }

    private void buatTampilan() {
        setLayout(new BorderLayout(10, 10));

        JLabel judul = new JLabel(
            "DATA PEMASOK",
            SwingConstants.CENTER
        );
        judul.setFont(new Font("Arial", Font.BOLD, 22));
        judul.setBorder(
            BorderFactory.createEmptyBorder(15, 10, 15, 10)
        );

        String[] kolom = {
            "Kode", "Nama", "Perusahaan",
            "Telepon", "Alamat"
        };

        model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        tabel = new JTable(model);
        tabel.setRowHeight(25);

        JPanel tombol = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 10, 10)
        );

        JButton tambah = new JButton("Tambah Pemasok");
        JButton edit = new JButton("Edit Pemasok");
        JButton hapus = new JButton("Hapus Pemasok");
        JButton refresh = new JButton("Refresh");
        JButton tutup = new JButton("Tutup");

        tambah.addActionListener(e -> tambahPemasok());
        edit.addActionListener(e -> editPemasok());
        hapus.addActionListener(e -> hapusPemasok());
        refresh.addActionListener(e -> tampilkanData());
        tutup.addActionListener(e -> dispose());

        tombol.add(tambah);
        tombol.add(edit);
        tombol.add(hapus);
        tombol.add(refresh);
        tombol.add(tutup);

        add(judul, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);
    }

    private void tampilkanData() {
        model.setRowCount(0);

        for (Pemasok p : DataPemasok.getDaftarPemasok()) {
            model.addRow(new Object[]{
                p.getKode(),
                p.getNama(),
                p.getNamaPerusahaan(),
                p.getTelepon(),
                p.getAlamat()
            });
        }
    }

    private void tambahPemasok() {
        JTextField kode = new JTextField();
        JTextField nama = new JTextField();
        JTextField perusahaan = new JTextField();
        JTextField telepon = new JTextField();
        JTextField alamat = new JTextField();

        Object[] form = {
            "Kode Pemasok:", kode,
            "Nama:", nama,
            "Nama Perusahaan:", perusahaan,
            "Telepon:", telepon,
            "Alamat:", alamat
        };

        int hasil = JOptionPane.showConfirmDialog(
            this, form, "Tambah Pemasok",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (hasil != JOptionPane.OK_OPTION) {
            return;
        }

        if (kode.getText().trim().isEmpty()
                || nama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "Kode dan nama wajib diisi!"
            );
            return;
        }

        try {
            Pemasok pemasok = new Pemasok(
                kode.getText().trim(),
                nama.getText().trim(),
                perusahaan.getText().trim(),
                telepon.getText().trim(),
                alamat.getText().trim()
            );

            DataPemasok.tambahPemasok(pemasok);
            tampilkanData();

            JOptionPane.showMessageDialog(
                this, "Pemasok berhasil ditambahkan!"
            );

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                this, ex.getMessage()
            );
        }
    }

    private Pemasok getPemasokTerpilih() {
        int baris = tabel.getSelectedRow();

        if (baris == -1) {
            JOptionPane.showMessageDialog(
                this, "Pilih pemasok terlebih dahulu!"
            );
            return null;
        }

        String kode = model.getValueAt(
            baris, 0
        ).toString();

        for (Pemasok p : DataPemasok.getDaftarPemasok()) {
            if (p.getKode().equals(kode)) {
                return p;
            }
        }

        return null;
    }

    private void editPemasok() {
        Pemasok p = getPemasokTerpilih();

        if (p == null) {
            return;
        }

        JTextField nama = new JTextField(p.getNama());
        JTextField perusahaan =
            new JTextField(p.getNamaPerusahaan());
        JTextField telepon =
            new JTextField(p.getTelepon());
        JTextField alamat = new JTextField(p.getAlamat());

        Object[] form = {
            "Nama:", nama,
            "Perusahaan:", perusahaan,
            "Telepon:", telepon,
            "Alamat:", alamat
        };

        int hasil = JOptionPane.showConfirmDialog(
            this, form, "Edit Pemasok",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (hasil == JOptionPane.OK_OPTION) {
            if (nama.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(
                    this, "Nama pemasok wajib diisi!"
                );
                return;
            }

            p.setNama(nama.getText().trim());
            p.setNamaPerusahaan(
                perusahaan.getText().trim()
            );
            p.setTelepon(telepon.getText().trim());
            p.setAlamat(alamat.getText().trim());

            tampilkanData();
        }
    }

    private void hapusPemasok() {
        Pemasok p = getPemasokTerpilih();

        if (p == null) {
            return;
        }

        int hasil = JOptionPane.showConfirmDialog(
            this,
            "Hapus pemasok " + p.getNama() + "?",
            "Konfirmasi",
            JOptionPane.YES_NO_OPTION
        );

        if (hasil == JOptionPane.YES_OPTION) {
            DataPemasok.hapusPemasok(p);
            tampilkanData();
        }
    }
}
