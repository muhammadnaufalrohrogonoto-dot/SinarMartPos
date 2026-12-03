
package com.sinarmart.view;

import com.sinarmart.model.DataShift;
import com.sinarmart.model.Shift;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.text.NumberFormat;
import java.util.Locale;

public class ShiftFrame extends JFrame {

    private final String namaKasir;

    private JTable tabel;
    private DefaultTableModel model;
    private JLabel labelStatus;

    private final NumberFormat rupiah =
        NumberFormat.getCurrencyInstance(
            new Locale("id", "ID")
        );

    private final DateTimeFormatter formatTanggal =
        DateTimeFormatter.ofPattern(
            "dd-MM-yyyy HH:mm"
        );

    public ShiftFrame(String namaKasir) {

        if (namaKasir == null || namaKasir.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Nama kasir tidak boleh kosong!"
            );
        }

        this.namaKasir = namaKasir.trim();

        setTitle("Sinar Mart POS - Pengelolaan Shift");
        setSize(900, 520);
        setMinimumSize(new Dimension(750, 450));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        buatTampilan();
        tampilkanData();
    }

    private void buatTampilan() {

        setLayout(new BorderLayout(10, 10));

        JLabel judul = new JLabel(
            "PENGELOLAAN SHIFT KASIR",
            SwingConstants.CENTER
        );

        judul.setFont(
            new Font("Arial", Font.BOLD, 22)
        );

        judul.setForeground(new Color(25, 55, 100));

        judul.setBorder(
            BorderFactory.createEmptyBorder(
                15, 10, 10, 10
            )
        );

        labelStatus = new JLabel(
            "", SwingConstants.CENTER
        );

        labelStatus.setFont(
            new Font("Arial", Font.BOLD, 14)
        );

        JPanel bagianAtas = new JPanel(
            new BorderLayout()
        );

        bagianAtas.add(judul, BorderLayout.NORTH);
        bagianAtas.add(labelStatus, BorderLayout.CENTER);

        String[] kolom = {
            "ID Shift",
            "Kasir",
            "Waktu Mulai",
            "Waktu Selesai",
            "Modal Awal",
            "Uang Akhir",
            "Status"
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
        tabel.setFont(new Font("Arial", Font.PLAIN, 12));

        JTableHeader header = tabel.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 12));
        header.setBackground(new Color(25, 55, 100));
        header.setForeground(Color.WHITE);

        tabel.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        JButton buka = new JButton("Buka Shift");
        JButton tutup = new JButton("Tutup Shift");
        JButton refresh = new JButton("Refresh");
        JButton keluar = new JButton("Tutup");

        buka.addActionListener(e -> bukaShift());
        tutup.addActionListener(e -> tutupShift());
        refresh.addActionListener(e -> tampilkanData());
        keluar.addActionListener(e -> dispose());

        JPanel tombol = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 10, 10)
        );

        tombol.add(buka);
        tombol.add(tutup);
        tombol.add(refresh);
        tombol.add(keluar);

        add(bagianAtas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);
        add(tombol, BorderLayout.SOUTH);
    }

    private void tampilkanData() {

        model.setRowCount(0);

        Shift shiftAktif =
            DataShift.getShiftAktif(namaKasir);

        if (shiftAktif != null) {
            labelStatus.setText(
                "Shift aktif: " + shiftAktif.getIdShift()
            );
            labelStatus.setForeground(
                new Color(0, 130, 60)
            );
        } else {
            labelStatus.setText("Tidak ada shift aktif");
            labelStatus.setForeground(
                new Color(180, 40, 40)
            );
        }

        for (Shift shift : DataShift.getDaftarShift()) {

            if (shift.getNamaKasir() == null
                    || !shift.getNamaKasir()
                    .equalsIgnoreCase(namaKasir)) {
                continue;
            }

            String mulai =
                shift.getWaktuMulai() == null
                ? "-"
                : shift.getWaktuMulai().format(formatTanggal);

            String selesai =
                shift.getWaktuSelesai() == null
                ? "-"
                : shift.getWaktuSelesai().format(formatTanggal);

            model.addRow(new Object[]{
                shift.getIdShift(),
                shift.getNamaKasir(),
                mulai,
                selesai,
                rupiah.format(shift.getModalAwal()),
                shift.isAktif()
                    ? "-"
                    : rupiah.format(shift.getUangAkhir()),
                shift.isAktif() ? "Aktif" : "Ditutup"
            });
        }
    }

    private void bukaShift() {

        if (DataShift.getShiftAktif(namaKasir) != null) {
            JOptionPane.showMessageDialog(
                this,
                "Kamu masih memiliki shift aktif!"
            );
            return;
        }

        JTextField modal = new JTextField();

        Object[] form = {
            "Nama Kasir: " + namaKasir,
            "Modal Awal Kas:",
            modal
        };

        int hasil = JOptionPane.showConfirmDialog(
            this,
            form,
            "Buka Shift",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (hasil != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            double uangModal = Double.parseDouble(
                modal.getText().trim()
            );

            DataShift.bukaShift(namaKasir, uangModal);

            tampilkanData();

            JOptionPane.showMessageDialog(
                this,
                "Shift berhasil dibuka!"
            );

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Modal awal harus berupa angka!"
            );

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                this,
                ex.getMessage()
            );

        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(
                this,
                ex.getMessage()
            );
        }
    }

    private void tutupShift() {

        Shift shift =
            DataShift.getShiftAktif(namaKasir);

        if (shift == null) {
            JOptionPane.showMessageDialog(
                this,
                "Tidak ada shift aktif!"
            );
            return;
        }

        JTextField uangAkhir = new JTextField();

        Object[] form = {
            "ID Shift: " + shift.getIdShift(),
            "Modal Awal: "
                + rupiah.format(shift.getModalAwal()),
            "Masukkan jumlah uang kas akhir:",
            uangAkhir
        };

        int hasil = JOptionPane.showConfirmDialog(
            this,
            form,
            "Tutup Shift",
            JOptionPane.OK_CANCEL_OPTION
        );

        if (hasil != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            double jumlahUang = Double.parseDouble(
                uangAkhir.getText().trim()
            );

            DataShift.tutupShift(namaKasir, jumlahUang);

            tampilkanData();

            JOptionPane.showMessageDialog(
                this,
                "Shift berhasil ditutup!\n"
                + "Uang akhir: "
                + rupiah.format(jumlahUang)
            );

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Uang akhir harus berupa angka!"
            );

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                this,
                ex.getMessage()
            );

        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(
                this,
                ex.getMessage()
            );
        }
    }
}
