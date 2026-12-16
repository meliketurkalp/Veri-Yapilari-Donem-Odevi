package tr.edu.inonubm.studyapp.model;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class KullaniciDosyaIslemleri {
    private static final String DOSYA_YOLU = "data/kullanicilar.txt";

    // EKLEME
    public static void ekle(Kullanici kullanici) {
        File dosya = new File(DOSYA_YOLU);
        if (dosya.getParentFile() != null) dosya.getParentFile().mkdirs();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(dosya, true))) {
            writer.write(kullanici.dosyayaFormatla());
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Kullanıcı yazma hatası: " + e.getMessage());
        }
    }

    // OKUMA
       public static List<Kullanici> tumunuOku() {
        List<Kullanici> liste = new ArrayList<>();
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
                    liste.add(Kullanici.dosyadanOlustur(satir));
                } catch (Exception e) {
                    System.out.println("Bozuk kullanıcı satırı atlandı: " + satir);
                }
            }
        } catch (IOException e) {
            System.out.println("Kullanıcı okuma hatası: " + e.getMessage());
        }
        return liste;
    }


    // EKRANA YAZDIRMA
    public static void yazdir() {
        for (Kullanici k : tumunuOku()) {
            System.out.println(k);
        }
    }

    // ARAMA (kullaniciId'ye göre)
    public static Kullanici ara(int kullaniciId) {
        for (Kullanici k : tumunuOku()) {
            if (k.kullaniciId == kullaniciId) return k;
        }
        return null;
    }

    // GÜNCELLEME
    public static boolean guncelle(Kullanici guncelKullanici) {
        List<Kullanici> liste = tumunuOku();
        boolean bulundu = false;
        for (int i = 0; i < liste.size(); i++) {
            if (liste.get(i).kullaniciId == guncelKullanici.kullaniciId) {
                liste.set(i, guncelKullanici);
                bulundu = true;
                break;
            }
        }
        if (bulundu) dosyayiYenidenYaz(liste);
        return bulundu;
    }

    // SİLME
    public static boolean sil(int kullaniciId) {
        List<Kullanici> liste = tumunuOku();
        boolean silindi = liste.removeIf(k -> k.kullaniciId == kullaniciId);
        if (silindi) dosyayiYenidenYaz(liste);
        return silindi;
    }

    private static void dosyayiYenidenYaz(List<Kullanici> liste) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DOSYA_YOLU, false))) {
            for (Kullanici k : liste) {
                writer.write(k.dosyayaFormatla());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Dosya güncelleme hatası: " + e.getMessage());
        }
    }
}
