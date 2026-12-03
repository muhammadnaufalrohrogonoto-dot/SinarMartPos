package com.sinarmart.model;

public abstract class Pembayaran {

    protected double jumlahBayar;

    public Pembayaran(double jumlahBayar) {
        this.jumlahBayar = jumlahBayar;
    }

    public abstract boolean prosesPembayaran(double total);

    public double getJumlahBayar() {
        return jumlahBayar;
    }
}
