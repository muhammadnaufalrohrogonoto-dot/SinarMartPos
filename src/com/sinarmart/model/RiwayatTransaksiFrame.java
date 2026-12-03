
package com.sinarmart.view;

import com.sinarmart.model.Transaksi;
import com.sinarmart.model.DetailTransaksi;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class RiwayatTransaksiFrame extends JFrame {

    private JTable tabelTransaksi;
    private DefaultTableModel model;

    private JLabel totalOmzetLabel;
    private JLabel jumlahTransaksiLabel;

    private final NumberFormat rupiah =
            NumberFormat.getCurrencyInstance(
                    new Locale("id", "ID")
            );

    public RiwayatTransaksiFrame() {

        setTitle("Sinar Mart POS - Riwayat Transaksi");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // HEADER
        JLabel judul = new JLabel("RIWAYAT TRANSAKSI");
        judul.setFont(new Font("Arial", Font.BOLD, 25));
        judul.setForeground(Color.WHITE);

        JPanel header = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 20, 18)
        );

        header.setBackground(new Color(30, 60, 110));
        header.add(judul);

        // TABEL TRANSAKSI
        String[] kolom = {
            "No", "Nomor Transaksi",
            "Subtotal", "Diskon", "Total"
        };

        model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelTransaksi = new JTable(model);
        tabelTransaksi.setRowHeight(28);
        tabelTransaksi.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scroll = new JScrollPane(tabelTransaksi);

        JPanel panelTabel = new JPanel(new BorderLayout());
        panelTabel.setBorder(
                BorderFactory.createTitledBorder(
                        "Daftar Transaksi Berhasil"
                )
        );
        panelTabel.add(scroll, BorderLayout.CENTER);

        // INFORMASI OMZET
        totalOmzetLabel = new JLabel("Total Omzet: Rp0");
        jumlahTransaksiLabel =
                new JLabel("Jumlah Transaksi: 0");

        totalOmzetLabel.setFont(
                new Font("Arial", Font.BOLD, 18)
        );

        jumlahTransaksiLabel.setFont(
                new Font("Arial", Font.PLAIN, 15)
        );

        JPanel panelInformasi = new JPanel(
                new GridLayout(2, 1, 5, 5)
        );

        panelInformasi.setBorder(
                BorderFactory.createTitledBorder(
                        "Ringkasan Penjualan"
                )
        );

        panelInformasi.add(totalOmzetLabel);
        panelInformasi.add(jumlahTransaksiLabel);

        // TOMBOL
        JButton detailButton =
                new JButton("Lihat Detail");

        JButton refreshButton =
                new JButton("Refresh");

        JButton tutupButton =
                new JButton("Tutup");

        JPanel panelTombol = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        panelTombol.add(detailButton);
        panelTombol.add(refreshButton);
        panelTombol.add(tutupButton);

        JPanel panelBawah = new JPanel(
                new BorderLayout(10, 10)
        );

        panelBawah.add(panelInformasi, BorderLayout.CENTER);
        panelBawah.add(panelTombol, BorderLayout.SOUTH);

        // LAYOUT UTAMA
        add(header, BorderLayout.NORTH);
        add(panelTabel, BorderLayout.CENTER);
        add(panelBawah, BorderLayout.SOUTH);

        // EVENT
        detailButton.addActionListener(
                e -> lihatDetail()
        );

        refreshButton.addActionListener(
                e -> muatData()
        );

        tutupButton.addActionListener(
                e -> dispose()
        );

        // MUAT DATA AWAL
        muatData();
    }

    // MUAT RIWAYAT TRANSAKSI
    private void muatData() {

        model.setRowCount(0);

        List<Transaksi> daftar =
                com.sinarmart.model.DataTransaksi
                        .getDaftarTransaksi();

        double totalOmzet = 0;
        int nomor = 1;

        for (Transaksi transaksi : daftar) {

            if (!transaksi.isLunas()) {
                continue;
            }

            model.addRow(new Object[]{
                nomor++,
                transaksi.getNomorTransaksi(),
                rupiah.format(transaksi.getSubtotal()),
                rupiah.format(transaksi.getDiskon()),
                rupiah.format(transaksi.getTotal())
            });

            totalOmzet += transaksi.getTotal();
        }

        totalOmzetLabel.setText(
                "Total Omzet: " + rupiah.format(totalOmzet)
        );

        jumlahTransaksiLabel.setText(
                "Jumlah Transaksi: " + (nomor - 1)
        );
    }

    // LIHAT DETAIL TRANSAKSI
    private void lihatDetail() {

        int baris = tabelTransaksi.getSelectedRow();

        if (baris == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih transaksi terlebih dahulu!"
            );
            return;
        }

        String nomorTransaksi =
                model.getValueAt(baris, 1).toString();

        List<Transaksi> daftar =
                com.sinarmart.model.DataTransaksi
                        .getDaftarTransaksi();

        Transaksi transaksiDipilih = null;

        for (Transaksi transaksi : daftar) {

            if (transaksi.getNomorTransaksi()
                    .equals(nomorTransaksi)) {

                transaksiDipilih = transaksi;
                break;
            }
        }

        if (transaksiDipilih == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Data transaksi tidak ditemukan!"
            );
            return;
        }

        StringBuilder isi = new StringBuilder();

        isi.append("NOMOR TRANSAKSI: ")
                .append(transaksiDipilih.getNomorTransaksi())
                .append("\n\n");

        isi.append("DAFTAR BARANG\n");
        isi.append("----------------------------------------\n");

        for (DetailTransaksi detail :
                transaksiDipilih.getDaftarDetail()) {

            isi.append(detail.getBarang().getNama())
                    .append("\n");

            isi.append("Jumlah: ")
                    .append(detail.getJumlah())
                    .append("\n");

            isi.append("Harga: ")
                    .append(rupiah.format(
                            detail.getHargaSaatTransaksi()
                    ))
                    .append("\n");

            isi.append("Subtotal: ")
                    .append(rupiah.format(
                            detail.hitungSubtotal()
                    ))
                    .append("\n");

            isi.append("----------------------------------------\n");
        }

        isi.append("Subtotal: ")
                .append(rupiah.format(
                        transaksiDipilih.getSubtotal()
                ))
                .append("\n");

        isi.append("Diskon: ")
                .append(rupiah.format(
                        transaksiDipilih.getDiskon()
                ))
                .append("\n");

        isi.append("TOTAL: ")
                .append(rupiah.format(
                        transaksiDipilih.getTotal()
                ));

        JTextArea area = new JTextArea(isi.toString(), 20, 40);
        area.setEditable(false);
        area.setFont(
                new Font("Monospaced", Font.PLAIN, 13)
        );

        JOptionPane.showMessageDialog(
                this,
                new JScrollPane(area),
                "Detail Transaksi",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
