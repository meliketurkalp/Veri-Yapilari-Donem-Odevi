package tr.edu.inonubm.studyapp.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class GunlukOnay {
    final int onayId;
    final int kullaniciId;
    final LocalDate tarih;
    boolean onaylandiMi;
    LocalDateTime onayZamani;

    public GunlukOnay(int onayId, int kullaniciId, LocalDate tarih) {
        if (onayId <= 0 || kullaniciId <= 0 || tarih == null) {
            throw new IllegalArgumentException("Onay kimliği, kullanıcı kimliği ve tarih gerekli.");
        }
        this.onayId = onayId;
        this.kullaniciId = kullaniciId;
        this.tarih = tarih;
        this.onaylandiMi = false;
    }

    public int getOnayId() { return onayId; }
    public int getKullaniciId() { return kullaniciId; }
    public LocalDate getTarih() { return tarih; }
    public boolean isOnaylandiMi() { return onaylandiMi; }
    public LocalDateTime getOnayZamani() { return onayZamani; }

    public void onayla() {
        onaylandiMi = true;
        onayZamani = LocalDateTime.now();
    }

    public void onayiKaldir() {
        onaylandiMi = false;
        onayZamani = null;
    }
    // Nesneyi "onayId;kullaniciId;tarih;onaylandiMi;onayZamani" formatında satıra çevirir
        private static final String BOS_DEGER = "__BOS__";

    public String dosyayaFormatla() {
        String zamanStr = (onayZamani == null) ? BOS_DEGER : onayZamani.toString();
        return onayId + ";" + kullaniciId + ";" + tarih.toString() + ";" + onaylandiMi + ";" + zamanStr;
    }

    public static GunlukOnay dosyadanOlustur(String satir) {
        String[] p = satir.split(";", -1);
        if (p.length < 5) {
            throw new IllegalArgumentException("Eksik sütunlu satır: " + satir);
        }
        GunlukOnay onay = new GunlukOnay(
            Integer.parseInt(p[0].trim()),
            Integer.parseInt(p[1].trim()),
            LocalDate.parse(p[2].trim())
        );
        onay.onaylandiMi = Boolean.parseBoolean(p[3].trim());
        onay.onayZamani = p[4].equals(BOS_DEGER) ? null : LocalDateTime.parse(p[4].trim());
        return onay;
    }


    @Override
    public String toString() {
        return "Günlük Onay [Onay ID=" + onayId + ", Kullanıcı ID=" + kullaniciId +
               ", Tarih=" + tarih + ", Onaylandı mı=" + (onaylandiMi ? "Evet" : "Hayır") +
               ", Onay Zamanı=" + (onayZamani == null ? "-" : onayZamani) + "]";
    }
}
