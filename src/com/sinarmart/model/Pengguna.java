
package com.sinarmart.model;

import java.util.Set;

public abstract class Pengguna {

    protected String username;
    protected String password;

    public Pengguna(String username, String password) {

        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Username tidak boleh kosong!"
            );
        }

        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException(
                    "Password tidak boleh kosong!"
            );
        }

        this.username = username.trim();
        this.password = password;
    }

    public boolean cocokLogin(
            String username,
            String password) {

        return username != null
                && password != null
                && this.username.equalsIgnoreCase(username.trim())
                && this.password.equals(password);
    }

    public String getUsername() {
        return username;
    }

    public abstract String getPeran();

    public abstract Set<String> getHakAkses();

    public boolean bolehAkses(String menu) {

        if (menu == null || menu.trim().isEmpty()) {
            return false;
        }

        Set<String> hakAkses = getHakAkses();

        return hakAkses != null
                && (hakAkses.contains("SEMUA")
                || hakAkses.contains(menu.trim().toUpperCase()));
    }
}
