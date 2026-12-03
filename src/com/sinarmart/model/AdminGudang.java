package com.sinarmart.model;

import java.util.Set;

public class AdminGudang extends Pengguna {

    public AdminGudang(String username, String password) {
        super(username, password);
    }

    @Override
    public String getPeran() {
        return "Admin Gudang";
    }

    @Override
    public Set<String> getHakAkses() {
        return Set.of(
            "BARANG",
            "STOK",
            "PEMASOK",
            "PENERIMAAN"
        );
    }
}
