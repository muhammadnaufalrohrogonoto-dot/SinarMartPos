
package com.sinarmart.model;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DataToko {

    private static final List<Barang> daftarBarang =
            new ArrayList<>();

    private static final String FILE_DATA =
            "data/barang.dat";

    static {
        muatData();

        if (daftarBarang.isEmpty()) {
            isiDataAwal();
            simpanData();
        }
    }

    private static void isiDataAwal() {

        daftarBarang.add(new Barang(
            "BRG001", "Beras 5 KG", "Sembako",
            "Karung", 60000, 75000, 20, 5
        ));

        daftarBarang.add(new Barang(
            "BRG002", "Minyak Goreng", "Sembako",
            "Liter", 14000, 18000, 30, 5
        ));

        daftarBarang.add(new Barang(
            "BRG003", "Gula Pasir 1 KG", "Sembako",
            "KG", 12000, 16000, 25, 5
        ));

        daftarBarang.add(new Barang(
            "BRG004", "Mie Instan", "Makanan",
            "Bungkus", 2500, 3500, 100, 10
        ));

        daftarBarang.add(new Barang(
            "BRG005", "Air Mineral", "Minuman",
            "Botol", 3000, 5000, 50, 10
        ));

        daftarBarang.add(new Barang(
            "BRG006", "Telur 1 KG", "Sembako",
            "KG", 23000, 28000, 15, 5
        ));
    }

    public static List<Barang> getDaftarBarang() {
        return daftarBarang;
    }

    public static Barang getBarangByKode(String kode) {

        if (kode == null) {
            return null;
        }

        for (Barang barang : daftarBarang) {
            if (barang.getKode().equalsIgnoreCase(kode)) {
                return barang;
            }
        }

        return null;
    }

    public static void tambahBarang(Barang barang) {

        if (barang == null) {
            throw new IllegalArgumentException(
                "Barang tidak boleh kosong!"
            );
        }

        if (getBarangByKode(barang.getKode()) != null) {
            throw new IllegalArgumentException(
                "Kode barang sudah digunakan!"
            );
        }

        daftarBarang.add(barang);

        try {
            simpanData();

            JejakPerubahan.catat(
                "Sistem",
                "Tambah Barang",
                barang.getKode() + " - " + barang.getNama()
            );

        } catch (RuntimeException e) {
            daftarBarang.remove(barang);
            throw e;
        }
    }

    public static void simpanData() {

        File folder = new File("data");

        if (!folder.exists() && !folder.mkdirs()) {
            throw new RuntimeException(
                "Folder data gagal dibuat!"
            );
        }

        File fileSementara =
                new File("data/barang.tmp");

        File fileTujuan =
                new File(FILE_DATA);

        try {
            try (ObjectOutputStream out =
                    new ObjectOutputStream(
                        new FileOutputStream(fileSementara)
                    )) {

                out.writeObject(daftarBarang);
                out.flush();
            }

            try {
                java.nio.file.Files.move(
                    fileSementara.toPath(),
                    fileTujuan.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                    java.nio.file.StandardCopyOption.ATOMIC_MOVE
                );

            } catch (java.nio.file.AtomicMoveNotSupportedException e) {

                java.nio.file.Files.move(
                    fileSementara.toPath(),
                    fileTujuan.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING
                );
            }

        } catch (IOException e) {

            fileSementara.delete();

            throw new RuntimeException(
                "Gagal menyimpan data barang: "
                + e.getMessage(),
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

                daftarBarang.clear();

                daftarBarang.addAll(
                    (List<Barang>) data
                );
            }

        } catch (IOException
                | ClassNotFoundException
                | ClassCastException e) {

            throw new RuntimeException(
                "Data barang gagal dimuat: "
                + e.getMessage(),
                e
            );
        }
    }
}
