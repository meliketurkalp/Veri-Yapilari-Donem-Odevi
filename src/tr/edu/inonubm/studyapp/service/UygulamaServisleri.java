package tr.edu.inonubm.studyapp.service;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntPredicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import tr.edu.inonubm.studyapp.model.CalismaKaydi;
import tr.edu.inonubm.studyapp.model.CalismaPlani;
import tr.edu.inonubm.studyapp.model.GunlukOnay;
import tr.edu.inonubm.studyapp.model.Kullanici;
import tr.edu.inonubm.studyapp.structure.CiftYonluBagliListe;
import tr.edu.inonubm.studyapp.structure.KimlikIsimTablosu;

/**
 * Ekranların ortak kullandığı servisleri ve ortak veri yapılarını tek yerde toplar.
 * Kullanıcı, plan, çalışma kaydı ve günlük onay listeleri açılışta dosyalardan yüklenir;
 * ekranlar bu sınıf üzerinden Diyar'ın ve Melike'nin servislerine ulaşır.
 */
public final class UygulamaServisleri {

    private static final Path KULLANICI_DOSYASI = Paths.get("data", "kullanicilar.txt");
    private static final Path KAYIT_DOSYASI = Paths.get("data", "calisma_kayitlari.txt");
    private static final Path ONAY_DOSYASI = Paths.get("data", "gunluk_onaylar.txt");
    // Eski (ad:sifre:rol) biçimli giriş dosyası ve eski profil dosyası: sadece bir kerelik taşıma için okunur
    private static final Path ESKI_KULLANICI_DOSYASI = Paths.get("kullanicilar.txt");
    private static final Path ESKI_PROFIL_DOSYASI = Paths.get("data", "ogrenci_bilgileri.txt");

    private static UygulamaServisleri ornek;

    public static synchronized UygulamaServisleri getir() {
        if (ornek == null) ornek = new UygulamaServisleri();
        return ornek;
    }

    private final CiftYonluBagliListe<Kullanici> kullanicilar = new CiftYonluBagliListe<>();
    private final CiftYonluBagliListe<CalismaPlani> planlar = new CiftYonluBagliListe<>("data/calisma_planlari.txt");
    private final CiftYonluBagliListe<CalismaKaydi> kayitlar = new CiftYonluBagliListe<>();
    private final CiftYonluBagliListe<GunlukOnay> onaylar = new CiftYonluBagliListe<>();

    private final KullaniciServisi kullaniciServisi;
    private final PlanServisi planServisi;
    private final HesaplamaMotoru hesaplamaMotoru;
    private final GunlukTakipServisi gunlukTakipServisi;
    private final KayitServisi kayitServisi;

    private int siradakiKullaniciId = -1; // taşıma sırasında eski kimliği korumak için

    private UygulamaServisleri() {
        kullanicilariYukle();
        planlar.dosyadanYukle();
        for (String satir : oku(KAYIT_DOSYASI)) kayitlar.ekle(CalismaKaydi.dosyadanOlustur(satir));
        for (String satir : oku(ONAY_DOSYASI)) onaylar.ekle(GunlukOnay.dosyadanOlustur(satir));

        kullaniciServisi = new KullaniciServisi(kullanicilar, this::yeniKullaniciId, this::kullanicilariKaydet);
        planServisi = new PlanServisi(planlar);
        hesaplamaMotoru = new HesaplamaMotoru(planlar, kayitlar);
        gunlukTakipServisi = new GunlukTakipServisi(onaylar, planlar, kayitlar, hesaplamaMotoru,
                this::yeniOnayId, this::onaylariKaydet);
        kayitServisi = new KayitServisi(kayitlar, planlar, gunlukTakipServisi,
                this::yeniKayitId, this::kayitlariKaydet);

        eskiKullanicilariTasi();
    }

    // ---------- ERİŞİM ----------

