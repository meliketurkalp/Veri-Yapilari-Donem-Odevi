package tr.edu.inonubm.studyapp.model;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class CalismaKaydiDosyaIslemleri {
    private static final String DOSYA_YOLU = "data/calisma_kayitlari.txt";

    public static void ekle(CalismaKaydi kayit) {
        File dosya = new File(DOSYA_YOLU);
        if (dosya.getParentFile() != null) dosya.getParentFile().mkdirs();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(dosya, true))) {
            writer.write(kayit.dosyayaFormatla());
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Çalışma kaydı yazma hatası: " + e.getMessage());
        }
    }

    
        public static List<CalismaKaydi> tumunuOku() {
        List<CalismaKaydi> liste = new ArrayList<>();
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
                    liste.add(CalismaKaydi.dosyadanOlustur(satir));
                } catch (Exception e) {
                    System.out.println("Bozuk çalışma kaydı satırı atlandı: " + satir);
                }
            }
        } catch (IOException e) {
            System.out.println("Çalışma kaydı okuma hatası: " + e.getMessage());
        }
        return liste;
    }

   

    public static void yazdir() {
        for (CalismaKaydi k : tumunuOku()) {
            System.out.println(k);
        }
    }

    public static CalismaKaydi ara(int kayitId) {
        for (CalismaKaydi k : tumunuOku()) {
            if (k.kayitId == kayitId) return k;
        }
        return null;
    }

    public static boolean guncelle(CalismaKaydi guncelKayit) {
        List<CalismaKaydi> liste = tumunuOku();
        boolean bulundu = false;
        for (int i = 0; i < liste.size(); i++) {
            if (liste.get(i).kayitId == guncelKayit.kayitId) {
                liste.set(i, guncelKayit);
                bulundu = true;
                break;
            }
        }
        if (bulundu) dosyayiYenidenYaz(liste);
        return bulundu;
    }

    public static boolean sil(int kayitId) {
        List<CalismaKaydi> liste = tumunuOku();
        boolean silindi = liste.removeIf(k -> k.kayitId == kayitId);
        if (silindi) dosyayiYenidenYaz(liste);
        return silindi;
    }

    private static void dosyayiYenidenYaz(List<CalismaKaydi> liste) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DOSYA_YOLU, false))) {
            for (CalismaKaydi k : liste) {
                writer.write(k.dosyayaFormatla());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Dosya güncelleme hatası: " + e.getMessage());
        }
    }
}
