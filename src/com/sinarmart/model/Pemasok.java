
package com.sinarmart.model;

import java.io.Serializable;

public class Pemasok implements Serializable {

    private static final long serialVersionUID = 1L;

    private String kode;
    private String nama;
    private String namaPerusahaan;
    private String telepon;
    private String alamat;

    public Pemasok(
            String kode,
            String nama,
            String namaPerusahaan,
            String telepon,
            String alamat) {

        this.kode = kode;
        this.nama = nama;
        this.namaPerusahaan = namaPerusahaan;
        this.telepon = telepon;
        this.alamat = alamat;
    }

    public String getKode() {
        return kode;
    }

    public String getNama() {
        return nama;
    }

    public String getNamaPerusahaan() {
        return namaPerusahaan;
    }

    public String getTelepon() {
        return telepon;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public void setNamaPerusahaan(String namaPerusahaan) {
        this.namaPerusahaan = namaPerusahaan;
    }

    public void setTelepon(String telepon) {
        this.telepon = telepon;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}
