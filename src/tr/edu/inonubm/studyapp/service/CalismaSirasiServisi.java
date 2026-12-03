package tr.edu.inonubm.studyapp.service;

import java.util.Objects;
import tr.edu.inonubm.studyapp.model.CalismaPlani;
import tr.edu.inonubm.studyapp.structure.CiftYonluBagliListe;
import tr.edu.inonubm.studyapp.structure.GorevKuyrugu;

/** Bir kullanıcının seçtiği planların çalışma sırasını yönetir. */
public class CalismaSirasiServisi {
    private final int kullaniciId;
    private final CiftYonluBagliListe<CalismaPlani> planlar;
    private final GorevKuyrugu kuyruk = new GorevKuyrugu();

    public CalismaSirasiServisi(int kullaniciId, CiftYonluBagliListe<CalismaPlani> planlar) {
        this.kullaniciId = kullaniciId;
        this.planlar = Objects.requireNonNull(planlar);
    }

    /** Bulunmayan veya başka kullanıcıya ait planlar için false döner. */
    public boolean sirayaEkle(int planId) {
        CalismaPlani plan = kullanicininPlani(planId);
        if (plan == null) {
            return false;
        }
        kuyruk.ekle(plan);
        return true;
    }

    /** Silinen planları atlar. Geçerli plan kalmadıysa null döner. */
    public CalismaPlani siradaki() {
        while (!kuyruk.bosMu()) {
            CalismaPlani guncel = kullanicininPlani(kuyruk.siradaki().getPlanId());
            if (guncel != null) {
                return guncel;
            }
            kuyruk.cikar();
        }
        return null;
    }

    public CalismaPlani siradakiniCikar() {
        CalismaPlani plan = siradaki();
        if (plan != null) {
            kuyruk.cikar();
        }
        return plan;
    }

    private CalismaPlani kullanicininPlani(int planId) {
        CalismaPlani plan = planlar.planAra(planId);
        return plan != null && plan.getKullaniciId() == kullaniciId ? plan : null;
    }
}
