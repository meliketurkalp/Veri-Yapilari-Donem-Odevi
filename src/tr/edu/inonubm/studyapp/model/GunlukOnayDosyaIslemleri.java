package tr.edu.inonubm.studyapp.model;

import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class GunlukOnayDosyaIslemleri {
    private static final String DOSYA_YOLU = "data/gunluk_onaylar.txt";

    // 1. EKLEME
    public static void ekle(GunlukOnay onay) {
        File dosya = new File(DOSYA_YOLU);
        if (dosya.getParentFile() != null) dosya.getParentFile().mkdirs();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(dosya, true))) {
            writer.write(onay.dosyayaFormatla());
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Günlük onay yazma hatası: " + e.getMessage());
        }
    }

    // 2. OKUMA
        public static List<GunlukOnay> tumunuOku() {
        List<GunlukOnay> liste = new ArrayList<>();
        File dosya = new File(DOSYA_YOLU);
        if (!dosya.exists()) {
            try {
                if (dosya.getParentFile() != null) dosya.getParentFile().mkdirs();
                dosya.createNewFile();
            } catch (IOException e) {
                System.out.println("Dosya oluşturulamadı: " + e.getMessage());
            }
            return liste;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(dosya))) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                if (satir.trim().isEmpty()) continue;
                try {
                    liste.add(GunlukOnay.dosyadanOlustur(satir));
                } catch (Exception e) {
                    System.out.println("Bozuk günlük onay satırı atlandı: " + satir);
                }
            }
        } catch (IOException e) {
            System.out.println("Günlük onay okuma hatası: " + e.getMessage());
        }
        return liste;
    }


    // 3. EKRANA YAZDIRMA
    public static void yazdir() {
        for (GunlukOnay o : tumunuOku()) {
            System.out.println(o);
        }
    }

    // 4. ARAMA (onayId'ye göre)
    public static GunlukOnay ara(int onayId) {
        for (GunlukOnay o : tumunuOku()) {
            if (o.onayId == onayId) return o;
        }
        return null;
    }

    // 5. GÜNCELLEME (Örn: Onay durumunu true yapıp o anki saati kaydeder)
    public static boolean onaylaVeGuncelle(int onayId, boolean onayDurumu) {
        List<GunlukOnay> liste = tumunuOku();
        boolean bulundu = false;

        for (GunlukOnay o : liste) {
            if (o.onayId == onayId) {
                o.onaylandiMi = onayDurumu;
                o.onayZamani = onayDurumu ? LocalDateTime.now() : null;
                bulundu = true;
                break;
            }
        }

        if (bulundu) dosyayiYenidenYaz(liste);
        return bulundu;
    }

    // 6. SİLME
    public static boolean sil(int onayId) {
        List<GunlukOnay> liste = tumunuOku();
        boolean silindi = liste.removeIf(o -> o.onayId == onayId);
        if (silindi) dosyayiYenidenYaz(liste);
        return silindi;
    }

    private static void dosyayiYenidenYaz(List<GunlukOnay> liste) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DOSYA_YOLU, false))) {
            for (GunlukOnay o : liste) {
                writer.write(o.dosyayaFormatla());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Dosya güncelleme hatası: " + e.getMessage());
        }
    }
}
