package tr.edu.inonubm.studyapp.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import tr.edu.inonubm.studyapp.model.CalismaPlani;
import tr.edu.inonubm.studyapp.structure.CiftYonluBagliListe;
import tr.edu.inonubm.studyapp.structure.Dugum;

/**
 * Çalışma planlarının eklenmesi, aranması, güncellenmesi ve silinmesini yönetir.
 * Arayüz ekranları ve diğer modüller plan işlemlerini bu sınıf üzerinden yürütür.
 *
 * @author Melike Türkalp
 */
public class PlanServisi {

    // Tek gerçek veri kaynağı olarak ortak bağlı listeyi tutar
    private final CiftYonluBagliListe<CalismaPlani> anaPlanListesi;

    public PlanServisi(CiftYonluBagliListe<CalismaPlani> anaPlanListesi) {
        this.anaPlanListesi = Objects.requireNonNull(
                anaPlanListesi, "Ana plan listesi boş olamaz."
        );
    }

    /**
     * Aynı planId yoksa yeni çalışma planını ortak bağlı listeye ekler.
     */
    public boolean planEkle(CalismaPlani yeniPlan) {
        if (yeniPlan == null) {
            return false;
        }
        if (planBul(yeniPlan.getPlanId()) != null) {
            return false;
        }
        anaPlanListesi.ekle(yeniPlan);
        anaPlanListesi.dosyayaKaydet();
        return true;
    }

    /**
     * Plan kimliğine göre ilgili çalışma planını bulur.
     */
    public CalismaPlani planBul(int planId) {
        return anaPlanListesi.planAra(planId);
    }

    /**
     * Mevcut planın alanlarını günceller.
     */
    public boolean planGuncelle(int planId, String yeniDers, String yeniKonu,
                                int yeniSureDakika, LocalDate yeniTarih, String yeniAciklama) {
        return anaPlanListesi.planGuncelle(
                planId, yeniDers, yeniKonu, yeniSureDakika, yeniTarih, yeniAciklama
        );
    }

    /**
     * Plan kimliğine göre planı listeden siler.
     */
    public boolean planSil(int planId) {
        return anaPlanListesi.planSil(planId);
    }

    /**
     * Arayüz listeleri/tabloları için tüm planları List olarak döndürür.
     */
    public List<CalismaPlani> tumPlanlariGetir() {
        return anaPlanListesi.listele();
    }

    /**
     * Belirli bir kullanıcıya ait planları ayrı bir bağlı liste olarak döndürür.
     */
    public CiftYonluBagliListe<CalismaPlani> kullaniciPlanlariniGetir(int kullaniciId) {
        CiftYonluBagliListe<CalismaPlani> kullaniciListesi = new CiftYonluBagliListe<>();
        Dugum<CalismaPlani> gecici = anaPlanListesi.getBas();

        while (gecici != null) {
            CalismaPlani plan = gecici.getVeri();
            if (plan != null && plan.getKullaniciId() == kullaniciId) {
                kullaniciListesi.ekle(plan);
            }
            gecici = gecici.getSonraki();
        }
        return kullaniciListesi;
    }

    public CiftYonluBagliListe<CalismaPlani> getAnaPlanListesi() {
        return anaPlanListesi;
    }
}