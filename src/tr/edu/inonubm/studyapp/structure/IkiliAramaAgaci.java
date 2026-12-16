package tr.edu.inonubm.studyapp.structure;

import java.util.Objects;
import tr.edu.inonubm.studyapp.model.CalismaPlani;

/** Değişmeyen plan kimliğine göre arama yapan AVL ağacı. */
public class IkiliAramaAgaci {
    private AgacDugumu kok;

    public void ekle(CalismaPlani plan) {
        Objects.requireNonNull(plan, "Plan boş olamaz");
        kok = ekle(kok, plan);
    }

    private AgacDugumu ekle(AgacDugumu dugum, CalismaPlani plan) {
        if (dugum == null) {
            return new AgacDugumu(plan);
        }
        if (plan.getPlanId() < dugum.plan.getPlanId()) {
            dugum.sol = ekle(dugum.sol, plan);
        } else {
            dugum.sag = ekle(dugum.sag, plan);
        }
        return dengele(dugum);
    }

    public CalismaPlani ara(int planId) {
        AgacDugumu bulunan = ilkDugum(planId);
        return bulunan == null ? null : bulunan.plan;
    }

    private AgacDugumu ilkDugum(int planId) {
        AgacDugumu dugum = kok;
        AgacDugumu bulunan = null;
        while (dugum != null) {
            int kimlik = dugum.plan.getPlanId();
            if (planId == kimlik) {
                // Dönüşlerden sonra eski verideki eşit kimliklerin ilki solda kalabilir.
                bulunan = dugum;
            }
            dugum = planId <= kimlik ? dugum.sol : dugum.sag;
        }
        return bulunan;
    }

    public boolean sil(int planId) {
        AgacDugumu hedef = ilkDugum(planId);
        if (hedef == null) {
            return false;
        }
        kok = sil(kok, hedef);
        return true;
    }

    private AgacDugumu sil(AgacDugumu dugum, AgacDugumu hedef) {
        if (dugum == hedef) {
            if (dugum.sol == null) {
                return dugum.sag;
            }
            if (dugum.sag == null) {
                return dugum.sol;
            }
            // İki çocuk varsa sağ alt ağacın en küçük planını buraya taşı.
            AgacDugumu ardil = dugum.sag;
            while (ardil.sol != null) {
                ardil = ardil.sol;
            }
            dugum.plan = ardil.plan;
            dugum.sag = sil(dugum.sag, ardil);
        } else if (hedef.plan.getPlanId() <= dugum.plan.getPlanId()) {
            dugum.sol = sil(dugum.sol, hedef);
        } else {
            dugum.sag = sil(dugum.sag, hedef);
        }
        return dengele(dugum);
    }

    private int yukseklik(AgacDugumu dugum) {
        return dugum == null ? 0 : dugum.yukseklik;
    }

    private void guncelle(AgacDugumu dugum) {
        dugum.yukseklik = 1 + Math.max(yukseklik(dugum.sol), yukseklik(dugum.sag));
    }

    private int dengeFarki(AgacDugumu dugum) {
        return yukseklik(dugum.sol) - yukseklik(dugum.sag);
    }

    private AgacDugumu dengele(AgacDugumu dugum) {
        guncelle(dugum);
        int fark = dengeFarki(dugum);
        if (fark > 1) {
            if (dengeFarki(dugum.sol) < 0) {
                dugum.sol = solaDondur(dugum.sol);
            }
            return sagaDondur(dugum);
        }
        if (fark < -1) {
            if (dengeFarki(dugum.sag) > 0) {
                dugum.sag = sagaDondur(dugum.sag);
            }
            return solaDondur(dugum);
        }
        return dugum;
    }

    private AgacDugumu solaDondur(AgacDugumu eski) {
        AgacDugumu yeni = eski.sag;
        eski.sag = yeni.sol;
        yeni.sol = eski;
        guncelle(eski);
        guncelle(yeni);
        return yeni;
    }

    private AgacDugumu sagaDondur(AgacDugumu eski) {
        AgacDugumu yeni = eski.sol;
        eski.sol = yeni.sag;
        yeni.sag = eski;
        guncelle(eski);
        guncelle(yeni);
        return yeni;
    }
}