    public KullaniciServisi kullaniciServisi() { return kullaniciServisi; }
    public PlanServisi planServisi() { return planServisi; }
    public HesaplamaMotoru hesaplama() { return hesaplamaMotoru; }
    public GunlukTakipServisi gunlukTakip() { return gunlukTakipServisi; }
    public KayitServisi kayitServisi() { return kayitServisi; }
    public CiftYonluBagliListe<CalismaPlani> planlar() { return planlar; }
    public CiftYonluBagliListe<Kullanici> kullanicilar() { return kullanicilar; }

    /**
     * Şifremi unuttum: kullanıcı adı, ad ve soyad kayıtla eşleşirse yeni şifre kaydedilir.
     * Hangi bilginin yanlış olduğu özellikle söylenmez.
     */
    public void sifreSifirla(String kullaniciAdi, String ad, String soyad, String yeniSifre) {
        Kullanici k = kullaniciBul(kullaniciAdi == null ? null : kullaniciAdi.trim());
        if (k == null || !ayniMetin(k.getAd(), ad) || !ayniMetin(k.getSoyad(), soyad)) {
            throw new IllegalArgumentException("Girilen bilgiler kayıtlarla eşleşmiyor.");
        }
        if (yeniSifre == null || yeniSifre.isBlank()) {
            throw new IllegalArgumentException("Yeni şifre boş olamaz.");
        }
        k.setSifreOzeti(sha256(yeniSifre));
        kullanicilariKaydet();
    }

    /** Ad/soyad karşılaştırması: büyük-küçük harf ve Türkçe karakter (İ/I, ı/i, ğ/g...) farkı yok sayılır. */
    private static boolean ayniMetin(String a, String b) {
        return a != null && b != null && sadelestir(a).equals(sadelestir(b));
    }

    private static String sadelestir(String metin) {
        String s = metin.trim().toLowerCase(Locale.forLanguageTag("tr")).replace('ı', 'i');
        return java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }

    // KullaniciServisi ile aynı SHA-256 özeti (şifreler özetlenerek saklanır)
    private static String sha256(String metin) {
        try {
            byte[] baytlar = MessageDigest.getInstance("SHA-256")
                    .digest(metin.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : baytlar) sb.append(String.format("%02x", b & 255));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Şifre özeti oluşturulamadı.", e);
        }
    }

    /** Kullanıcı kimliği -> kullanıcı adı eşlemesini Merve'nin karma tablosunda (HashTable) hazırlar. */
    public KimlikIsimTablosu kullaniciIsimTablosu() {
        KimlikIsimTablosu tablo = new KimlikIsimTablosu();
        for (Kullanici k : kullanicilar.listele()) tablo.ekle(k.getKullaniciId(), k.getKullaniciAdi());
        tablo.dosyayakaydet(); // eklenen satır dosyaya kayıt işlemi için eklendi
        return tablo;
    }

    public Kullanici kullaniciBul(String kullaniciAdi) {
        if (kullaniciAdi == null) return null;
        for (Kullanici k : kullanicilar.listele()) {
            if (kullaniciAdi.equalsIgnoreCase(k.getKullaniciAdi())) return k;
        }
        return null;
    }

    public Kullanici kullaniciBul(int kullaniciId) {
        for (Kullanici k : kullanicilar.listele()) {
            if (k.getKullaniciId() == kullaniciId) return k;
        }
        return null;
    }

    // ---------- GÖREV TAMAMLAMA (arayüzdeki ✔ işareti -> çalışma kaydı) ----------

    /** Görev ✔ yapılınca hedef süre kadar çalışma kaydı oluşturur (aynı plan için tekrar eklemez). */
    public void gorevTamamlandi(int kullaniciId, int planId, LocalDate tarih, int dakika) {
        if (planKaydiVarMi(planId)) return;
        kayitServisi.kayitEkle(kullaniciId, planId, tarih, dakika, "Görev tamamlandı");
    }

