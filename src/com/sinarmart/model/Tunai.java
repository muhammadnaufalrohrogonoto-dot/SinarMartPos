package com.sinarmart.model;

public class Tunai extends Pembayaran {

    public Tunai(double jumlahBayar) {
        super(jumlahBayar);
    }

    @Override
    public boolean prosesPembayaran(double total) {
        return jumlahBayar >= total;
    }

    public double hitungKembalian(double total) {
        if (jumlahBayar < total) {
            return 0;
        }

        return jumlahBayar - total;
    }
}
