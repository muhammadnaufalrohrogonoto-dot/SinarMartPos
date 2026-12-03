
package com.sinarmart.model;

import java.io.Serializable;

public class DetailTransaksi implements Serializable {

    private static final long serialVersionUID = 1L;

    private Barang barang;
    private int jumlah;
    private double hargaSaatTransaksi;

    public DetailTransaksi(Barang barang, int jumlah) {
        if (barang == null) {
            throw new IllegalArgumentException(
                "Barang tidak boleh kosong!"
            );
        }

        if (!barang.cekStok(jumlah)) {
            throw new IllegalArgumentException(
                "Stok barang tidak mencukupi!"
            );
        }

        this.barang = barang;
        this.jumlah = jumlah;
        this.hargaSaatTransaksi = barang.getHargaJual();
    }

    public double hitungSubtotal() {
        return hargaSaatTransaksi * jumlah;
    }

    public Barang getBarang() {
        return barang;
    }

    public int getJumlah() {
        return jumlah;
    }

    public double getHargaSaatTransaksi() {
        return hargaSaatTransaksi;
    }

    public void ubahJumlah(int jumlahBaru) {
        if (!barang.cekStok(jumlahBaru)) {
            throw new IllegalArgumentException(
                "Stok barang tidak mencukupi!"
            );
        }

        this.jumlah = jumlahBaru;
    }
}