    /** ✔ geri alınınca plana ait çalışma kayıtlarını siler. */
    public void gorevTamamlanmadi(int kullaniciId, int planId) {
        for (CalismaKaydi k : new ArrayList<>(kayitlar.listele())) {
            if (k.getPlanId() == planId) kayitServisi.kayitSil(kullaniciId, k.getKayitId());
        }
    }

    /**
     * Daha önce (kayıt sistemi yokken) ✔ yapılmış görevler için, plan tarihine çalışma kaydı açar.
     * Böylece HesaplamaMotoru eski tamamlanmışları da sayar.
     */
    public void tamamlanmisPlanlariKayitla(IntPredicate tamamlandiMi) {
        boolean degisti = false;
        for (CalismaPlani p : planlar.listele()) {
            if (tamamlandiMi.test(p.getPlanId()) && !planKaydiVarMi(p.getPlanId())) {
                CalismaKaydi k = new CalismaKaydi(yeniKayitId(), p.getPlanId());
                k.setCalisilanTarih(p.getPlanTarihi());
                k.setGerceklesenSureDakika(p.getHedefSureDakika());
                k.setAciklama("Görev tamamlandı");
                kayitlar.ekle(k);
                degisti = true;
            }
        }
        if (degisti) kayitlariKaydet();
    }

    private boolean planKaydiVarMi(int planId) {
        for (CalismaKaydi k : kayitlar.listele()) {
            if (k.getPlanId() == planId) return true;
        }
        return false;
    }

    // ---------- KULLANICI SİLME ----------

    /** Kullanıcıyı, planlarını ve o planların çalışma kayıtlarını siler. */
    public boolean kullaniciSil(int kullaniciId) {
        Kullanici k = kullaniciBul(kullaniciId);
        if (k == null) return false;
        List<Integer> planIdleri = new ArrayList<>();
        for (CalismaPlani p : planlar.listele()) {
            if (p.getKullaniciId() == kullaniciId) planIdleri.add(p.getPlanId());
        }
        for (int planId : planIdleri) {
            for (CalismaKaydi kayit : new ArrayList<>(kayitlar.listele())) {
                if (kayit.getPlanId() == planId) kayitlar.sil(kayit);
            }
            planServisi.planSil(planId);
        }
        kayitlariKaydet();
        kullanicilar.sil(k);
        kullanicilariKaydet();
        return true;
    }

    // ---------- KİMLİK ÜRETİCİLER ----------

    private int yeniKullaniciId() {
        if (siradakiKullaniciId > 0) return siradakiKullaniciId;
        int en = 0;
        for (Kullanici k : kullanicilar.listele()) en = Math.max(en, k.getKullaniciId());
        return en + 1;
    }

    private int yeniKayitId() {
        int en = 0;
        for (CalismaKaydi k : kayitlar.listele()) en = Math.max(en, k.getKayitId());
        return en + 1;
    }

    private int yeniOnayId() {
        int en = 0;
        for (GunlukOnay o : onaylar.listele()) en = Math.max(en, o.getOnayId());
        return en + 1;
    }

    // ---------- DOSYA İŞLEMLERİ (UTF-8) ----------

    private void kullanicilariYukle() {
        for (String satir : oku(KULLANICI_DOSYASI)) {
            try {
                kullanicilar.ekle(Kullanici.dosyadanOlustur(satir));
            } catch (RuntimeException e) {
                System.out.println("Kullanıcı satırı atlandı: " + satir);
            }
        }
    }

    private void kullanicilariKaydet() {
        List<String> satirlar = new ArrayList<>();
        for (Kullanici k : kullanicilar.listele()) satirlar.add(k.dosyayaFormatla());
        yaz(KULLANICI_DOSYASI, satirlar);
    }

    private void kayitlariKaydet() {
        List<String> satirlar = new ArrayList<>();
        for (CalismaKaydi k : kayitlar.listele()) satirlar.add(k.dosyayaFormatla());
        yaz(KAYIT_DOSYASI, satirlar);
    }

