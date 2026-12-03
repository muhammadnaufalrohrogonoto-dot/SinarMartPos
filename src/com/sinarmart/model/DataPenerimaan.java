
package com.sinarmart.model;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DataPenerimaan {

    private static final List<PenerimaanBarang> daftarPenerimaan =
            new ArrayList<>();

    private static final String FILE_DATA = "data/penerimaan.dat";

    private static int nomorUrut = 1;

    static {
        muatData();
    }

    public static List<PenerimaanBarang> getDaftarPenerimaan() {
        return new ArrayList<>(daftarPenerimaan);
    }

    public static void terimaBarang(
            Pemasok pemasok,
            Barang barang,
            int jumlah,
            double hargaBeli) {

        terimaBarang(
            "Sistem",
            pemasok,
            barang,
            jumlah,
            hargaBeli
        );
    }

    public static void terimaBarang(
            String namaPengguna,
            Pemasok pemasok,
            Barang barang,
            int jumlah,
            double hargaBeli) {

        if (pemasok == null || barang == null) {
            throw new IllegalArgumentException(
                "Pemasok dan barang harus dipilih!"
            );
        }

        if (jumlah <= 0) {
            throw new IllegalArgumentException(
                "Jumlah barang harus lebih dari 0!"
            );
        }

        if (!Double.isFinite(hargaBeli) || hargaBeli <= 0) {
            throw new IllegalArgumentException(
                "Harga beli harus lebih dari 0!"
            );
        }

        if (namaPengguna == null || namaPengguna.trim().isEmpty()) {
            namaPengguna = "Sistem";
        }

        String nomor = String.format(
            "TRM-%04d", nomorUrut
        );

        PenerimaanBarang penerimaan =
            new PenerimaanBarang(
                nomor,
                pemasok,
                barang,
                jumlah,
                hargaBeli
            );

        // Perbarui stok dan harga beli
        barang.tambahStok(jumlah);
        barang.setHargaBeli(hargaBeli);

        daftarPenerimaan.add(penerimaan);
        nomorUrut++;

        // Simpan perubahan
        DataToko.simpanData();
        simpanData();

        // Catat aktivitas
        JejakPerubahan.catat(
            namaPengguna,
            "Penerimaan Barang",
            "Nomor: " + nomor
            + " | Barang: " + barang.getNama()
            + " | Jumlah: " + jumlah
            + " | Harga beli: " + hargaBeli
        );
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

            out.writeObject(daftarPenerimaan);

        } catch (IOException ex) {
            throw new IllegalStateException(
                "Gagal menyimpan penerimaan barang: "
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
                    "Format data penerimaan tidak valid!"
                );
            }

            daftarPenerimaan.clear();

            for (Object item : (List<?>) objek) {
                if (item instanceof PenerimaanBarang) {
                    PenerimaanBarang p =
                        (PenerimaanBarang) item;

                    daftarPenerimaan.add(p);

                    String id = p.getNomorPenerimaan();

                    if (id != null && id.startsWith("TRM-")) {
                        try {
                            int nomor = Integer.parseInt(
                                id.substring(4)
                            );

                            nomorUrut = Math.max(
                                nomorUrut,
                                nomor + 1
                            );
                        } catch (NumberFormatException ignored) {
                            // Lewati nomor yang tidak valid
                        }
                    }
                }
            }

        } catch (IOException | ClassNotFoundException ex) {
            throw new IllegalStateException(
                "Gagal membaca data penerimaan: "
                + ex.getMessage()
            );
        }
    }
}
