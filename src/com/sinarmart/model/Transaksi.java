
package com.sinarmart.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Transaksi implements Serializable {

    private static final long serialVersionUID = 1L;

    private static String tanggalTerakhir = "";
    private static int nomorUrut = 0;

    private final String nomorTransaksi;
    private final List<DetailTransaksi> daftarDetail;

    private double subtotal;
    private double diskon;
    private double total;
    private boolean lunas;

    public Transaksi() {
        this.nomorTransaksi = buatNomorTransaksi();
        this.daftarDetail = new ArrayList<>();
        this.subtotal = 0;
        this.diskon = 0;
        this.total = 0;
        this.lunas = false;
    }

    private static synchronized String buatNomorTransaksi() {
        String tanggal = LocalDate.now().format(
            DateTimeFormatter.ofPattern("yyyyMMdd")
        );

        if (!tanggal.equals(tanggalTerakhir)) {
            tanggalTerakhir = tanggal;
            nomorUrut = 0;
        }

        // Cek nomor terakhir dari transaksi yang sudah tersimpan
        for (Transaksi transaksi : DataTransaksi.getDaftarTransaksi()) {
            String nomor = transaksi.getNomorTransaksi();

            if (nomor.startsWith("TRX-" + tanggal + "-")) {
                try {
                    int urutan = Integer.parseInt(
                        nomor.substring(nomor.lastIndexOf("-") + 1)
                    );

                    if (urutan > nomorUrut) {
                        nomorUrut = urutan;
                    }
                } catch (NumberFormatException e) {
                    // Abaikan nomor transaksi dengan format tidak valid
                }
            }
        }

        nomorUrut++;

        return String.format(
            "TRX-%s-%04d",
            tanggal,
            nomorUrut
        );
    }

    public void tambahBarang(Barang barang, int jumlah) {
        if (lunas) {
            throw new IllegalStateException(
                "Transaksi sudah lunas!"
            );
        }

        if (barang == null) {
            throw new IllegalArgumentException(
                "Barang tidak boleh kosong!"
            );
        }

        if (jumlah <= 0) {
            throw new IllegalArgumentException(
                "Jumlah harus lebih dari 0!"
            );
        }

        for (DetailTransaksi detail : daftarDetail) {
            if (detail.getBarang().getKode()
                    .equals(barang.getKode())) {

                int jumlahBaru = detail.getJumlah() + jumlah;

                if (!barang.cekStok(jumlahBaru)) {
                    throw new IllegalArgumentException(
                        "Stok barang tidak mencukupi!"
                    );
                }

                detail.ubahJumlah(jumlahBaru);
                hitungTotal();
                return;
            }
        }

        daftarDetail.add(
            new DetailTransaksi(barang, jumlah)
        );

        hitungTotal();
    }

    public void hapusBarang(String kode) {
        if (lunas) {
            throw new IllegalStateException(
                "Transaksi sudah lunas!"
            );
        }

        boolean berhasil = daftarDetail.removeIf(
            detail -> detail.getBarang()
                .getKode().equals(kode)
        );

        if (!berhasil) {
            throw new IllegalArgumentException(
                "Barang tidak ditemukan!"
            );
        }

        hitungTotal();
    }

    public void hitungTotal() {
        subtotal = 0;

        for (DetailTransaksi detail : daftarDetail) {
            subtotal += detail.hitungSubtotal();
        }

        diskon = subtotal > 100000
            ? subtotal * 0.05
            : 0;

        total = subtotal - diskon;
    }

    public void prosesPembayaran() {
        if (lunas) {
            throw new IllegalStateException(
                "Transaksi sudah dibayar!"
            );
        }

        if (daftarDetail.isEmpty()) {
            throw new IllegalStateException(
                "Keranjang masih kosong!"
            );
        }

        // Validasi semua stok terlebih dahulu
        for (DetailTransaksi detail : daftarDetail) {
            if (!detail.getBarang().cekStok(detail.getJumlah())) {
                throw new IllegalArgumentException(
                    "Stok " + detail.getBarang().getNama()
                    + " tidak mencukupi!"
                );
            }
        }

        // Kurangi stok setelah seluruh validasi berhasil
        for (DetailTransaksi detail : daftarDetail) {
            detail.getBarang().kurangiStok(
                detail.getJumlah()
            );
        }

        lunas = true;
    }

    public String getNomorTransaksi() {
        return nomorTransaksi;
    }

    public List<DetailTransaksi> getDaftarDetail() {
        return new ArrayList<>(daftarDetail);
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getDiskon() {
        return diskon;
    }

    public double getTotal() {
        return total;
    }

    public boolean isLunas() {
        return lunas;
    }
}
