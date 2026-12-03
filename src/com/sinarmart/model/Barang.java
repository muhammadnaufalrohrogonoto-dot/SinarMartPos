package com.sinarmart.model;

public class Barang {

    private String kode;
    private String nama;
    private String kategori;
    private String satuan;

    private double hargaBeli;
    private double hargaJual;

    private int stok;
    private int stokMinimum;

    private boolean aktif;

    public Barang(
            String kode,
            String nama,
            String kategori,
            String satuan,
            double hargaBeli,
            double hargaJual,
            int stok,
            int stokMinimum) {

        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.satuan = satuan;
        this.hargaBeli = hargaBeli;
        this.hargaJual = hargaJual;
        this.stok = stok;
        this.stokMinimum = stokMinimum;
        this.aktif = true;
    }

    public boolean cekStok(int jumlah) {
        return aktif && jumlah > 0 && stok >= jumlah;
    }

    public void kurangiStok(int jumlah) {
        if (!cekStok(jumlah)) {
            throw new IllegalArgumentException(
                "Stok barang tidak mencukupi!"
            );
        }

        stok -= jumlah;
    }

    public void tambahStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException(
                "Jumlah stok harus lebih dari 0!"
            );
        }

        stok += jumlah;
    }

    public boolean stokMenipis() {
        return stok <= stokMinimum;
    }

    public void nonaktifkan() {
        aktif = false;
    }

    public String getKode() {
        return kode;
    }

    public String getNama() {
        return nama;
    }

    public String getKategori() {
        return kategori;
    }

    public String getSatuan() {
        return satuan;
    }

    public double getHargaBeli() {
        return hargaBeli;
    }

    public double getHargaJual() {
        return hargaJual;
    }

    public int getStok() {
        return stok;
    }

    public int getStokMinimum() {
        return stokMinimum;
    }

    public boolean isAktif() {
        return aktif;
    }
}
