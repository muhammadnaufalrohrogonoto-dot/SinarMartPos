package com.sinarmart.model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import com.sinarmart.model.Struk;
import java.io.IOException;

public class Struk {

    private static final NumberFormat RUPIAH =
            NumberFormat.getCurrencyInstance(
                    new Locale("id", "ID")
            );

    public static String buatIsiStruk(
            Transaksi transaksi,
            String metode,
            double jumlahBayar,
            double kembalian,
            String referensi) {

        StringBuilder isi = new StringBuilder();

        isi.append("====================================\n");
        isi.append("             SINAR MART             \n");
        isi.append("       TOKO KEBUTUHAN SEHARI-HARI    \n");
        isi.append("====================================\n");

        isi.append("No. Transaksi : ")
                .append(transaksi.getNomorTransaksi())
                .append("\n");

        isi.append("Tanggal       : ")
                .append(LocalDateTime.now().format(
                        DateTimeFormatter.ofPattern(
                                "dd-MM-yyyy HH:mm:ss"
                        )
                ))
                .append("\n");

        isi.append("------------------------------------\n");
        isi.append("DAFTAR BELANJA\n");
        isi.append("------------------------------------\n");

        for (DetailTransaksi detail :
                transaksi.getDaftarDetail()) {

            isi.append(detail.getBarang().getNama())
                    .append("\n");

            isi.append(detail.getJumlah())
                    .append(" x ")
                    .append(RUPIAH.format(
                            detail.getHargaSaatTransaksi()
                    ))
                    .append(" = ")
                    .append(RUPIAH.format(
                            detail.hitungSubtotal()
                    ))
                    .append("\n\n");
        }

        isi.append("------------------------------------\n");

        isi.append("Subtotal      : ")
                .append(RUPIAH.format(transaksi.getSubtotal()))
                .append("\n");

        isi.append("Diskon        : ")
                .append(RUPIAH.format(transaksi.getDiskon()))
                .append("\n");

        isi.append("TOTAL         : ")
                .append(RUPIAH.format(transaksi.getTotal()))
                .append("\n");

        isi.append("------------------------------------\n");

        isi.append("Metode Bayar  : ")
                .append(metode)
                .append("\n");

        isi.append("Jumlah Bayar  : ")
                .append(RUPIAH.format(jumlahBayar))
                .append("\n");

        if ("Tunai".equals(metode)) {
            isi.append("Kembalian     : ")
                    .append(RUPIAH.format(kembalian))
                    .append("\n");
        } else {
            isi.append("Referensi     : ")
                    .append(referensi)
                    .append("\n");
        }

        isi.append("====================================\n");
        isi.append("       TERIMA KASIH TELAH BELANJA    \n");
        isi.append("          SELAMAT DATANG KEMBALI     \n");
        isi.append("====================================\n");

        return isi.toString();
    }

    public static void simpan(
            String nomorTransaksi,
            String isiStruk) throws IOException {

        Path folder = Paths.get("struk");

        Files.createDirectories(folder);

        String namaFile = nomorTransaksi.replaceAll(
                "[^a-zA-Z0-9-]", "_"
        );

        Path file = folder.resolve(
                namaFile + ".txt"
        );

        // Mencegah struk transaksi yang sama ditulis ulang.
        if (Files.exists(file)) {
            throw new IOException(
                    "Struk transaksi sudah pernah disimpan!"
            );
        }

        Files.writeString(
                file,
                isiStruk,
                StandardCharsets.UTF_8
        );
    }
}
