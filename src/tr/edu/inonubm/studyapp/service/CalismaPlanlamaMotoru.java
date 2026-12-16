package tr.edu.inonubm.studyapp.service;

import java.util.ArrayList;
import java.util.List;
import tr.edu.inonubm.studyapp.model.CalismaPlani;
import tr.edu.inonubm.studyapp.structure.GorevKuyrugu;

/** Çalışma sırası önerisi üretir: önce tarih, aynı gündeyse uzun plan önce. */
public class CalismaPlanlamaMotoru {

    public static GorevKuyrugu siraOner(List<CalismaPlani> planlar) {
        List<CalismaPlani> kopya = new ArrayList<>(planlar);
        // Sıralamalar kararlı olduğu için önce süreye, sonra tarihe göre sıralıyoruz
        AramaSiralamaMotoru.sureyeGoreSirala(kopya);
        AramaSiralamaMotoru.tariheGoreSirala(kopya);

        GorevKuyrugu kuyruk = new GorevKuyrugu();
        for (CalismaPlani p : kopya) kuyruk.ekle(p);
        return kuyruk;
    }
}