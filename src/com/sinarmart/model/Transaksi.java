
package com.sinarmart.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Transaksi {

    private String nomorTransaksi;
    private List<DetailTransaksi> daftarDetail;
    private double subtotal;
    private double diskon;
    private double total;
    private boolean lunas;

    public Transaksi() {
        this.nomorTransaksi = UUID.randomUUID().toString();
        this.daftarDetail = new ArrayList<>();
        this.subtotal = 0;
        this.diskon = 0;
        this.total = 0;
        this.lunas = false;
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

        DetailTransaksi detail =
                new DetailTransaksi(barang, jumlah);

        daftarDetail.add(detail);
        hitungTotal();
    }

    public void hitungTotal() {
        subtotal = 0;

        for (DetailTransaksi detail : daftarDetail) {
            subtotal += detail.hitungSubtotal();
        }

        if (subtotal > 100000) {
            diskon = subtotal * 0.05;
        } else {
            diskon = 0;
        }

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

        // Periksa seluruh stok terlebih dahulu
        for (DetailTransaksi detail : daftarDetail) {
            if (!detail.getBarang().cekStok(
                    detail.getJumlah())) {

                throw new IllegalArgumentException(
                    "Stok barang tidak mencukupi!"
                );
            }
        }

        // Kurangi stok setelah semua valid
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
