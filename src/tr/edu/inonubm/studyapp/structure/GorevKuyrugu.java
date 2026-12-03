package tr.edu.inonubm.studyapp.structure;

import java.util.Objects;
import tr.edu.inonubm.studyapp.model.CalismaPlani;

/** Çalışma planlarını eklenme sırasına göre tutar. */
public class GorevKuyrugu {
    private Dugum<CalismaPlani> ilk;
    private Dugum<CalismaPlani> son;

    public boolean bosMu() {
        return ilk == null;
    }

    public void ekle(CalismaPlani plan) {
        Objects.requireNonNull(plan, "Plan boş olamaz");
        Dugum<CalismaPlani> yeni = new Dugum<>(plan);
        if (bosMu()) {
            ilk = yeni;
        } else {
            son.setSonraki(yeni);
        }
        son = yeni;
    }

    /** İlk planı gösterir. Kuyruk boşsa null döner. */
    public CalismaPlani siradaki() {
        return bosMu() ? null : ilk.getVeri();
    }

    /** İlk planı kuyruktan çıkarır. Kuyruk boşsa null döner. */
    public CalismaPlani cikar() {
        if (bosMu()) {
            return null;
        }
        CalismaPlani plan = ilk.getVeri();
        ilk = ilk.getSonraki();
        if (bosMu()) {
            son = null;
        }
        return plan;
    }
}
