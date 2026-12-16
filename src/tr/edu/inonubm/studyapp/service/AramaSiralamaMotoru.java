package tr.edu.inonubm.studyapp.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import tr.edu.inonubm.studyapp.model.CalismaPlani;

/** Plan listesinde arama, filtreleme ve sıralama yapar. */
public class AramaSiralamaMotoru {
    private static final Locale TR = Locale.forLanguageTag("tr");

    /** Doğrusal arama O(n): ders adı veya konuda geçen metne göre filtreler. Her zaman yeni liste döndürür. */
    public static List<CalismaPlani> ara(List<CalismaPlani> planlar, String metin) {
        List<CalismaPlani> sonuc = new ArrayList<>();
        if (metin == null || metin.trim().isEmpty()) {
            sonuc.addAll(planlar);
            return sonuc;
        }
        String aranan = sadelestir(metin);
        for (CalismaPlani p : planlar) {
            if (sadelestir(p.getDersAdi()).contains(aranan)
                    || sadelestir(p.getKonu()).contains(aranan)) {
                sonuc.add(p);
            }
        }
        return sonuc;
    }

    /**
     * Aramada büyük/küçük harf ve Türkçe karakter farkını yok sayar:
     * "Ağaç", "AGAC", "agaç" ve "ağac" aynı şekilde eşleşir (ğ=g, ı=i, ş=s, ç=c, ö=o, ü=u).
     */
    static String sadelestir(String metin) {
        String s = metin == null ? "" : metin.trim().toLowerCase(TR).replace('ı', 'i');
        s = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD);
        return s.replaceAll("\\p{M}", "");
    }

    /** Belirli bir güne ait planları getirir. */
    public static List<CalismaPlani> tariheGoreFiltrele(List<CalismaPlani> planlar, LocalDate tarih) {
        List<CalismaPlani> sonuc = new ArrayList<>();
        for (CalismaPlani p : planlar) {
            if (p.getPlanTarihi().equals(tarih)) sonuc.add(p);
        }
        return sonuc;
    }

    /** Insertion sort (kararlı): tarihe göre eskiden yeniye. */
    public static void tariheGoreSirala(List<CalismaPlani> liste) {
        for (int i = 1; i < liste.size(); i++) {
            CalismaPlani anahtar = liste.get(i);
            int j = i - 1;
            while (j >= 0 && liste.get(j).getPlanTarihi().isAfter(anahtar.getPlanTarihi())) {
                liste.set(j + 1, liste.get(j));
                j--;
            }
            liste.set(j + 1, anahtar);
        }
    }

    /** Insertion sort (kararlı): hedef süreye göre uzundan kısaya. */
    public static void sureyeGoreSirala(List<CalismaPlani> liste) {
        for (int i = 1; i < liste.size(); i++) {
            CalismaPlani anahtar = liste.get(i);
            int j = i - 1;
            while (j >= 0 && liste.get(j).getHedefSureDakika() < anahtar.getHedefSureDakika()) {
                liste.set(j + 1, liste.get(j));
                j--;
            }
            liste.set(j + 1, anahtar);
        }
    }
}