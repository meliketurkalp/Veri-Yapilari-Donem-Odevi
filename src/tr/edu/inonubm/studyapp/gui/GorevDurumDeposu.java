package tr.edu.inonubm.studyapp.gui;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.function.IntPredicate;
import java.util.List;
import java.util.Map;

/**
 * Plan kimliğine göre görev durumunu tutar: BEKLIYOR, TAMAMLANDI, ERTELENDI.
 * Durumlar tüm ekranlar arasında paylaşılır. Ertelenen görev için yarına açılan planın kimliği de saklanır
 * (aktarımı geri alabilmek için). Dosya satırı: planId;DURUM  veya  planId;ERTELENDI;kopyaPlanId
 */
public class GorevDurumDeposu {

    private static final Path DOSYA = Paths.get("data", "gorev_durumlari.txt");
    private static final Map<Integer, String> DURUMLAR = new HashMap<>();
    private static final Map<Integer, Integer> KOPYALAR = new HashMap<>();
    private static boolean yuklendi = false;

    public GorevDurumDeposu() {
        yukle();
    }

    public String al(int planId) {
        return DURUMLAR.getOrDefault(planId, "BEKLIYOR");
    }

    public synchronized void ayarla(int planId, String durum) {
        DURUMLAR.put(planId, durum);
        if (!"ERTELENDI".equals(durum)) KOPYALAR.remove(planId);
        kaydet();
    }

    /** Görevi ertelenmiş işaretler ve yarına açılan kopya planın kimliğini kaydeder. */
    public synchronized void ertele(int planId, int kopyaPlanId) {
        DURUMLAR.put(planId, "ERTELENDI");
        KOPYALAR.put(planId, kopyaPlanId);
        kaydet();
    }

    /** Yeni eklenen plan: aynı kimlikten kalmış eski durum ve ertelenme bağını temizler. */
    public synchronized void yeniPlan(int planId) {
        KOPYALAR.values().removeIf(v -> v == planId);
        ayarla(planId, "BEKLIYOR");
    }

    /** Bu plan ertelenen bir görevin tekrarıysa kaynak planın kimliği; değilse null. */
    public Integer kaynakId(int planId) {
        for (Map.Entry<Integer, Integer> e : KOPYALAR.entrySet()) {
            if (e.getValue() == planId) return e.getKey();
        }
        return null;
    }

    /** Kopyası silinmiş ertelemeleri onarır: kaynak görev yeniden bekliyor olur, bağ silinir. */
    public synchronized void onar(IntPredicate planVarMi) {
        boolean degisti = false;
        for (Iterator<Map.Entry<Integer, Integer>> it = KOPYALAR.entrySet().iterator(); it.hasNext();) {
            Map.Entry<Integer, Integer> e = it.next();
            if (!planVarMi.test(e.getValue())) {
                DURUMLAR.put(e.getKey(), "BEKLIYOR");
                it.remove();
                degisti = true;
            }
        }
        if (degisti) kaydet();
    }

    /** Ertelenen görevin yarına açılan kopyasının kimliği; bilinmiyorsa null. */
    public Integer kopyaId(int planId) {
        return KOPYALAR.get(planId);
    }

    private static synchronized void yukle() {
        if (yuklendi) return;
        yuklendi = true;
        if (!Files.exists(DOSYA)) return;
        try {
            for (String satir : Files.readAllLines(DOSYA, StandardCharsets.UTF_8)) {
                String[] p = satir.trim().split(";");
                if (p.length >= 2) {
                    int id = Integer.parseInt(p[0]);
                    DURUMLAR.put(id, p[1]);
                    if (p.length == 3) KOPYALAR.put(id, Integer.parseInt(p[2]));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Durum dosyası okuma hatası: " + e.getMessage());
        }
    }

    private static void kaydet() {
        try {
            Files.createDirectories(DOSYA.getParent());
            List<String> satirlar = new ArrayList<>();
            for (Map.Entry<Integer, String> e : DURUMLAR.entrySet()) {
                Integer kopya = KOPYALAR.get(e.getKey());
                satirlar.add(e.getKey() + ";" + e.getValue() + (kopya == null ? "" : ";" + kopya));
            }
            Files.write(DOSYA, satirlar, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Durum dosyası yazma hatası: " + e.getMessage());
        }
    }
}
