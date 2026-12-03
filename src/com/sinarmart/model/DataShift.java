
package com.sinarmart.model;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DataShift {

    private static final List<Shift> daftarShift =
            new ArrayList<>();

    private static final String FILE_DATA = "data/shift.dat";

    private static int nomorUrut = 1;

    static {
        muatData();
    }

    public static List<Shift> getDaftarShift() {
        return new ArrayList<>(daftarShift);
    }

    public static Shift getShiftAktif(String namaKasir) {

        if (namaKasir == null || namaKasir.trim().isEmpty()) {
            return null;
        }

        for (Shift shift : daftarShift) {
            if (shift.getNamaKasir() != null
                    && shift.getNamaKasir().equalsIgnoreCase(
                            namaKasir.trim())
                    && shift.isAktif()) {
                return shift;
            }
        }

        return null;
    }

    public static Shift bukaShift(
            String namaKasir,
            double modalAwal) {

        if (namaKasir == null || namaKasir.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Nama kasir tidak boleh kosong!"
            );
        }

        if (!Double.isFinite(modalAwal) || modalAwal < 0) {
            throw new IllegalArgumentException(
                    "Modal awal tidak valid!"
            );
        }

        if (getShiftAktif(namaKasir) != null) {
            throw new IllegalArgumentException(
                    "Kasir masih memiliki shift aktif!"
            );
        }

        String id = String.format("SHF-%04d", nomorUrut);

        Shift shift = new Shift(
                id,
                namaKasir.trim(),
                modalAwal
        );

        daftarShift.add(shift);
        nomorUrut++;

        JejakPerubahan.catat(
                namaKasir,
                "Buka Shift",
                id + " | Modal awal: " + modalAwal
        );

        simpanData();

        return shift;
    }

    public static void tutupShift(
            String namaKasir,
            double uangAkhir) {

        if (!Double.isFinite(uangAkhir) || uangAkhir < 0) {
            throw new IllegalArgumentException(
                    "Uang akhir tidak valid!"
            );
        }

        Shift shift = getShiftAktif(namaKasir);

        if (shift == null) {
            throw new IllegalArgumentException(
                    "Tidak ada shift aktif!"
            );
        }

        shift.tutupShift(uangAkhir);

        JejakPerubahan.catat(
                namaKasir,
                "Tutup Shift",
                shift.getIdShift()
                + " | Uang akhir: " + uangAkhir
        );

        simpanData();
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

            out.writeObject(daftarShift);

        } catch (IOException ex) {
            throw new IllegalStateException(
                    "Gagal menyimpan data shift: "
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
                        "Format data shift tidak valid!"
                );
            }

            daftarShift.clear();

            for (Object item : (List<?>) objek) {
                if (item instanceof Shift) {
                    daftarShift.add((Shift) item);
                }
            }

            for (Shift shift : daftarShift) {
                try {
                    String id = shift.getIdShift();

                    if (id != null && id.startsWith("SHF-")) {
                        int nomor = Integer.parseInt(
                                id.substring(4)
                        );

                        nomorUrut = Math.max(
                                nomorUrut,
                                nomor + 1
                        );
                    }
                } catch (NumberFormatException ignored) {
                    // Lewati ID yang tidak valid
                }
            }

        } catch (IOException | ClassNotFoundException ex) {
            throw new IllegalStateException(
                    "Gagal membaca data shift: "
                    + ex.getMessage()
            );
        }
    }
}
