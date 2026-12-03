
package com.sinarmart.view;

import com.sinarmart.model.JejakPerubahan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class JejakPerubahanFrame extends JFrame {

    private DefaultTableModel model;
    private JTable tabel;

    public JejakPerubahanFrame() {
        setTitle("Sinar Mart POS - Jejak Perubahan");
        setSize(1000, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        buatTampilan();
        tampilkanData();
    }

    private void buatTampilan() {
        setLayout(new BorderLayout(10, 10));

        JLabel judul = new JLabel(
            "JEJAK PERUBAHAN",
            SwingConstants.CENTER
        );

        judul.setFont(new Font("Arial", Font.BOLD, 22));
        judul.setForeground(new Color(25, 55, 100));
        judul.setBorder(
            BorderFactory.createEmptyBorder(15, 10, 15, 10)
        );

        String[] kolom = {
            "Waktu",
            "Pengguna",
            "Aktivitas",
            "Keterangan"
        };

        model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabel = new JTable(model);
        tabel.setRowHeight(28);
        tabel.setFont(new Font("Arial", Font.PLAIN, 12));
        tabel.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 12)
        );

        tabel.setAutoResizeMode(
            JTable.AUTO_RESIZE_LAST_COLUMN
        );

        tabel.getColumnModel().getColumn(0).setPreferredWidth(150);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(130);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(180);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(450);

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(
            BorderFactory.createEmptyBorder(5, 15, 5, 15)
        );

        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> tampilkanData());

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bawah.setBorder(
            BorderFactory.createEmptyBorder(5, 15, 10, 15)
        );
        bawah.add(refresh);

        add(judul, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(bawah, BorderLayout.SOUTH);
    }

    private void tampilkanData() {
        model.setRowCount(0);

        for (JejakPerubahan.Catatan catatan :
                JejakPerubahan.getDaftar()) {

            model.addRow(new Object[]{
                catatan.getWaktu(),
                catatan.getPengguna(),
                catatan.getAktivitas(),
                catatan.getKeterangan()
            });
        }
    }
}
