
package com.sinarmart.model;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class JejakPerubahan {

    private static final List<Catatan> daftar =
            new ArrayList<>();

    private static final String FILE_DATA =
            "data/jejak_perubahan.dat";

    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern(
                "dd-MM-yyyy HH:mm:ss"
            );

    static {
        muatDariFile();
    }

    public static void catat(
            String pengguna,
            String aktivitas,
            String keterangan) {

        Catatan catatan = new Catatan(
            pengguna,
            aktivitas,
            keterangan,
            LocalDateTime.now()
        );

        daftar.add(0, catatan);

        simpanKeFile();
    }

    public static List<Catatan> getDaftar() {
        return new ArrayList<>(daftar);
    }

    private static void simpanKeFile() {
        try {
            Files.createDirectories(
                Paths.get("data")
            );

            try (ObjectOutputStream out =
                    new ObjectOutputStream(
                        new FileOutputStream(FILE_DATA)
                    )) {

                out.writeObject(daftar);
            }

        } catch (IOException e) {
            System.out.println(
                "Gagal menyimpan jejak perubahan: "
                + e.getMessage()
            );
        }
    }

    @SuppressWarnings("unchecked")
    private static void muatDariFile() {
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
                daftar.clear();
                daftar.addAll(
                    (List<Catatan>) data
                );
            }

        } catch (IOException
                | ClassNotFoundException e) {

            System.out.println(
                "Gagal memuat jejak perubahan: "
                + e.getMessage()
            );
        }
    }

    public static class Catatan
            implements Serializable {

        private static final long serialVersionUID = 1L;

        private final String pengguna;
        private final String aktivitas;
        private final String keterangan;
        private final LocalDateTime waktu;

        public Catatan(
                String pengguna,
                String aktivitas,
                String keterangan,
                LocalDateTime waktu) {

            this.pengguna = pengguna;
            this.aktivitas = aktivitas;
            this.keterangan = keterangan;
            this.waktu = waktu;
        }

        public String getPengguna() {
            return pengguna;
        }

        public String getAktivitas() {
            return aktivitas;
        }

        public String getKeterangan() {
            return keterangan;
        }

        public String getWaktu() {
            return waktu.format(FORMAT);
        }
    }
}
