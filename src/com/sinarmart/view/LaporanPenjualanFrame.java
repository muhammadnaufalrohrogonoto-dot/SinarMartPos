
package com.sinarmart.view;

import com.sinarmart.model.DataTransaksi;
import com.sinarmart.model.Transaksi;
import com.sinarmart.model.DetailTransaksi;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.List;

public class LaporanPenjualanFrame extends JFrame {

    private JTable tabel;
    private DefaultTableModel model;

    private JLabel labelJumlah;
    private JLabel labelOmzet;
    private JLabel labelDiskon;

    private final NumberFormat rupiah =
        NumberFormat.getCurrencyInstance(
            new Locale("id", "ID")
        );

    public LaporanPenjualanFrame() {
        setTitle("Sinar Mart POS - Laporan Penjualan");
        setSize(900, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        buatTampilan();
        tampilkanData();
    }

    private void buatTampilan() {
        setLayout(new BorderLayout(10, 10));

        JLabel judul = new JLabel(
            "LAPORAN PENJUALAN",
            SwingConstants.CENTER
        );

        judul.setFont(new Font("Arial", Font.BOLD, 24));
        judul.setForeground(new Color(25, 55, 100));
        judul.setBorder(
            BorderFactory.createEmptyBorder(15, 10, 15, 10)
        );

        JPanel ringkasan = new JPanel(
            new GridLayout(1, 3, 15, 15)
        );

        ringkasan.setBorder(
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        );

        labelJumlah = new JLabel("Transaksi: 0");
        labelOmzet = new JLabel("Omzet: Rp 0");
        labelDiskon = new JLabel("Diskon: Rp 0");

        labelJumlah.setFont(new Font("Arial", Font.BOLD, 16));
        labelOmzet.setFont(new Font("Arial", Font.BOLD, 16));
        labelDiskon.setFont(new Font("Arial", Font.BOLD, 16));

        ringkasan.add(labelJumlah);
        ringkasan.add(labelOmzet);
        ringkasan.add(labelDiskon);

        JPanel bagianAtas = new JPanel(
            new BorderLayout()
        );

        bagianAtas.add(judul, BorderLayout.NORTH);
        bagianAtas.add(ringkasan, BorderLayout.CENTER);

        String[] kolom = {
            "No", "Nomor Transaksi",
            "Subtotal", "Diskon", "Total"
        };

        model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        tabel = new JTable(model);
        tabel.setRowHeight(25);

        JButton tombolDetail =
            new JButton("Lihat Detail Transaksi");

        JButton tombolRefresh =
            new JButton("Refresh");

        JButton tombolTutup =
            new JButton("Tutup");

        tombolDetail.addActionListener(
            e -> lihatDetail()
        );

        tombolRefresh.addActionListener(
            e -> tampilkanData()
        );

        tombolTutup.addActionListener(
            e -> dispose()
        );

        JPanel tombol = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 10, 10)
        );

        tombol.add(tombolDetail);
        tombol.add(tombolRefresh);
        tombol.add(tombolTutup);

        add(bagianAtas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);
    }

    private void tampilkanData() {
        model.setRowCount(0);

        List<Transaksi> daftar =
            DataTransaksi.getDaftarTransaksi();

        int jumlahTransaksi = 0;
        double totalOmzet = 0;
        double totalDiskon = 0;

        for (Transaksi transaksi : daftar) {
            if (!transaksi.isLunas()) {
                continue;
            }

            jumlahTransaksi++;

            totalOmzet += transaksi.getTotal();
            totalDiskon += transaksi.getDiskon();

            model.addRow(new Object[]{
                jumlahTransaksi,
                transaksi.getNomorTransaksi(),
                rupiah.format(transaksi.getSubtotal()),
                rupiah.format(transaksi.getDiskon()),
                rupiah.format(transaksi.getTotal())
            });
        }

        labelJumlah.setText(
            "Jumlah Transaksi: " + jumlahTransaksi
        );

        labelOmzet.setText(
            "Total Omzet: " + rupiah.format(totalOmzet)
        );

        labelDiskon.setText(
            "Total Diskon: " + rupiah.format(totalDiskon)
        );
    }

    private void lihatDetail() {
        int baris = tabel.getSelectedRow();

        if (baris == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Pilih transaksi terlebih dahulu!"
            );
            return;
        }

        String nomorTransaksi =
            model.getValueAt(baris, 1).toString();

        for (Transaksi transaksi :
                DataTransaksi.getDaftarTransaksi()) {

            if (transaksi.getNomorTransaksi()
                    .equals(nomorTransaksi)) {

                StringBuilder detail = new StringBuilder();

                detail.append(
                    "Nomor Transaksi: "
                ).append(
                    transaksi.getNomorTransaksi()
                ).append("\n\n");

                for (DetailTransaksi item :
                        transaksi.getDaftarDetail()) {

                    detail.append(
                        item.getBarang().getNama()
                    ).append("\n");

                    detail.append("Jumlah: ")
                        .append(item.getJumlah())
                        .append("\n");

                    detail.append("Harga: ")
                        .append(
                            rupiah.format(
                                item.getHargaSaatTransaksi()
                            )
                        ).append("\n");

                    detail.append("Subtotal: ")
                        .append(
                            rupiah.format(
                                item.hitungSubtotal()
                            )
                        ).append("\n\n");
                }

                detail.append("Subtotal: ")
                    .append(
                        rupiah.format(
                            transaksi.getSubtotal()
                        )
                    ).append("\n");

                detail.append("Diskon: ")
                    .append(
                        rupiah.format(
                            transaksi.getDiskon()
                        )
                    ).append("\n");

                detail.append("Total: ")
                    .append(
                        rupiah.format(
                            transaksi.getTotal()
                        )
                    );

                JTextArea area = new JTextArea(
                    detail.toString()
                );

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

                return;
            }
        }

        JOptionPane.showMessageDialog(
            this,
            "Data transaksi tidak ditemukan!"
        );
    }
}
