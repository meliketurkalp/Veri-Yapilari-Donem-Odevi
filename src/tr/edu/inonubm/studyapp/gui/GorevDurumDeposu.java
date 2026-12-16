package tr.edu.inonubm.studyapp.gui;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Plan kimliğine göre görev durumunu tutar: BEKLIYOR, TAMAMLANDI, ERTELENDI. */
public class GorevDurumDeposu {

    private static final Path DOSYA = Paths.get("data", "gorev_durumlari.txt");
    private final Map<Integer, String> durumlar = new HashMap<>();

    public GorevDurumDeposu() {
        yukle();
    }

    public String al(int planId) {
        return durumlar.getOrDefault(planId, "BEKLIYOR");
    }

    public void ayarla(int planId, String durum) {
        durumlar.put(planId, durum);
        kaydet();
    }

    private void yukle() {
        if (!Files.exists(DOSYA)) return;
        try {
            for (String satir : Files.readAllLines(DOSYA, StandardCharsets.UTF_8)) {
                String[] p = satir.split(";");
                if (p.length == 2) durumlar.put(Integer.parseInt(p[0]), p[1]);
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Durum dosyası okuma hatası: " + e.getMessage());
        }
    }

    private void kaydet() {
        try {
            Files.createDirectories(DOSYA.getParent());
            List<String> satirlar = new ArrayList<>();
            for (Map.Entry<Integer, String> e : durumlar.entrySet()) {
                satirlar.add(e.getKey() + ";" + e.getValue());
            }
            Files.write(DOSYA, satirlar, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Durum dosyası yazma hatası: " + e.getMessage());
        }
    }
}