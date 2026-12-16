package tr.edu.inonubm.studyapp.gui;

import java.time.LocalDate;
import java.util.List;
import javax.swing.JTextField;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import tr.edu.inonubm.studyapp.model.CalismaPlani;

/** Ekranlarda girilen metin, tarih ve süre değerlerinin ortak kontrolleri. */
final class GirisDogrulama {

    static final int MAX_PLAN_SURESI = 480;     // tek bir plan en fazla 8 saat
    static final int MAX_GUNLUK_SURE = 1440;    // bir günün toplamı 24 saati geçemez
    static final int MAX_ILERI_YIL = 2;         // en fazla 2 yıl sonrasına plan
    static final int MAX_AD = 30;
    static final int MAX_BOLUM = 30;
    static final int MAX_KULLANICI_ADI = 20;
    static final int MAX_DERS = 40;
    static final int MAX_KONU = 60;
    static final int MAX_ACIKLAMA = 100;
    static final int MIN_SIFRE = 4;
    static final int MAX_SIFRE = 30;

    private GirisDogrulama() { }

    /** Boş, ';' içeren, çok uzun veya görünmez karakter içeren metni reddeder. */
    static String metin(String alan, String deger, int max, boolean zorunlu) {
        String t = deger == null ? "" : deger.trim();
        if (t.isEmpty()) {
            if (zorunlu) throw new IllegalArgumentException(alan + " boş bırakılamaz.");
            return t;
        }
        if (t.length() > max) {
            throw new IllegalArgumentException(alan + " en fazla " + max + " karakter olabilir.");
        }
        if (t.contains(";") || t.contains(":")) {
            throw new IllegalArgumentException(alan + " içinde ';' ve ':' karakterleri kullanılamaz.");
        }
        boolean harfVarMi = false;
        for (char c : t.toCharArray()) {
            int tur = Character.getType(c);
            boolean gizli = Character.isISOControl(c)
                    || tur == Character.FORMAT || tur == Character.PRIVATE_USE
                    || tur == Character.UNASSIGNED || tur == Character.SURROGATE
                    || (Character.isSpaceChar(c) && c != ' ')
                    || c == '\u3164' || c == '\u115F' || c == '\u1160';
            if (gizli) {
                throw new IllegalArgumentException(alan + " görünmez veya geçersiz karakter içeriyor.");
            }
            if (Character.isLetterOrDigit(c)) harfVarMi = true;
        }
        if (!harfVarMi) {
            throw new IllegalArgumentException(alan + " en az bir harf veya rakam içermelidir.");
        }
        return t;
    }

    /** Plan tarihi bugünden önce olamaz ve en fazla MAX_ILERI_YIL yıl sonrası olabilir. */
    static LocalDate tarih(LocalDate tarih) {
        LocalDate bugun = LocalDate.now();
        if (tarih.isBefore(bugun)) {
            throw new IllegalArgumentException("Geçmiş bir tarihe plan eklenemez (bugün: " + bugun + ").");
        }
        if (tarih.isAfter(bugun.plusYears(MAX_ILERI_YIL))) {
            throw new IllegalArgumentException("Tarih en fazla " + MAX_ILERI_YIL + " yıl sonrası olabilir.");
        }
        return tarih;
    }

    /** Tek plan süresi 1..MAX_PLAN_SURESI, o günün toplamı MAX_GUNLUK_SURE'yi geçemez. */
    static void sure(int sure, int gununMevcutToplami) {
        if (sure <= 0 || sure > MAX_PLAN_SURESI) {
            throw new IllegalArgumentException("Hedef süre 1 ile " + MAX_PLAN_SURESI + " dakika arasında olmalıdır.");
        }
        if ((long) gununMevcutToplami + sure > MAX_GUNLUK_SURE) {
            throw new IllegalArgumentException("Bir günün toplam hedefi " + MAX_GUNLUK_SURE
                    + " dakikayı (24 saat) geçemez. O gün zaten " + gununMevcutToplami + " dk planlı.");
        }
    }

    static int sureOku(String metin) {
        try {
            return Integer.parseInt(metin.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Hedef süre 1 ile " + MAX_PLAN_SURESI + " arasında bir sayı olmalıdır.");
        }
    }

    /** Kullanıcının o günkü (ertelenenler hariç) planlarının toplam dakikası. */
    static int gunlukToplam(List<CalismaPlani> planlar, int kullaniciId, LocalDate gun,
                            int haricPlanId, GorevDurumDeposu durumlar) {
        int toplam = 0;
        for (CalismaPlani p : planlar) {
            if (p.getKullaniciId() == kullaniciId && p.getPlanTarihi().equals(gun)
                    && p.getPlanId() != haricPlanId && !durumlar.al(p.getPlanId()).equals("ERTELENDI")) {
                toplam += p.getHedefSureDakika();
            }
        }
        return toplam;
    }

    /** Alana en fazla 'max' karakter yazılmasına izin verir. */
    static void sinirla(JTextField alan, int max) {
        ((AbstractDocument) alan.getDocument()).setDocumentFilter(new DocumentFilter() {
            @Override
            public void insertString(FilterBypass fb, int offset, String metin, AttributeSet a)
                    throws BadLocationException {
                replace(fb, offset, 0, metin, a);
            }

            @Override
            public void replace(FilterBypass fb, int offset, int uzunluk, String metin, AttributeSet a)
                    throws BadLocationException {
                if (metin == null) metin = "";
                int kalan = max - (fb.getDocument().getLength() - uzunluk);
                if (kalan <= 0) return;
                if (metin.length() > kalan) metin = metin.substring(0, kalan);
                super.replace(fb, offset, uzunluk, metin, a);
            }
        });
    }
}
