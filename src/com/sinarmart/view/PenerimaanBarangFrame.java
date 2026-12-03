
package com.sinarmart.view;

import com.sinarmart.model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;

public class PenerimaanBarangFrame extends JFrame {

    private JComboBox<Pemasok> comboPemasok;
    private JComboBox<Barang> comboBarang;

    private JTextField jumlah;
    private JTextField hargaBeli;

    private JTable tabel;
    private DefaultTableModel model;

    private final NumberFormat rupiah =
        NumberFormat.getCurrencyInstance(
            new Locale("id", "ID")
        );

    public PenerimaanBarangFrame() {

        setTitle("Sinar Mart POS - Penerimaan Barang");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        buatTampilan();
        isiCombo();
        tampilkanData();
    }

    private void buatTampilan() {

        setLayout(new BorderLayout(10, 10));

        JLabel judul = new JLabel(
            "PENERIMAAN BARANG",
            SwingConstants.CENTER
        );

        judul.setFont(
            new Font("Arial", Font.BOLD, 24)
        );

        judul.setForeground(new Color(30, 60, 110));

        judul.setBorder(
            BorderFactory.createEmptyBorder(15, 10, 10, 10)
        );

        JPanel form = new JPanel(
            new GridLayout(4, 2, 10, 10)
        );

        form.setBorder(
            BorderFactory.createTitledBorder(
                "Form Penerimaan Barang"
            )
        );

        comboPemasok = new JComboBox<>();
        comboBarang = new JComboBox<>();

        jumlah = new JTextField();
        hargaBeli = new JTextField();

        form.add(new JLabel("Pemasok:"));
        form.add(comboPemasok);

        form.add(new JLabel("Barang:"));
        form.add(comboBarang);

        form.add(new JLabel("Jumlah Diterima:"));
        form.add(jumlah);

        form.add(new JLabel("Harga Beli per Unit:"));
        form.add(hargaBeli);

        JButton simpan = new JButton("Simpan Penerimaan");
        JButton refresh = new JButton("Refresh Data");

        simpan.setBackground(new Color(37, 99, 235));
        simpan.setForeground(Color.WHITE);

        refresh.setBackground(new Color(22, 163, 74));
        refresh.setForeground(Color.WHITE);

        JPanel panelTombol = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        panelTombol.add(refresh);
        panelTombol.add(simpan);

        JPanel panelForm = new JPanel(
            new BorderLayout(5, 10)
        );

        panelForm.setBorder(
            BorderFactory.createEmptyBorder(5, 20, 10, 20)
        );

        panelForm.add(form, BorderLayout.CENTER);
        panelForm.add(panelTombol, BorderLayout.SOUTH);

        String[] kolom = {
            "No. Penerimaan",
            "Tanggal",
            "Pemasok",
            "Barang",
            "Jumlah",
            "Harga Beli",
            "Total"
        };

        model = new DefaultTableModel(kolom, 0) {

            @Override
            public boolean isCellEditable(
                    int row, int column) {
                return false;
            }
        };

        tabel = new JTable(model);
        tabel.setRowHeight(28);
        tabel.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scroll = new JScrollPane(tabel);

        JPanel panelRiwayat = new JPanel(
            new BorderLayout()
        );

        panelRiwayat.setBorder(
            BorderFactory.createTitledBorder(
                "Riwayat Penerimaan Barang"
            )
        );

        panelRiwayat.add(scroll, BorderLayout.CENTER);

        JPanel panelAtas = new JPanel(
            new BorderLayout()
        );

        panelAtas.add(judul, BorderLayout.NORTH);
        panelAtas.add(panelForm, BorderLayout.CENTER);

        add(panelAtas, BorderLayout.NORTH);
        add(panelRiwayat, BorderLayout.CENTER);

        simpan.addActionListener(
            e -> simpanPenerimaan()
        );

        refresh.addActionListener(e -> {
            isiCombo();
            tampilkanData();

            JOptionPane.showMessageDialog(
                this,
                "Data berhasil diperbarui!"
            );
        });
    }

    private void isiCombo() {

        comboPemasok.removeAllItems();
        comboBarang.removeAllItems();

        for (Pemasok pemasok :
                DataPemasok.getDaftarPemasok()) {

            comboPemasok.addItem(pemasok);
        }

        for (Barang barang :
                DataToko.getDaftarBarang()) {

            if (barang.isAktif()) {
                comboBarang.addItem(barang);
            }
        }
    }

    private void simpanPenerimaan() {

        try {

            Pemasok pemasok =
                (Pemasok) comboPemasok.getSelectedItem();

            Barang barang =
                (Barang) comboBarang.getSelectedItem();

            if (pemasok == null || barang == null) {
                throw new IllegalArgumentException(
                    "Pilih pemasok dan barang terlebih dahulu!"
                );
            }

            if (jumlah.getText().trim().isEmpty()
                    || hargaBeli.getText().trim().isEmpty()) {

                throw new IllegalArgumentException(
                    "Jumlah dan harga beli wajib diisi!"
                );
            }

            int qty = Integer.parseInt(
                jumlah.getText().trim()
            );

            double harga = Double.parseDouble(
                hargaBeli.getText().trim()
            );

            if (qty <= 0 || harga <= 0) {
                throw new IllegalArgumentException(
                    "Jumlah dan harga beli harus lebih dari 0!"
                );
            }

            int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Pemasok: " + pemasok.getNama()
                + "\nBarang: " + barang.getNama()
                + "\nJumlah: " + qty
                + "\nHarga per unit: " + rupiah.format(harga)
                + "\nTotal: " + rupiah.format(qty * harga)
                + "\n\nSimpan penerimaan barang?",
                "Konfirmasi Penerimaan",
                JOptionPane.YES_NO_OPTION
            );

            if (konfirmasi != JOptionPane.YES_OPTION) {
                return;
            }

            DataPenerimaan.terimaBarang(
                pemasok,
                barang,
                qty,
                harga
            );

            tampilkanData();
            isiCombo();

            jumlah.setText("");
            hargaBeli.setText("");

            JOptionPane.showMessageDialog(
                this,
                "Penerimaan berhasil disimpan!\n"
                + "Stok barang telah diperbarui.",
                "Berhasil",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Jumlah harus berupa bilangan bulat dan harga harus berupa angka!",
                "Kesalahan Input",
                JOptionPane.ERROR_MESSAGE
            );

        } catch (IllegalArgumentException
                | IllegalStateException ex) {

            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );

        } catch (RuntimeException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Gagal menyimpan penerimaan: "
                + ex.getMessage(),
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void tampilkanData() {

        model.setRowCount(0);

        for (PenerimaanBarang penerimaan :
                DataPenerimaan.getDaftarPenerimaan()) {

            model.addRow(new Object[]{
                penerimaan.getNomorPenerimaan(),
                penerimaan.getTanggal(),
                penerimaan.getPemasok().getNama(),
                penerimaan.getBarang().getNama(),
                penerimaan.getJumlah(),
                rupiah.format(
                    penerimaan.getHargaBeli()
                ),
                rupiah.format(
                    penerimaan.getTotal()
                )
            });
        }
    }
}
