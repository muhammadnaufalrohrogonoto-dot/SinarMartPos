
package com.sinarmart.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class PenerimaanBarang implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String nomorPenerimaan;
    private final Pemasok pemasok;
    private final Barang barang;
    private final int jumlah;
    private final double hargaBeli;
    private final LocalDateTime tanggal;

    public PenerimaanBarang(
            String nomorPenerimaan,
            Pemasok pemasok,
            Barang barang,
            int jumlah,
            double hargaBeli) {

        if (nomorPenerimaan == null
                || nomorPenerimaan.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Nomor penerimaan tidak boleh kosong!"
            );
        }

        if (pemasok == null || barang == null) {
            throw new IllegalArgumentException(
                "Pemasok dan barang wajib dipilih!"
            );
        }

        if (jumlah <= 0) {
            throw new IllegalArgumentException(
                "Jumlah barang harus lebih dari nol!"
            );
        }

        if (!Double.isFinite(hargaBeli) || hargaBeli <= 0) {
            throw new IllegalArgumentException(
                "Harga beli harus lebih dari nol!"
            );
        }

        this.nomorPenerimaan = nomorPenerimaan;
        this.pemasok = pemasok;
        this.barang = barang;
        this.jumlah = jumlah;
        this.hargaBeli = hargaBeli;
        this.tanggal = LocalDateTime.now();
    }

    public String getNomorPenerimaan() {
        return nomorPenerimaan;
    }

    public Pemasok getPemasok() {
        return pemasok;
    }

    public Barang getBarang() {
        return barang;
    }

    public int getJumlah() {
        return jumlah;
    }

    public double getHargaBeli() {
        return hargaBeli;
    }

    public double getTotal() {
        return jumlah * hargaBeli;
    }

    public String getTanggal() {
        return tanggal.format(
            DateTimeFormatter.ofPattern(
                "dd-MM-yyyy HH:mm"
            )
        );
    }
}
