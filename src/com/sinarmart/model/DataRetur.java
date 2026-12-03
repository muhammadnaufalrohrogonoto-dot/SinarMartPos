
package com.sinarmart.model;

import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class DataRetur {

    private static final List<CatatanRetur> daftarRetur =
            new ArrayList<>();

    private static final String FILE_DATA = "data/retur.dat";

    private static int nomorUrut = 1;

    static {
        muatData();
    }

    public static List<CatatanRetur> getDaftarRetur() {
        return new ArrayList<>(daftarRetur);
    }

    public static void prosesRetur(
            String nomorTransaksi,
            String kodeBarang,
            int jumlah,
            String alasan) {

        if (nomorTransaksi == null
                || nomorTransaksi.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Nomor transaksi wajib diisi!"
            );
        }

        if (kodeBarang == null
                || kodeBarang.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Barang wajib dipilih!"
            );
        }

        if (jumlah <= 0) {
            throw new IllegalArgumentException(
                    "Jumlah retur harus lebih dari 0!"
            );
        }

        // Cari transaksi
        Transaksi transaksi = null;

        for (Transaksi t : DataTransaksi.getDaftarTransaksi()) {
            if (t.getNomorTransaksi().equalsIgnoreCase(
                    nomorTransaksi.trim())) {
                transaksi = t;
                break;
            }
        }

        if (transaksi == null || !transaksi.isLunas()) {
            throw new IllegalArgumentException(
                    "Transaksi tidak ditemukan atau belum lunas!"
            );
        }

        // Ambil tanggal dari ID TRX-yyyyMMdd-nnnn
        LocalDate tanggalTransaksi;

        try {
            String tanggalID =
                    transaksi.getNomorTransaksi().substring(4, 12);

            tanggalTransaksi = LocalDate.parse(
                    tanggalID,
                    DateTimeFormatter.ofPattern("yyyyMMdd")
            );

        } catch (Exception ex) {
            throw new IllegalArgumentException(
                    "Format nomor transaksi tidak valid!"
            );
        }

        long selisihHari = ChronoUnit.DAYS.between(
                tanggalTransaksi,
                LocalDate.now()
        );

        if (selisihHari < 0 || selisihHari > 2) {
            throw new IllegalArgumentException(
                    "Retur hanya dapat dilakukan maksimal "
                    + "2 hari setelah pembelian!"
            );
        }

        // Cari barang dan hitung total jumlah yang dibeli
        DetailTransaksi detailTerpilih = null;
        int totalDibeli = 0;

        for (DetailTransaksi detail :
                transaksi.getDaftarDetail()) {

            if (detail.getBarang().getKode()
                    .equalsIgnoreCase(kodeBarang.trim())) {

                if (detailTerpilih == null) {
                    detailTerpilih = detail;
                }

                totalDibeli += detail.getJumlah();
            }
        }

        if (detailTerpilih == null) {
            throw new IllegalArgumentException(
                    "Barang tidak ada dalam transaksi tersebut!"
            );
        }

        // Hitung retur sebelumnya
        int totalReturSebelumnya = 0;

        for (CatatanRetur retur : daftarRetur) {
            if (retur.getNomorTransaksi().equalsIgnoreCase(
                    transaksi.getNomorTransaksi())
                    && retur.getKodeBarang().equalsIgnoreCase(
                            kodeBarang.trim())) {

                totalReturSebelumnya += retur.getJumlah();
            }
        }

        int sisaJumlah = totalDibeli - totalReturSebelumnya;

        if (jumlah > sisaJumlah) {
            throw new IllegalArgumentException(
                    "Jumlah retur melebihi barang yang dibeli.\n"
                    + "Sisa jumlah yang dapat diretur: "
                    + sisaJumlah
            );
        }

        // Gunakan harga transaksi saat pembelian
        double hargaSaatTransaksi =
                detailTerpilih.getHargaSaatTransaksi();

        String nomorRetur = String.format(
                "RTR-%04d", nomorUrut
        );

        CatatanRetur catatan = new CatatanRetur(
                nomorRetur,
                transaksi.getNomorTransaksi(),
                detailTerpilih.getBarang(),
                jumlah,
                alasan == null ? "" : alasan.trim(),
                hargaSaatTransaksi
        );

        // Proses retur dan kembalikan stok
        detailTerpilih.getBarang().tambahStok(jumlah);

        daftarRetur.add(catatan);
        nomorUrut++;

        // Simpan stok dan catatan retur
        DataToko.simpanData();
        simpanData();

        // Catat aktivitas
        JejakPerubahan.catat(
                "Sistem",
                "Retur Barang",
                transaksi.getNomorTransaksi()
                + " - " + kodeBarang
                + " - Jumlah: " + jumlah
        );
    }

    // SIMPAN DATA RETUR
    private static void simpanData() {

        File folder = new File("data");

        if (!folder.exists()) {
            folder.mkdirs();
        }

        try (ObjectOutputStream out =
                new ObjectOutputStream(
                        new FileOutputStream(FILE_DATA))) {

            out.writeObject(daftarRetur);

        } catch (IOException ex) {
            throw new IllegalStateException(
                    "Gagal menyimpan data retur: "
                    + ex.getMessage()
            );
        }
    }

    // MUAT DATA RETUR
    @SuppressWarnings("unchecked")
    private static void muatData() {

        File file = new File(FILE_DATA);

        if (!file.exists()) {
            return;
        }

        try (ObjectInputStream in =
                new ObjectInputStream(
                        new FileInputStream(file))) {

            List<CatatanRetur> data =
                    (List<CatatanRetur>) in.readObject();

            daftarRetur.clear();
            daftarRetur.addAll(data);

            // Lanjutkan nomor retur dari data terakhir
            for (CatatanRetur retur : daftarRetur) {
                try {
                    String angka =
                            retur.getNomorRetur().substring(4);

                    int nomor = Integer.parseInt(angka);

                    if (nomor >= nomorUrut) {
                        nomorUrut = nomor + 1;
                    }

                } catch (Exception ignored) {
                    // Lewati nomor retur dengan format tidak valid
                }
            }

        } catch (IOException | ClassNotFoundException ex) {
            throw new IllegalStateException(
                    "Gagal membaca data retur: "
                    + ex.getMessage()
            );
        }
    }

    // MODEL CATATAN RETUR
    public static class CatatanRetur implements Serializable {

        private static final long serialVersionUID = 1L;

        private final String nomorRetur;
        private final String nomorTransaksi;
        private final Barang barang;
        private final int jumlah;
        private final String alasan;
        private final LocalDate tanggal;
        private final double hargaSaatTransaksi;

        public CatatanRetur(
                String nomorRetur,
                String nomorTransaksi,
                Barang barang,
                int jumlah,
                String alasan) {

            this(
                    nomorRetur,
                    nomorTransaksi,
                    barang,
                    jumlah,
                    alasan,
                    barang.getHargaJual()
            );
        }

        public CatatanRetur(
                String nomorRetur,
                String nomorTransaksi,
                Barang barang,
                int jumlah,
                String alasan,
                double hargaSaatTransaksi) {

            this.nomorRetur = nomorRetur;
            this.nomorTransaksi = nomorTransaksi;
            this.barang = barang;
            this.jumlah = jumlah;
            this.alasan = alasan;
            this.tanggal = LocalDate.now();
            this.hargaSaatTransaksi = hargaSaatTransaksi;
        }

        public String getNomorRetur() {
            return nomorRetur;
        }

        public String getNomorTransaksi() {
            return nomorTransaksi;
        }

        public String getKodeBarang() {
            return barang.getKode();
        }

        public String getNamaBarang() {
            return barang.getNama();
        }

        public int getJumlah() {
            return jumlah;
        }

        public String getAlasan() {
            return alasan;
        }

        public LocalDate getTanggal() {
            return tanggal;
        }

        public double getTotalRetur() {
            return hargaSaatTransaksi * jumlah;
        }
    }
}
