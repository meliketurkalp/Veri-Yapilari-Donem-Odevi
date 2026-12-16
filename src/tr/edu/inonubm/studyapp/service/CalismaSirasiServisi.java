package tr.edu.inonubm.studyapp.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.IntPredicate;
import tr.edu.inonubm.studyapp.model.CalismaPlani;
import tr.edu.inonubm.studyapp.structure.CiftYonluBagliListe;
import tr.edu.inonubm.studyapp.structure.GorevKuyrugu;

/** Bir kullanıcının seçtiği planların çalışma sırasını yönetir. */
public class CalismaSirasiServisi {
    private final int kullaniciId;
    private final CiftYonluBagliListe<CalismaPlani> planlar;
    private final IntPredicate calisilabilir;
    private final GorevKuyrugu kuyruk = new GorevKuyrugu();

    /** Görev durumu tutulmayan listelerde yalnızca sahiplik ve kimlik denetlenir. */
    public CalismaSirasiServisi(int kullaniciId, CiftYonluBagliListe<CalismaPlani> planlar) {
        this(kullaniciId, planlar, id -> true);
    }

    public CalismaSirasiServisi(int kullaniciId, CiftYonluBagliListe<CalismaPlani> planlar,
                                IntPredicate calisilabilir) {
        this.kullaniciId = kullaniciId;
        this.planlar = Objects.requireNonNull(planlar);
        this.calisilabilir = Objects.requireNonNull(calisilabilir);
    }

    /** Görünen uygun planları mevcut tarih ve süre kurallarına göre sıralar. */
    public CalismaPlani siradakiOneri(List<CalismaPlani> gorunenPlanlar) {
        List<CalismaPlani> adaylar = new ArrayList<>();
        for (CalismaPlani plan : gorunenPlanlar) {
            if (plan != null && uygunPlan(plan.getPlanId()) == plan) {
                adaylar.add(plan);
            }
        }
        return CalismaPlanlamaMotoru.siraOner(adaylar).siradaki();
    }

    public boolean sirayaEkle(int planId) {
        CalismaPlani plan = uygunPlan(planId);
        if (plan == null) {
            return false;
        }
        kuyruk.ekle(plan);
        return true;
    }

    /** Sıraya girdikten sonra silinen veya geçersiz hale gelen planları atlar. */
    public CalismaPlani siradaki() {
        while (!kuyruk.bosMu()) {
            CalismaPlani secilen = kuyruk.siradaki();
            // Silinen planın numarası başka bir plana verilmiş olabilir.
            if (uygunPlan(secilen.getPlanId()) == secilen) {
                return secilen;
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

    private CalismaPlani uygunPlan(int planId) {
        CalismaPlani plan = planlar.planAra(planId);
        if (plan == null || plan.getKullaniciId() != kullaniciId || !calisilabilir.test(planId)) {
            return null;
        }
        return plan;
    }
}
