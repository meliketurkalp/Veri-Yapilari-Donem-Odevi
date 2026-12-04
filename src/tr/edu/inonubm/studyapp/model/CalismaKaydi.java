package tr.edu.inonubm.studyapp.model;

import java.time.LocalDate;

public class CalismaKaydi {
    final int kayitId;
    final int planId;
    LocalDate calisilanTarih;
    int gerceklesenSureDakika;
    String aciklama;

    public CalismaKaydi(int kayitId, int planId) {
        this.kayitId = kayitId;
        this.planId = planId;
    }
    public String dosyayaFormatla() {
        String temizAciklama = (aciklama == null || aciklama.trim().isEmpty()) ? "-" : aciklama.replace(";", ",");
        String tarihStr = (calisilanTarih == null) ? "-" : calisilanTarih.toString();
        return kayitId + ";" + planId + ";" + tarihStr + ";" + gerceklesenSureDakika + ";" + temizAciklama;
    }

    public static CalismaKaydi dosyadanOlustur(String satir) {
        String[] p = satir.split(";");
        CalismaKaydi kayit = new CalismaKaydi(Integer.parseInt(p[0]), Integer.parseInt(p[1]));
        kayit.calisilanTarih = p[2].equals("-") ? null : LocalDate.parse(p[2]);
        kayit.gerceklesenSureDakika = Integer.parseInt(p[3]);
        kayit.aciklama = p[4].equals("-") ? "" : p[4];
        return kayit;
    }

    @Override
    public String toString() {
        return "Çalışma Kaydı [Kayıt ID=" + kayitId + ", Plan ID=" + planId +
               ", Tarih=" + calisilanTarih + ", Süre=" + gerceklesenSureDakika + " dk, Açıklama=" + aciklama + "]";
    }
}
