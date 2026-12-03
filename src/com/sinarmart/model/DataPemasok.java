
package com.sinarmart.model;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DataPemasok {

    private static final List<Pemasok> daftarPemasok =
            new ArrayList<>();

    private static final String FILE_DATA = "data/pemasok.dat";

    static {
        muatData();

        if (daftarPemasok.isEmpty()) {
            isiDataAwal();
            simpanData();
        }
    }

    private static void isiDataAwal() {

        daftarPemasok.add(new Pemasok(
            "SUP001", "Budi Santoso",
            "Beras Makmur", "081234567801", "Jakarta"
        ));

        daftarPemasok.add(new Pemasok(
            "SUP002", "Siti Aminah",
            "Minyak Jaya", "081234567802", "Tangerang"
        ));

        daftarPemasok.add(new Pemasok(
            "SUP003", "Andi Wijaya",
            "Sembako Sejahtera", "081234567803", "Bekasi"
        ));
    }

    public static List<Pemasok> getDaftarPemasok() {
        return new ArrayList<>(daftarPemasok);
    }

    public static void tambahPemasok(Pemasok pemasok) {

        if (pemasok == null) {
            throw new IllegalArgumentException(
                "Pemasok tidak boleh kosong!"
            );
        }

        if (pemasok.getKode() == null
                || pemasok.getKode().trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Kode pemasok wajib diisi!"
            );
        }

        if (pemasok.getNama() == null
                || pemasok.getNama().trim().isEmpty()) {
            throw new IllegalArgumentException(
                "Nama pemasok wajib diisi!"
            );
        }

        for (Pemasok p : daftarPemasok) {
            if (p.getKode().equalsIgnoreCase(
                    pemasok.getKode().trim())) {
                throw new IllegalArgumentException(
                    "Kode pemasok sudah digunakan!"
                );
            }
        }

        daftarPemasok.add(pemasok);

        JejakPerubahan.catat(
            "Sistem",
            "Tambah Pemasok",
            pemasok.getKode() + " - " + pemasok.getNama()
        );

        simpanData();
    }

    public static void hapusPemasok(Pemasok pemasok) {

        if (pemasok == null) {
            throw new IllegalArgumentException(
                "Pemasok tidak valid!"
            );
        }

        boolean berhasil = daftarPemasok.removeIf(
            p -> p.getKode().equalsIgnoreCase(
                pemasok.getKode()
            )
        );

        if (berhasil) {
            JejakPerubahan.catat(
                "Sistem",
                "Hapus Pemasok",
                pemasok.getKode() + " - " + pemasok.getNama()
            );

            simpanData();
        }
    }

    private static void simpanData() {

        File folder = new File("data");

        if (!folder.exists() && !folder.mkdirs()) {
            throw new IllegalStateException(
                "Folder data gagal dibuat!"
            );
        }

        try (ObjectOutputStream out =
                new ObjectOutputStream(
                    new FileOutputStream(FILE_DATA))) {

            out.writeObject(daftarPemasok);

        } catch (IOException ex) {
            throw new IllegalStateException(
                "Gagal menyimpan data pemasok: "
                + ex.getMessage()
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
                    new FileInputStream(file))) {

            Object objek = in.readObject();

            if (!(objek instanceof List<?>)) {
                throw new IOException(
                    "Format data pemasok tidak valid!"
                );
            }

            daftarPemasok.clear();

            for (Object item : (List<?>) objek) {
                if (item instanceof Pemasok) {
                    daftarPemasok.add((Pemasok) item);
                }
            }

        } catch (IOException | ClassNotFoundException ex) {
            throw new IllegalStateException(
                "Gagal membaca data pemasok: "
                + ex.getMessage()
            );
        }
    }
}
