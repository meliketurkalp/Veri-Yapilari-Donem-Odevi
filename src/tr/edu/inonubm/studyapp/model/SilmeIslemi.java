package tr.edu.inonubm.studyapp.model;

import java.util.ArrayList;
import java.util.List;

/** Silinen planı ve ona bağlı kayıtları geri getirmek için saklar. */
public class SilmeIslemi {
    private final CalismaPlani plan;
    private final List<CalismaKaydi> kayitlar;

    public SilmeIslemi(CalismaPlani plan, List<CalismaKaydi> kayitlar) {
        this.plan = plan;
        this.kayitlar = new ArrayList<>(kayitlar);
    }

    public CalismaPlani getPlan() { return plan; }
    public List<CalismaKaydi> getKayitlar() { return new ArrayList<>(kayitlar); }
}
