
package com.sinarmart.model;

public class NonTunai extends Pembayaran {

    private String metode;
    private String nomorReferensi;

    public NonTunai(double jumlahBayar, String metode,
                    String nomorReferensi) {
        super(jumlahBayar);
        this.metode = metode;
        this.nomorReferensi = nomorReferensi;
    }

    @Override
    public boolean prosesPembayaran(double total) {
        return jumlahBayar >= total;
    }

    public String getMetode() {
        return metode;
    }

    public String getNomorReferensi() {
        return nomorReferensi;
    }
}
