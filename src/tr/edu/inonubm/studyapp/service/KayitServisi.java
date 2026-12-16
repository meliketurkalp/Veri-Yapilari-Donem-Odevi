package tr.edu.inonubm.studyapp.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntSupplier;
import tr.edu.inonubm.studyapp.model.CalismaKaydi;
import tr.edu.inonubm.studyapp.model.CalismaPlani;
import tr.edu.inonubm.studyapp.model.SilmeIslemi;
import tr.edu.inonubm.studyapp.structure.CiftYonluBagliListe;
import tr.edu.inonubm.studyapp.structure.GeriAlYigini;

/** Çalışılan süreyi ekler, düzeltir ve siler. */
public class KayitServisi {
    private final CiftYonluBagliListe<CalismaKaydi> kayitlar;
    private final CiftYonluBagliListe<CalismaPlani> planlar;
    private final GunlukTakipServisi gunlukTakip;
    private final IntSupplier yeniKayitId;
    private final Runnable kaydet;
    private final Map<Integer, GeriAlYigini> geriAlYiginlari = new HashMap<>();

    public KayitServisi(CiftYonluBagliListe<CalismaKaydi> kayitlar,
                        CiftYonluBagliListe<CalismaPlani> planlar,
                        GunlukTakipServisi gunlukTakip,
                        IntSupplier yeniKayitId, Runnable kaydet) {
        this.kayitlar = kayitlar;
        this.planlar = planlar;
        this.gunlukTakip = gunlukTakip;
        this.yeniKayitId = yeniKayitId;
        this.kaydet = kaydet;
    }

    public CalismaKaydi kayitEkle(int kullaniciId, int planId, LocalDate tarih,
                                  int dakika, String aciklama) {
        planDogrula(kullaniciId, planId);
        veriDogrula(tarih, dakika, aciklama);
        CalismaKaydi kayit = new CalismaKaydi(yeniKayitId.getAsInt(), planId);
        kayit.setCalisilanTarih(tarih);
        kayit.setGerceklesenSureDakika(dakika);
        kayit.setAciklama(aciklama);
        kayitlar.ekle(kayit);
        gunlukTakip.onayiGecersizKil(kullaniciId, tarih);
        kaydet.run();
        return kayit;
    }

    public boolean kayitGuncelle(int kullaniciId, int kayitId, LocalDate tarih,
                                 int dakika, String aciklama) {
        CalismaKaydi kayit = kayitBul(kayitId);
        if (kayit == null) return false;
        planDogrula(kullaniciId, kayit.getPlanId());
        veriDogrula(tarih, dakika, aciklama);
        LocalDate eskiTarih = kayit.getCalisilanTarih();
        kayit.setCalisilanTarih(tarih);
        kayit.setGerceklesenSureDakika(dakika);
        kayit.setAciklama(aciklama);
        gunlukTakip.onayiGecersizKil(kullaniciId, eskiTarih);
        gunlukTakip.onayiGecersizKil(kullaniciId, tarih);
        kaydet.run();
        return true;
    }

    public boolean kayitSil(int kullaniciId, int kayitId) {
        CalismaKaydi kayit = kayitBul(kayitId);
        if (kayit == null) return false;
        planDogrula(kullaniciId, kayit.getPlanId());
        kayitlar.sil(kayit);
        gunlukTakip.onayiGecersizKil(kullaniciId, kayit.getCalisilanTarih());
        kaydet.run();
        return true;
    }

    public List<CalismaKaydi> planKayitlari(int kullaniciId, int planId) {
        planDogrula(kullaniciId, planId);
        List<CalismaKaydi> sonuc = new ArrayList<>();
        for (CalismaKaydi kayit : kayitlar.listele()) {
            if (kayit.getPlanId() == planId) sonuc.add(kayit);
        }
        return sonuc;
    }

