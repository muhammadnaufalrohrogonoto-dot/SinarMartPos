package com.sinarmart.model;

import java.util.Set;

public class Pemilik extends Pengguna {

    public Pemilik(String username, String password) {
        super(username, password);
    }

    @Override
    public String getPeran() {
        return "Pemilik";
    }

    @Override
    public Set<String> getHakAkses() {
        return Set.of("SEMUA");
    }
}
