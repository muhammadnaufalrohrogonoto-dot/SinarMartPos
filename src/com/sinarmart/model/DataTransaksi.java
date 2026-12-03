
package com.sinarmart.model;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DataTransaksi {

    private static final List<Transaksi> daftarTransaksi =
            new ArrayList<>();

    private static final String FILE_DATA =
            "data/transaksi.dat";

    static {
        muatData();
    }

    public static synchronized void tambahTransaksi(
            Transaksi transaksi) {

        if (transaksi == null) {
            throw new IllegalArgumentException(
                "Transaksi tidak boleh kosong!"
            );
        }

        if (!transaksi.isLunas()) {
            throw new IllegalArgumentException(
                "Hanya transaksi lunas yang dapat disimpan!"
            );
        }

        for (Transaksi t : daftarTransaksi) {
            if (t.getNomorTransaksi().equals(
                    transaksi.getNomorTransaksi())) {
                throw new IllegalArgumentException(
                    "Nomor transaksi sudah terdaftar!"
                );
            }
        }

        daftarTransaksi.add(transaksi);

        try {
            simpanData();

            JejakPerubahan.catat(
                "Sistem",
                "Transaksi Selesai",
                transaksi.getNomorTransaksi()
            );

        } catch (RuntimeException e) {
            daftarTransaksi.remove(transaksi);
            throw e;
        }
    }

    public static List<Transaksi> getDaftarTransaksi() {
        return new ArrayList<>(daftarTransaksi);
    }

    public static synchronized void simpanData() {

        try {
            File folder = new File("data");

            if (!folder.exists()) {
                folder.mkdirs();
            }

            try (ObjectOutputStream out =
                    new ObjectOutputStream(
                        new FileOutputStream(FILE_DATA)
                    )) {

                out.writeObject(daftarTransaksi);
            }

        } catch (IOException e) {
            throw new RuntimeException(
                "Gagal menyimpan transaksi: " + e.getMessage(),
                e
            );
        }
    }

    @SuppressWarnings("unchecked")
    private static void muatData() {

        File file = new File(FILE_DATA);

        if (!file.exists()) {
            return;
        }

        try (ObjectInputStream in =
                new ObjectInputStream(
                    new FileInputStream(file)
                )) {

            Object data = in.readObject();

            if (data instanceof List<?>) {
                daftarTransaksi.clear();

                daftarTransaksi.addAll(
                    (List<Transaksi>) data
                );
            }

        } catch (IOException
                | ClassNotFoundException
                | ClassCastException e) {

            System.out.println(
                "Gagal memuat transaksi: "
                + e.getMessage()
            );
        }
    }
}
