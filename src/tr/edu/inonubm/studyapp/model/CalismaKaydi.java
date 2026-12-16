package tr.edu.inonubm.studyapp.model;

import java.time.LocalDate;

public class CalismaKaydi {
    final int kayitId;
    final int planId;
    LocalDate calisilanTarih;
    int gerceklesenSureDakika;
    String aciklama;

    public CalismaKaydi(int kayitId, int planId) {
        if (kayitId <= 0 || planId <= 0) throw new IllegalArgumentException("Kimlikler pozitif olmalı.");
        this.kayitId = kayitId;
        this.planId = planId;
    }

    public int getKayitId() { return kayitId; }
    public int getPlanId() { return planId; }
    public LocalDate getCalisilanTarih() { return calisilanTarih; }
    public int getGerceklesenSureDakika() { return gerceklesenSureDakika; }
    public String getAciklama() { return aciklama; }

    public void setCalisilanTarih(LocalDate tarih) {
        if (tarih == null) throw new IllegalArgumentException("Çalışma tarihi gerekli.");
        calisilanTarih = tarih;
    }
    public void setGerceklesenSureDakika(int dakika) {
        if (dakika <= 0) throw new IllegalArgumentException("Süre pozitif olmalı.");
        gerceklesenSureDakika = dakika;
    }
    public void setAciklama(String metin) { aciklama = metin; }
       private static final String BOS_DEGER = "__BOS__";

    public String dosyayaFormatla() {
        String temizAciklama = (aciklama == null || aciklama.isEmpty()) ? BOS_DEGER : aciklama.replace(";", ",");
        String tarihStr = (calisilanTarih == null) ? BOS_DEGER : calisilanTarih.toString();
        return kayitId + ";" + planId + ";" + tarihStr + ";" + gerceklesenSureDakika + ";" + temizAciklama;
    }

    public static CalismaKaydi dosyadanOlustur(String satir) {
        String[] p = satir.split(";", -1);
        if (p.length < 5) {
            throw new IllegalArgumentException("Eksik sütunlu satır: " + satir);
        }
        CalismaKaydi kayit = new CalismaKaydi(Integer.parseInt(p[0].trim()), Integer.parseInt(p[1].trim()));
        kayit.calisilanTarih = p[2].equals(BOS_DEGER) ? null : LocalDate.parse(p[2].trim());
        kayit.gerceklesenSureDakika = Integer.parseInt(p[3].trim());
        kayit.aciklama = p[4].equals(BOS_DEGER) ? "" : p[4];
        return kayit;
    }


    @Override
    public String toString() {
        return "Çalışma Kaydı [Kayıt ID=" + kayitId + ", Plan ID=" + planId +
               ", Tarih=" + calisilanTarih + ", Süre=" + gerceklesenSureDakika + " dk, Açıklama=" + aciklama + "]";
    }
}
