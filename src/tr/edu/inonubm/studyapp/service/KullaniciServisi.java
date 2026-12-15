package tr.edu.inonubm.studyapp.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.function.IntSupplier;
import tr.edu.inonubm.studyapp.model.Kullanici;
import tr.edu.inonubm.studyapp.structure.CiftYonluBagliListe;

/** Kayıt ve giriş işlemlerini ekranlardan bağımsız yürütür. */
public class KullaniciServisi {
    private final CiftYonluBagliListe<Kullanici> kullanicilar;
    private final IntSupplier yeniKullaniciId;
    private final Runnable kaydet;

    public KullaniciServisi(CiftYonluBagliListe<Kullanici> kullanicilar,
                            IntSupplier yeniKullaniciId, Runnable kaydet) {
        this.kullanicilar = kullanicilar;
        this.yeniKullaniciId = yeniKullaniciId;
        this.kaydet = kaydet;
    }

    public Kullanici kayitOl(String kullaniciAdi, String ad, String soyad,
                             String bolum, int sinif, String sifre, String rol) {
        metinDogrula(kullaniciAdi, "Kullanıcı adı");
        metinDogrula(ad, "Ad");
        metinDogrula(soyad, "Soyad");
        metinDogrula(bolum, "Bölüm");
        if (sifre == null || sifre.isBlank() || sinif < 1) {
            throw new IllegalArgumentException("Şifre ve sınıf bilgisi gerekli.");
        }
        if (!"KULLANICI".equals(rol) && !"YONETICI".equals(rol)
                && !"Öğrenci".equals(rol) && !"Yönetici".equals(rol)) {
            throw new IllegalArgumentException("Rol geçersiz.");
        }
        for (Kullanici mevcut : kullanicilar.listele()) {
            if (mevcut.getKullaniciAdi() != null
                    && mevcut.getKullaniciAdi().equalsIgnoreCase(kullaniciAdi.trim())) {
                throw new IllegalArgumentException("Bu kullanıcı adı kullanılıyor.");
            }
        }
        Kullanici yeni = new Kullanici(yeniKullaniciId.getAsInt());
        yeni.setKullaniciAdi(kullaniciAdi.trim());
        yeni.setAd(ad.trim());
        yeni.setSoyad(soyad.trim());
        yeni.setBolum(bolum.trim());
        yeni.setSinif(sinif);
        yeni.setSifreOzeti(sifreOzeti(sifre));
        yeni.setRol("Öğrenci".equals(rol) ? "KULLANICI"
                : "Yönetici".equals(rol) ? "YONETICI" : rol);
        kullanicilar.ekle(yeni);
        kaydet.run();
        return yeni;
    }

    public Kullanici girisYap(String kullaniciAdi, String sifre) {
        if (kullaniciAdi == null || sifre == null) return null;
        String ozet = sifreOzeti(sifre);
        for (Kullanici kullanici : kullanicilar.listele()) {
            if (kullaniciAdi.equalsIgnoreCase(kullanici.getKullaniciAdi())
                    && ozet.equals(kullanici.getSifreOzeti())) {
                return kullanici;
            }
        }
        return null;
    }

    public boolean yoneticiMi(Kullanici kullanici) {
        return kullanici != null && ("YONETICI".equals(kullanici.getRol())
                || "Yönetici".equals(kullanici.getRol()));
    }

    public List<Kullanici> tumKullanicilar() {
        return kullanicilar.listele();
    }

    private void metinDogrula(String deger, String alan) {
        if (deger == null || deger.isBlank() || deger.contains(";")) {
            throw new IllegalArgumentException(alan + " boş olamaz veya ; içeremez.");
        }
    }

    private String sifreOzeti(String sifre) {
        try {
            byte[] baytlar = MessageDigest.getInstance("SHA-256")
                    .digest(sifre.getBytes(StandardCharsets.UTF_8));
            StringBuilder sonuc = new StringBuilder();
            for (byte bayt : baytlar) sonuc.append(String.format("%02x", bayt & 255));
            return sonuc.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Şifre özeti oluşturulamadı.", e);
        }
    }
}
