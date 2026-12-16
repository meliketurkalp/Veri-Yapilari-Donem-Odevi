package tr.edu.inonubm.studyapp.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;
import tr.edu.inonubm.studyapp.model.CalismaPlani;
import tr.edu.inonubm.studyapp.model.CalismaKaydi;
import tr.edu.inonubm.studyapp.model.GunlukOnay;
import tr.edu.inonubm.studyapp.structure.CiftYonluBagliListe;

/** Bir günün onayını ve geçmişten kalan hedefleri yönetir. */
public class GunlukTakipServisi {
    private final CiftYonluBagliListe<GunlukOnay> onaylar;
    private final CiftYonluBagliListe<CalismaPlani> planlar;
    private final CiftYonluBagliListe<CalismaKaydi> kayitlar;
    private final HesaplamaMotoru hesaplama;
    private final IntSupplier yeniOnayId;
    private final Runnable kaydet;

    public GunlukTakipServisi(CiftYonluBagliListe<GunlukOnay> onaylar,
                              CiftYonluBagliListe<CalismaPlani> planlar,
                              CiftYonluBagliListe<CalismaKaydi> kayitlar,
                              HesaplamaMotoru hesaplama,
                              IntSupplier yeniOnayId, Runnable kaydet) {
        this.onaylar = onaylar;
        this.planlar = planlar;
        this.kayitlar = kayitlar;
        this.hesaplama = hesaplama;
        this.yeniOnayId = yeniOnayId;
        this.kaydet = kaydet;
    }

    public boolean onayliMi(int kullaniciId, LocalDate tarih) {
        GunlukOnay onay = onayBul(kullaniciId, tarih);
        return onay != null && onay.isOnaylandiMi();
    }

    public void gunuOnayla(int kullaniciId, LocalDate tarih) {
        GunlukOnay onay = onayBul(kullaniciId, tarih);
        if (onay == null) {
            onay = new GunlukOnay(yeniOnayId.getAsInt(), kullaniciId, tarih);
            onaylar.ekle(onay);
        }
        onay.onayla();
        kaydet.run();
    }

    /** Kayıt düzeltilince o gün yeniden onaylanmalıdır. */
    public void onayiGecersizKil(int kullaniciId, LocalDate tarih) {
        GunlukOnay onay = onayBul(kullaniciId, tarih);
        if (onay != null && onay.isOnaylandiMi()) {
            onay.onayiKaldir();
            kaydet.run();
        }
    }

    public List<CalismaPlani> gecikmisPlanlar(int kullaniciId, LocalDate bugun) {
        List<CalismaPlani> sonuc = new ArrayList<>();
        for (CalismaPlani plan : planlar.listele()) {
            if (plan.getKullaniciId() == kullaniciId
                    && plan.getPlanTarihi().isBefore(bugun)
                    && hesaplama.kalanSureDakika(plan.getPlanId()) > 0) {
                sonuc.add(plan);
            }
        }
        return sonuc;
    }

    /** Geçmişte çalışılmış ama henüz onaylanmamış günleri gösterir. */
    public List<LocalDate> onayBekleyenGunler(int kullaniciId, LocalDate bugun) {
        List<LocalDate> sonuc = new ArrayList<>();
        for (CalismaKaydi kayit : kayitlar.listele()) {
            CalismaPlani plan = planlar.planAra(kayit.getPlanId());
            LocalDate gun = kayit.getCalisilanTarih();
            if (plan != null && plan.getKullaniciId() == kullaniciId && gun != null
                    && gun.isBefore(bugun) && kayit.getGerceklesenSureDakika() > 0
                    && !onayliMi(kullaniciId, gun) && !sonuc.contains(gun)) {
                sonuc.add(gun);
            }
        }
        return sonuc;
    }

    private GunlukOnay onayBul(int kullaniciId, LocalDate tarih) {
        for (GunlukOnay onay : onaylar.listele()) {
            if (onay.getKullaniciId() == kullaniciId && onay.getTarih().equals(tarih)) {
                return onay;
            }
        }
        return null;
    }
}
