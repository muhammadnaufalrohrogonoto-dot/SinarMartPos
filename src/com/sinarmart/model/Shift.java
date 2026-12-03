
package com.sinarmart.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Shift implements Serializable {

    private static final long serialVersionUID = 1L;

    private String idShift;
    private String namaKasir;
    private LocalDateTime waktuMulai;
    private LocalDateTime waktuSelesai;
    private boolean aktif;

    private double modalAwal;
    private double uangAkhir;

    public Shift(String idShift, String namaKasir) {
        this(idShift, namaKasir, 0);
    }

    public Shift(String idShift, String namaKasir, double modalAwal) {

        if (modalAwal < 0) {
            throw new IllegalArgumentException(
                "Modal awal tidak boleh negatif!"
            );
        }

        this.idShift = idShift;
        this.namaKasir = namaKasir;
        this.modalAwal = modalAwal;
        this.uangAkhir = 0;

        this.waktuMulai = LocalDateTime.now();
        this.waktuSelesai = null;
        this.aktif = true;
    }

    public void tutupShift() {
        if (aktif) {
            waktuSelesai = LocalDateTime.now();
            aktif = false;
        }
    }

    public void tutupShift(double uangAkhir) {

        if (!aktif) {
            throw new IllegalStateException(
                "Shift sudah ditutup!"
            );
        }

        if (uangAkhir < 0) {
            throw new IllegalArgumentException(
                "Uang akhir tidak boleh negatif!"
            );
        }

        this.uangAkhir = uangAkhir;
        tutupShift();
    }

    public String getIdShift() {
        return idShift;
    }

    public String getNamaKasir() {
        return namaKasir;
    }

    public LocalDateTime getWaktuMulai() {
        return waktuMulai;
    }

    public LocalDateTime getWaktuSelesai() {
        return waktuSelesai;
    }

    public boolean isAktif() {
        return aktif;
    }

    public double getModalAwal() {
        return modalAwal;
    }

    public double getUangAkhir() {
        return uangAkhir;
    }
}
