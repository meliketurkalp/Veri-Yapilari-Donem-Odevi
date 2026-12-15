package tr.edu.inonubm.studyapp.structure;

import tr.edu.inonubm.studyapp.model.SilmeIslemi;

/** Son silinen planı önce geri getiren basit bağlı yığın. */
public class GeriAlYigini {
    private Dugum<SilmeIslemi> ust;

    public void it(SilmeIslemi islem) {
        Dugum<SilmeIslemi> yeni = new Dugum<>(islem);
        yeni.setSonraki(ust);
        ust = yeni;
    }

    public SilmeIslemi cek() {
        if (ust == null) return null;
        SilmeIslemi islem = ust.getVeri();
        ust = ust.getSonraki();
        return islem;
    }

    public boolean bosMu() { return ust == null; }
}
