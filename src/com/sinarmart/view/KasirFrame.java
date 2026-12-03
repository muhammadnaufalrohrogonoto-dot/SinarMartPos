
package com.sinarmart.view;

import com.sinarmart.model.Barang;
import com.sinarmart.model.Transaksi;
import com.sinarmart.model.Tunai;
import com.sinarmart.model.NonTunai;
import com.sinarmart.model.Struk;
import com.sinarmart.model.DetailTransaksi;
import com.sinarmart.model.DataToko;
import com.sinarmart.model.DataTransaksi;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class KasirFrame extends JFrame {

    private JTable tabelBarang;
    private JTable tabelKeranjang;

    private DefaultTableModel modelBarang;
    private DefaultTableModel modelKeranjang;

    private JLabel subtotalLabel;
    private JLabel diskonLabel;
    private JLabel totalLabel;

    private List<Barang> daftarBarang;

    private Transaksi transaksi = new Transaksi();

    private final NumberFormat rupiah =
        NumberFormat.getCurrencyInstance(
            new Locale("id", "ID")
        );

    public KasirFrame() {
        setTitle("Sinar Mart POS - Aplikasi Kasir");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        buatTampilan();
        perbaruiTabelStok();
    }

    private void buatTampilan() {

        setLayout(new BorderLayout());

        JLabel judul = new JLabel("SINAR MART POS");
        judul.setFont(new Font("Arial", Font.BOLD, 26));
        judul.setForeground(Color.WHITE);

        JPanel header = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 20, 18)
        );

        header.setBackground(new Color(30, 60, 110));
        header.add(judul);

        String[] kolomBarang = {
            "Kode", "Nama Barang", "Harga", "Stok"
        };

        modelBarang = new DefaultTableModel(kolomBarang, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelBarang = new JTable(modelBarang);
        tabelBarang.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        JTextField cariBarang = new JTextField();
        cariBarang.setToolTipText("Cari nama atau kode barang");

        TableRowSorter<DefaultTableModel> sorter =
            new TableRowSorter<>(modelBarang);

        tabelBarang.setRowSorter(sorter);

        cariBarang.getDocument().addDocumentListener(
            new DocumentListener() {

                private void cari() {
                    String teks = cariBarang.getText().trim();

                    if (teks.isEmpty()) {
                        sorter.setRowFilter(null);
                    } else {
                        sorter.setRowFilter(
                            RowFilter.regexFilter(
                                "(?i)" +
                                java.util.regex.Pattern.quote(teks)
                            )
                        );
                    }
                }

                @Override
                public void insertUpdate(DocumentEvent e) {
                    cari();
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    cari();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    cari();
                }
            }
        );

        JPanel panelBarang = new JPanel(
            new BorderLayout(5, 10)
        );

        panelBarang.setBorder(
            BorderFactory.createTitledBorder("Daftar Barang")
        );

        panelBarang.add(cariBarang, BorderLayout.NORTH);
        panelBarang.add(
            new JScrollPane(tabelBarang),
            BorderLayout.CENTER
        );

        String[] kolomKeranjang = {
            "Kode", "Nama Barang", "Harga", "Jumlah", "Subtotal"
        };

        modelKeranjang = new DefaultTableModel(
            kolomKeranjang, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelKeranjang = new JTable(modelKeranjang);
        tabelKeranjang.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        JPanel panelKeranjang = new JPanel(
            new BorderLayout()
        );

        panelKeranjang.setBorder(
            BorderFactory.createTitledBorder("Keranjang Belanja")
        );

        panelKeranjang.add(
            new JScrollPane(tabelKeranjang),
            BorderLayout.CENTER
        );

        JButton tambahButton = new JButton("Tambah ke Keranjang");
        JButton hapusButton = new JButton("Hapus Barang");
        JButton bayarButton = new JButton("Proses Pembayaran");

        JPanel panelTombol = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        panelTombol.add(tambahButton);
        panelTombol.add(hapusButton);

        subtotalLabel = new JLabel("Subtotal: Rp0");
        diskonLabel = new JLabel("Diskon: Rp0");
        totalLabel = new JLabel("TOTAL: Rp0");

        totalLabel.setFont(
            new Font("Arial", Font.BOLD, 22)
        );

        JPanel panelTotal = new JPanel(
            new GridLayout(3, 1, 5, 5)
        );

        panelTotal.setBorder(
            BorderFactory.createTitledBorder(
                "Rincian Pembayaran"
            )
        );

        panelTotal.add(subtotalLabel);
        panelTotal.add(diskonLabel);
        panelTotal.add(totalLabel);

        JPanel panelBawah = new JPanel(
            new BorderLayout()
        );

        panelBawah.add(panelTombol, BorderLayout.NORTH);
        panelBawah.add(panelTotal, BorderLayout.CENTER);

        JPanel panelKanan = new JPanel(
            new BorderLayout(5, 10)
        );

        panelKanan.add(panelKeranjang, BorderLayout.CENTER);
        panelKanan.add(panelBawah, BorderLayout.SOUTH);

        JSplitPane splitPane = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT,
            panelBarang,
            panelKanan
        );

        splitPane.setDividerLocation(430);

        add(header, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);

        JPanel panelPembayaran = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 20, 12)
        );

        panelPembayaran.add(bayarButton);
        add(panelPembayaran, BorderLayout.SOUTH);

        tambahButton.addActionListener(
            e -> tambahKeKeranjang()
        );

        hapusButton.addActionListener(
            e -> hapusDariKeranjang()
        );

        bayarButton.addActionListener(
            e -> prosesPembayaran()
        );
    }

    private void tambahKeKeranjang() {

        int baris = tabelBarang.getSelectedRow();

        if (baris == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Pilih barang terlebih dahulu!"
            );
            return;
        }

        int barisModel =
            tabelBarang.convertRowIndexToModel(baris);

        String kode = modelBarang.getValueAt(
            barisModel, 0
        ).toString();

        Barang barang = cariBarang(kode);

        if (barang == null || !barang.isAktif()) {
            JOptionPane.showMessageDialog(
                this,
                "Barang tidak tersedia atau sudah nonaktif!"
            );
            perbaruiTabelStok();
            return;
        }

        try {
            transaksi.tambahBarang(barang, 1);
            perbaruiKeranjang();

        } catch (IllegalArgumentException
                | IllegalStateException ex) {

            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private Barang cariBarang(String kode) {

        daftarBarang = DataToko.getDaftarBarang();

        for (Barang barang : daftarBarang) {
            if (barang.getKode().equalsIgnoreCase(kode)) {
                return barang;
            }
        }

        return null;
    }

    private void hapusDariKeranjang() {

        int baris = tabelKeranjang.getSelectedRow();

        if (baris == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Pilih barang di keranjang yang ingin dihapus!"
            );
            return;
        }

        String kode = modelKeranjang.getValueAt(
            baris, 0
        ).toString();

        try {
            transaksi.hapusBarang(kode);
            perbaruiKeranjang();

        } catch (IllegalArgumentException
                | IllegalStateException ex) {

            JOptionPane.showMessageDialog(
                this,
                ex.getMessage()
            );
        }
    }

    private void perbaruiKeranjang() {

        modelKeranjang.setRowCount(0);

        transaksi.hitungTotal();

        for (DetailTransaksi detail :
                transaksi.getDaftarDetail()) {

            modelKeranjang.addRow(new Object[]{
                detail.getBarang().getKode(),
                detail.getBarang().getNama(),
                rupiah.format(
                    detail.getHargaSaatTransaksi()
                ),
                detail.getJumlah(),
                rupiah.format(detail.hitungSubtotal())
            });
        }

        subtotalLabel.setText(
            "Subtotal: " +
            rupiah.format(transaksi.getSubtotal())
        );

        diskonLabel.setText(
            "Diskon: " +
            rupiah.format(transaksi.getDiskon())
        );

        totalLabel.setText(
            "TOTAL: " +
            rupiah.format(transaksi.getTotal())
        );
    }

    private void prosesPembayaran() {

        if (transaksi.getDaftarDetail().isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Keranjang masih kosong!"
            );
            return;
        }

        String[] pilihan = {
            "Tunai", "QRIS", "Transfer Bank"
        };

        int metodeDipilih = JOptionPane.showOptionDialog(
            this,
            "Pilih metode pembayaran:",
            "Metode Pembayaran",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            pilihan,
            pilihan[0]
        );

        if (metodeDipilih == -1) {
            return;
        }

        double total = transaksi.getTotal();
        double jumlahBayar;
        double kembalian = 0;

        String metode;
        String referensi = "-";

        try {

            if (metodeDipilih == 0) {

                String input = JOptionPane.showInputDialog(
                    this,
                    "Total pembayaran: " +
                    rupiah.format(total) +
                    "\nMasukkan uang pembayaran:"
                );

                if (input == null) {
                    return;
                }

                String angka = input.replaceAll("[^0-9]", "");

                if (angka.isEmpty()) {
                    throw new NumberFormatException();
                }

                jumlahBayar = Double.parseDouble(angka);

                Tunai pembayaran = new Tunai(jumlahBayar);

                if (!pembayaran.prosesPembayaran(total)) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Uang pembayaran kurang!"
                    );
                    return;
                }

                kembalian = pembayaran.hitungKembalian(total);
                metode = "Tunai";

            } else {

                metode = metodeDipilih == 1
                    ? "QRIS"
                    : "Transfer Bank";

                JTextField referensiField = new JTextField();

                Object[] pesan = {
                    "Metode: " + metode,
                    "Total: " + rupiah.format(total),
                    "Nomor referensi pembayaran:",
                    referensiField
                };

                int hasil = JOptionPane.showConfirmDialog(
                    this,
                    pesan,
                    "Pembayaran Non-Tunai",
                    JOptionPane.OK_CANCEL_OPTION
                );

                if (hasil != JOptionPane.OK_OPTION) {
                    return;
                }

                referensi = referensiField.getText().trim();

                if (referensi.isEmpty()) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Nomor referensi wajib diisi!"
                    );
                    return;
                }

                int konfirmasi = JOptionPane.showConfirmDialog(
                    this,
                    "Ini simulasi pembayaran " + metode
                    + " sebesar " + rupiah.format(total)
                    + ".\nPastikan pembayaran telah diverifikasi."
                    + "\n\nReferensi: " + referensi
                    + "\n\nLanjutkan transaksi?",
                    "Verifikasi Pembayaran",
                    JOptionPane.YES_NO_OPTION
                );

                if (konfirmasi != JOptionPane.YES_OPTION) {
                    return;
                }

                jumlahBayar = total;

                NonTunai pembayaran = new NonTunai(
                    jumlahBayar,
                    metode,
                    referensi
                );

                if (!pembayaran.prosesPembayaran(total)) {
                    JOptionPane.showMessageDialog(
                        this,
                        "Pembayaran tidak valid!"
                    );
                    return;
                }
            }

            // Simpan stok lama sebagai cadangan
            List<Barang> barangToko = DataToko.getDaftarBarang();
            int[] stokLama = new int[barangToko.size()];

            for (int i = 0; i < barangToko.size(); i++) {
                stokLama[i] = barangToko.get(i).getStok();
            }

            // Proses pembayaran dan kurangi stok
            transaksi.prosesPembayaran();

            try {
                // Simpan stok
                DataToko.simpanData();

                // Simpan transaksi
                DataTransaksi.tambahTransaksi(transaksi);

            } catch (RuntimeException ex) {

                // Kembalikan stok jika penyimpanan gagal
                for (int i = 0; i < barangToko.size(); i++) {
                    barangToko.get(i).setStok(stokLama[i]);
                }

                DataToko.simpanData();

                JOptionPane.showMessageDialog(
                    this,
                    "Penyimpanan transaksi gagal.\n"
                    + "Stok telah dikembalikan.\n"
                    + ex.getMessage(),
                    "Kesalahan Penyimpanan",
                    JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            String isiStruk = Struk.buatIsiStruk(
                transaksi,
                metode,
                jumlahBayar,
                kembalian,
                referensi
            );

            boolean strukTersimpan = false;

            try {
                Struk.simpan(
                    transaksi.getNomorTransaksi(),
                    isiStruk
                );

                strukTersimpan = true;

            } catch (IOException ex) {
                JOptionPane.showMessageDialog(
                    this,
                    "Transaksi berhasil dibayar, tetapi struk gagal disimpan.\n"
                    + ex.getMessage(),
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
                );
            }

            JTextArea areaStruk = new JTextArea(
                isiStruk, 22, 40
            );

            areaStruk.setEditable(false);
            areaStruk.setFont(
                new Font("Monospaced", Font.PLAIN, 12)
            );

            JScrollPane scrollStruk = new JScrollPane(areaStruk);

            String pesanBerhasil = "PEMBAYARAN BERHASIL!\n";

            pesanBerhasil += strukTersimpan
                ? "Struk berhasil disimpan di folder struk."
                : "Struk belum berhasil disimpan.";

            JOptionPane.showMessageDialog(
                this,
                new Object[]{
                    pesanBerhasil,
                    scrollStruk
                },
                "Transaksi Selesai",
                JOptionPane.INFORMATION_MESSAGE
            );

            perbaruiTabelStok();

            transaksi = new Transaksi();

            perbaruiKeranjang();

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                this,
                "Masukkan nominal dengan angka yang benar!"
            );

        } catch (IllegalArgumentException
                | IllegalStateException ex) {

            JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Pembayaran Gagal",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void perbaruiTabelStok() {

        daftarBarang = DataToko.getDaftarBarang();

        modelBarang.setRowCount(0);

        for (Barang barang : daftarBarang) {

            if (!barang.isAktif()) {
                continue;
            }

            modelBarang.addRow(new Object[]{
                barang.getKode(),
                barang.getNama(),
                rupiah.format(barang.getHargaJual()),
                barang.getStok()
            });
        }
    }
}
