package tr.edu.inonubm.studyapp.model;

public class Kullanici {
    final int kullaniciId;
    String kullaniciAdi;
    String ad;
    String soyad;
    String bolum;
    int sinif;
    String sifreOzeti;
    String rol;

    public Kullanici(int kullaniciId) {
        if (kullaniciId <= 0) throw new IllegalArgumentException("Kullanıcı ID pozitif olmalı.");
        this.kullaniciId = kullaniciId;
    }

    public int getKullaniciId() { return kullaniciId; }
    public String getKullaniciAdi() { return kullaniciAdi; }
    public String getAd() { return ad; }
    public String getSoyad() { return soyad; }
    public String getBolum() { return bolum; }
    public int getSinif() { return sinif; }
    public String getSifreOzeti() { return sifreOzeti; }
    public String getRol() { return rol; }

    public void setKullaniciAdi(String deger) { kullaniciAdi = deger; }
    public void setAd(String deger) { ad = deger; }
    public void setSoyad(String deger) { soyad = deger; }
    public void setBolum(String deger) { bolum = deger; }
    public void setSinif(int deger) { sinif = deger; }
    public void setSifreOzeti(String deger) { sifreOzeti = deger; }
    public void setRol(String deger) { rol = deger; }
    // Nesneyi "kullaniciId;kullaniciAdi;ad;soyad;bolum;sinif;sifreOzeti;rol" formatında satıra çevirir
     private static final String BOS_DEGER = "__BOS__";

    public String dosyayaFormatla() {
        return kullaniciId + ";" +
               (kullaniciAdi == null ? BOS_DEGER : kullaniciAdi) + ";" +
               (ad == null ? BOS_DEGER : ad) + ";" +
               (soyad == null ? BOS_DEGER : soyad) + ";" +
               (bolum == null ? BOS_DEGER : bolum) + ";" +
               sinif + ";" +
               (sifreOzeti == null ? BOS_DEGER : sifreOzeti) + ";" +
               (rol == null ? BOS_DEGER : rol);
    }
    
  // Dosyadan okunan satırdan tekrar Kullanici nesnesi üretir
    public static Kullanici dosyadanOlustur(String satir) {
        String[] p = satir.split(";", -1);
        if (p.length < 8) {
            throw new IllegalArgumentException("Eksik sütunlu satır: " + satir);
        }
        Kullanici k = new Kullanici(Integer.parseInt(p[0].trim()));
        k.kullaniciAdi = p[1].equals(BOS_DEGER) ? null : p[1];
        k.ad = p[2].equals(BOS_DEGER) ? null : p[2];
        k.soyad = p[3].equals(BOS_DEGER) ? null : p[3];
        k.bolum = p[4].equals(BOS_DEGER) ? null : p[4];
        k.sinif = Integer.parseInt(p[5].trim());
        k.sifreOzeti = p[6].equals(BOS_DEGER) ? null : p[6];
        k.rol = p[7].equals(BOS_DEGER) ? null : p[7];
        return k;
    }


    
    

    @Override
    public String toString() {
        return "Kullanıcı [ID=" + kullaniciId + ", Kullanıcı Adı=" + kullaniciAdi +
               ", Ad Soyad=" + ad + " " + soyad + ", Bölüm=" + bolum + ", Sınıf=" + sinif + ", Rol=" + rol + "]";
    }
}
