package tr.edu.inonubm.studyapp.structure;

import java.util.Objects;
import tr.edu.inonubm.studyapp.model.CalismaPlani;

/** Değişmeyen plan kimliğine göre arama yapan ikili ağaç. */
public class IkiliAramaAgaci {
    private AgacDugumu kok;

    public void ekle(CalismaPlani plan) {
        Objects.requireNonNull(plan, "Plan boş olamaz");
        AgacDugumu yeni = new AgacDugumu(plan);
        AgacDugumu ebeveyn = null;
        AgacDugumu dugum = kok;
        while (dugum != null) {
            ebeveyn = dugum;
            // Eski veride eşit kimlik varsa önce eklenen önce bulunur.
            dugum = plan.getPlanId() < dugum.plan.getPlanId() ? dugum.sol : dugum.sag;
        }
        if (ebeveyn == null) {
            kok = yeni;
        } else if (plan.getPlanId() < ebeveyn.plan.getPlanId()) {
            ebeveyn.sol = yeni;
        } else {
            ebeveyn.sag = yeni;
        }
    }

    public CalismaPlani ara(int planId) {
        AgacDugumu dugum = kok;
        while (dugum != null) {
            int kimlik = dugum.plan.getPlanId();
            if (planId == kimlik) {
                return dugum.plan;
            }
            dugum = planId < kimlik ? dugum.sol : dugum.sag;
        }
        return null;
    }

    public boolean sil(int planId) {
        AgacDugumu ebeveyn = null;
        AgacDugumu dugum = kok;
        while (dugum != null && dugum.plan.getPlanId() != planId) {
            ebeveyn = dugum;
            dugum = planId < dugum.plan.getPlanId() ? dugum.sol : dugum.sag;
        }
        if (dugum == null) {
            return false;
        }
        if (dugum.sol != null && dugum.sag != null) {
            // İki çocuk varsa sağ alt ağaçtaki en küçük plan onun yerini alır.
            AgacDugumu hedef = dugum;
            ebeveyn = dugum;
            dugum = dugum.sag;
            while (dugum.sol != null) {
                ebeveyn = dugum;
                dugum = dugum.sol;
            }
            hedef.plan = dugum.plan;
        }
        AgacDugumu cocuk = dugum.sol != null ? dugum.sol : dugum.sag;
        if (ebeveyn == null) {
            kok = cocuk;
        } else if (ebeveyn.sol == dugum) {
            ebeveyn.sol = cocuk;
        } else {
            ebeveyn.sag = cocuk;
        }
        return true;
    }
}
