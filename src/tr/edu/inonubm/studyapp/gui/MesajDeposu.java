package tr.edu.inonubm.studyapp.gui;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Tebrik mesajlarını data/mesajlar.txt içinde tutar. Satır: alici;gonderen;tarih;okundu;metin */
public class MesajDeposu {

    private static final Path DOSYA = Paths.get("data", "mesajlar.txt");

    private MesajDeposu() { }

    public static void gonder(String alici, String gonderen, String metin) throws IOException {
        Files.createDirectories(DOSYA.getParent());
        String temiz = metin.replace("\n", " ").trim();
        String satir = alici + ";" + gonderen + ";" + LocalDate.now() + ";0;" + temiz
                + System.lineSeparator();
        Files.write(DOSYA, satir.getBytes(StandardCharsets.UTF_8),
                java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
    }

    /** Alıcının okunmamış mesajlarını döndürür ve okundu olarak işaretler. */
    public static List<String> okunmamisleriAl(String alici) {
        List<String> sonuc = new ArrayList<>();
        if (!Files.exists(DOSYA)) return sonuc;
        try {
            List<String> yeni = new ArrayList<>();
            for (String satir : Files.readAllLines(DOSYA, StandardCharsets.UTF_8)) {
                String[] p = satir.split(";", 5);
                if (p.length == 5 && p[0].equals(alici) && p[3].equals("0")) {
                    sonuc.add(p[1] + " (" + p[2] + "):\n" + p[4]);
                    yeni.add(p[0] + ";" + p[1] + ";" + p[2] + ";1;" + p[4]);
                } else {
                    yeni.add(satir);
                }
            }
            Files.write(DOSYA, yeni, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Mesaj dosyası hatası: " + e.getMessage());
        }
        return sonuc;
    }

    /** Alıcının tüm mesajlarını (okunmuş ve okunmamış) döndürür. */
    public static List<String> tumunuAl(String alici) {
        List<String> sonuc = new ArrayList<>();
        if (!Files.exists(DOSYA)) return sonuc;
        try {
            for (String satir : Files.readAllLines(DOSYA, StandardCharsets.UTF_8)) {
                String[] p = satir.split(";", 5);
                if (p.length == 5 && p[0].equals(alici)) {
                    sonuc.add(p[1] + " (" + p[2] + "):\n" + p[4]);
                }
            }
        } catch (IOException e) {
            System.out.println("Mesaj dosyası hatası: " + e.getMessage());
        }
        return sonuc;
    }
}
