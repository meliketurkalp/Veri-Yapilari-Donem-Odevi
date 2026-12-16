package tr.edu.inonubm.studyapp.structure;

import tr.edu.inonubm.studyapp.model.CalismaPlani;

/** Plan indeksindeki bir düğüm. Bağlantılar ağaç tarafından yönetilir. */
final class AgacDugumu {
    CalismaPlani plan;
    AgacDugumu sol;
    AgacDugumu sag;
    int yukseklik = 1;

    AgacDugumu(CalismaPlani plan) {
        this.plan = plan;
    }
}
