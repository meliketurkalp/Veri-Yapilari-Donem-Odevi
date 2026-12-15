package tr.edu.inonubm.studyapp.service;

import java.time.LocalDate;
import tr.edu.inonubm.studyapp.model.Kullanici;
import tr.edu.inonubm.studyapp.model.CalismaKaydi;
import tr.edu.inonubm.studyapp.model.CalismaPlani;
import tr.edu.inonubm.studyapp.structure.CiftYonluBagliListe;

/** Berfin'in ekranda göstereceği süre ve ilerleme sonuçlarını hesaplar. */
public class HesaplamaMotoru {
    private final CiftYonluBagliListe<CalismaPlani> planlar;
    private final CiftYonluBagliListe<CalismaKaydi> kayitlar;

    public HesaplamaMotoru(CiftYonluBagliListe<CalismaPlani> planlar,
                           CiftYonluBagliListe<CalismaKaydi> kayitlar) {
        this.planlar = planlar;
        this.kayitlar = kayitlar;
    }

    public int toplamSureDakika(int planId) {
        int toplam = 0;
        for (CalismaKaydi kayit : kayitlar.listele()) {
            if (kayit.getPlanId() == planId) {
                toplam += kayit.getGerceklesenSureDakika();
            }
        }
        return toplam;
    }

    public int kalanSureDakika(int planId) {
        CalismaPlani plan = planlar.planAra(planId);
        if (plan == null) throw new IllegalArgumentException("Plan bulunamadı.");
        return Math.max(0, plan.getHedefSureDakika() - toplamSureDakika(planId));
    }

    public double ilerlemeYuzdesi(int planId) {
        CalismaPlani plan = planlar.planAra(planId);
        if (plan == null) throw new IllegalArgumentException("Plan bulunamadı.");
        return toplamSureDakika(planId) * 100.0 / plan.getHedefSureDakika();
    }

    public int gunlukToplamDakika(int kullaniciId, LocalDate tarih) {
        int toplam = 0;
        for (CalismaKaydi kayit : kayitlar.listele()) {
            CalismaPlani plan = planlar.planAra(kayit.getPlanId());
            if (plan != null && plan.getKullaniciId() == kullaniciId
                    && tarih.equals(kayit.getCalisilanTarih())) {
                toplam += kayit.getGerceklesenSureDakika();
            }
        }
        return toplam;
    }

    public int haftalikToplamDakika(int kullaniciId, LocalDate haftaninIlkGunu) {
        int toplam = 0;
        for (int gun = 0; gun < 7; gun++) {
            toplam += gunlukToplamDakika(kullaniciId, haftaninIlkGunu.plusDays(gun));
        }
        return toplam;
    }

    public int tarihAraligiToplamDakika(int kullaniciId, LocalDate baslangic, LocalDate bitis) {
        if (baslangic.isAfter(bitis)) throw new IllegalArgumentException("Tarih aralığı ters olamaz.");
        int toplam = 0;
        for (CalismaKaydi kayit : kayitlar.listele()) {
            CalismaPlani plan = planlar.planAra(kayit.getPlanId());
            LocalDate tarih = kayit.getCalisilanTarih();
            if (plan != null && plan.getKullaniciId() == kullaniciId && tarih != null
                    && !tarih.isBefore(baslangic) && !tarih.isAfter(bitis)) {
                toplam += kayit.getGerceklesenSureDakika();
            }
        }
        return toplam;
    }

    /** Yönetici ekranındaki "çalışan kişi / toplam kişi" sayıları. */
    public int[] calisanKisiSayisi(LocalDate tarih, CiftYonluBagliListe<Kullanici> kullanicilar) {
        int calisan = 0;
        int toplam = 0;
        for (Kullanici kisi : kullanicilar.listele()) {
            if ("KULLANICI".equals(kisi.getRol()) || "Öğrenci".equals(kisi.getRol())) {
                toplam++;
                if (gunlukToplamDakika(kisi.getKullaniciId(), tarih) > 0) calisan++;
            }
        }
        return new int[]{calisan, toplam};
    }
}
