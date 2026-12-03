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
        this.onayId = onayId;
        this.kullaniciId = kullaniciId;
        this.tarih = tarih;
        this.onaylandiMi = false;
    }
    // Nesneyi "onayId;kullaniciId;tarih;onaylandiMi;onayZamani" formatında satıra çevirir
    public String dosyayaFormatla() {
        String zamanStr = (onayZamani == null) ? "-" : onayZamani.toString();
        return onayId + ";" + kullaniciId + ";" + tarih.toString() + ";" + onaylandiMi + ";" + zamanStr;
    }

    // Dosyadan okunan satırdan tekrar GunlukOnay nesnesi üretir
    public static GunlukOnay dosyadanOlustur(String satir) {
        String[] p = satir.split(";");
        GunlukOnay onay = new GunlukOnay(
            Integer.parseInt(p[0]),
            Integer.parseInt(p[1]),
            LocalDate.parse(p[2])
        );
        onay.onaylandiMi = Boolean.parseBoolean(p[3]);
        onay.onayZamani = p[4].equals("-") ? null : LocalDateTime.parse(p[4]);
        return onay;
    }

    @Override
    public String toString() {
        return "Günlük Onay [Onay ID=" + onayId + ", Kullanıcı ID=" + kullaniciId +
               ", Tarih=" + tarih + ", Onaylandı mı=" + (onaylandiMi ? "Evet" : "Hayır") +
               ", Onay Zamanı=" + (onayZamani == null ? "-" : onayZamani) + "]";
    }
}