    /** Plan değişince tamamlandı işaretinin oluşturduğu kaydı da aynı hedefe ve tarihe taşır. */
    public boolean planGuncelleVeKaydiUyarla(int kullaniciId, int planId, String ders,
                                            String konu, int sure, LocalDate tarih,
                                            String aciklama, PlanServisi planServisi) {
        ayniPlanListesiMi(planServisi);
        CalismaPlani plan = planlar.planAra(planId);
        if (plan == null || plan.getKullaniciId() != kullaniciId) return false;
        if (!planServisi.planGuncelle(planId, ders, konu, sure, tarih, aciklama)) return false;
        boolean kayitDegisti = false;
        for (CalismaKaydi kayit : kayitlar.listele()) {
            if (kayit.getPlanId() != planId || !"Görev tamamlandı".equals(kayit.getAciklama())) continue;
            LocalDate eskiTarih = kayit.getCalisilanTarih();
            if (!eskiTarih.equals(tarih) || kayit.getGerceklesenSureDakika() != sure) {
                kayit.setCalisilanTarih(tarih);
                kayit.setGerceklesenSureDakika(sure);
                gunlukTakip.onayiGecersizKil(kullaniciId, eskiTarih);
                gunlukTakip.onayiGecersizKil(kullaniciId, tarih);
                kayitDegisti = true;
            }
        }
        if (kayitDegisti) kaydet.run();
        return true;
    }

    /** Melike'nin plan silme işlemiyle bağlı kayıtları birlikte kaldırır. */
    public boolean planSilVeKayitlariKaldir(int kullaniciId, int planId,
                                           PlanServisi planServisi) {
        ayniPlanListesiMi(planServisi);
        CalismaPlani plan = planlar.planAra(planId);
        if (plan == null || plan.getKullaniciId() != kullaniciId) return false;
        List<CalismaKaydi> silinecekKayitlar = planKayitlari(kullaniciId, planId);
        if (!planServisi.planSil(planId)) return false;
        for (CalismaKaydi kayit : silinecekKayitlar) {
            kayitlar.sil(kayit);
            gunlukTakip.onayiGecersizKil(kullaniciId, kayit.getCalisilanTarih());
        }
        geriAlYiginlari.computeIfAbsent(kullaniciId, id -> new GeriAlYigini())
                .it(new SilmeIslemi(plan, silinecekKayitlar));
        kaydet.run();
        return true;
    }

    /** Son silinen planı ve o plana bağlı çalışmaları geri getirir. */
    public boolean sonPlanSilmeyiGeriAl(int kullaniciId, PlanServisi planServisi) {
        ayniPlanListesiMi(planServisi);
        GeriAlYigini geriAlYigini = geriAlYiginlari.get(kullaniciId);
        if (geriAlYigini == null) return false;
        SilmeIslemi islem = geriAlYigini.cek();
        if (islem == null) return false;
        if (islem.getPlan().getKullaniciId() != kullaniciId
                || !planServisi.planEkle(islem.getPlan())) {
            geriAlYigini.it(islem);
            return false;
        }
        for (CalismaKaydi kayit : islem.getKayitlar()) kayitlar.ekle(kayit);
        // Melike'nin mevcut plan silme akışı plan dosyasını güncelliyor;
        // geri alma da aynı dosyayı yeniden yazmalı.
        planServisi.getAnaPlanListesi().dosyayaKaydet();
        kaydet.run();
        if (geriAlYigini.bosMu()) geriAlYiginlari.remove(kullaniciId);
        return true;
    }

    private void ayniPlanListesiMi(PlanServisi planServisi) {
        if (planServisi == null || planServisi.getAnaPlanListesi() != planlar) {
            throw new IllegalArgumentException("Plan ve kayıt servisleri aynı plan listesini kullanmalı.");
        }
    }

    private CalismaKaydi kayitBul(int kayitId) {
        for (CalismaKaydi kayit : kayitlar.listele()) {
            if (kayit.getKayitId() == kayitId) return kayit;
        }
        return null;
    }

    private void planDogrula(int kullaniciId, int planId) {
        CalismaPlani plan = planlar.planAra(planId);
        if (plan == null || plan.getKullaniciId() != kullaniciId) {
            throw new IllegalArgumentException("Bu kullanıcıya ait plan bulunamadı.");
        }
    }

    private void veriDogrula(LocalDate tarih, int dakika, String aciklama) {
        if (tarih == null || dakika <= 0) {
            throw new IllegalArgumentException("Tarih gerekli; süre sıfırdan büyük olmalı.");
        }
        if (aciklama != null && aciklama.contains(";")) {
            throw new IllegalArgumentException("Açıklamada noktalı virgül kullanmayın.");
        }
    }
}
