
package com.sinarmart.model;

public class Barang implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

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

    // SETTER
    public void setNama(String nama) {
        this.nama = nama;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }

    public void setHargaBeli(double hargaBeli) {
        this.hargaBeli = hargaBeli;
    }

    public void setHargaJual(double hargaJual) {
        this.hargaJual = hargaJual;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public void setStokMinimum(int stokMinimum) {
        this.stokMinimum = stokMinimum;
    }

    // GETTER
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
    
    @Override
    public String toString() {
    return kode + " - " + nama;
    }
}
