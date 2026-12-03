
package com.sinarmart.model;

import java.util.Set;

public class Kasir extends Pengguna {

    public Kasir(String username, String password) {
        super(username, password);
    }

    @Override
    public String getPeran() {
        return "Kasir";
    }

    @Override
    public Set<String> getHakAkses() {
        return Set.of(
            "TRANSAKSI",
            "SHIFT",
            "STRUK",
            "RETUR"
        );
    }
}