    private void onaylariKaydet() {
        List<String> satirlar = new ArrayList<>();
        for (GunlukOnay o : onaylar.listele()) satirlar.add(o.dosyayaFormatla());
        yaz(ONAY_DOSYASI, satirlar);
    }

    private static List<String> oku(Path dosya) {
        List<String> sonuc = new ArrayList<>();
        if (!Files.exists(dosya)) return sonuc;
        try {
            for (String s : Files.readAllLines(dosya, StandardCharsets.UTF_8)) {
                if (!s.trim().isEmpty()) sonuc.add(s);
            }
        } catch (IOException e) {
            System.out.println("Okuma hatası (" + dosya + "): " + e.getMessage());
        }
        return sonuc;
    }

    private static void yaz(Path dosya, List<String> satirlar) {
        try {
            if (dosya.getParent() != null) Files.createDirectories(dosya.getParent());
            Files.write(dosya, satirlar, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Yazma hatası (" + dosya + "): " + e.getMessage());
        }
    }

    // ---------- ESKİ HESAPLARI TAŞIMA ----------

    /**
     * Eski "kullanici:sifre:rol" dosyasındaki hesapları (şifreleri özetlenerek) yeni kullanıcı
     * listesine aktarır. Eski dosyadaki satır numarası kullanıcı kimliği olarak korunur; böylece
     * mevcut planlar doğru kişide kalır. Sadece yeni kullanıcı dosyası boşken, bir kere çalışır.
     */
    private void eskiKullanicilariTasi() {
        if (!kullanicilar.bosMu() || !Files.exists(ESKI_KULLANICI_DOSYASI)) return;

        java.util.Map<String, String[]> profiller = new java.util.HashMap<>();
        for (String s : oku(ESKI_PROFIL_DOSYASI)) {
            String[] p = s.split(";", -1);
            if (p.length == 5) profiller.put(p[0], p);
        }

        int no = 0;
        try {
            for (String satir : Files.readAllLines(ESKI_KULLANICI_DOSYASI, java.nio.charset.Charset.defaultCharset())) {
                no++;
                String[] p = satir.split(":");
                if (p.length != 3) continue; // silinmiş/boş satır: numarası atlanır
                String ad = p[0], sifre = p[1], rol = p[2];
                String[] pr = profiller.get(ad);
                boolean ogrenci = "Öğrenci".equals(rol);
                String adi = ogrenci && pr != null ? pr[1] : ad;
                String soyadi = ogrenci && pr != null ? pr[2] : (ogrenci ? "Bilinmiyor" : "Yönetici");
                String bolum = ogrenci && pr != null ? pr[3] : "Bilinmiyor";
                int sinif = ogrenci && pr != null ? ilkSayi(pr[4]) : 1;
                try {
                    siradakiKullaniciId = no;
                    kullaniciServisi.kayitOl(ad, adi, soyadi, bolum, sinif, sifre, rol);
                } catch (RuntimeException e) {
                    System.out.println("Eski hesap taşınamadı (" + ad + "): " + e.getMessage());
                }
            }
            // Taşıma bitti: düz metin şifre içeren eski dosyayı yedek adıyla kenara al (bir daha taşınmasın)
            Files.move(ESKI_KULLANICI_DOSYASI, Paths.get("kullanicilar_eski_yedek.txt"),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.out.println("Eski kullanıcı dosyası taşınamadı: " + e.getMessage());
        } finally {
            siradakiKullaniciId = -1;
        }
    }

    private static int ilkSayi(String metin) {
        Matcher m = Pattern.compile("\\d+").matcher(metin == null ? "" : metin);
        if (m.find()) {
            int n = Integer.parseInt(m.group());
            return n >= 1 ? n : 1;
        }
        return 1;
    }
}
