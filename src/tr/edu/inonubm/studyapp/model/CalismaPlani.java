package tr.edu.inonubm.studyapp.model;
import java.time.LocalDate;
//import java.util.UTF-8;
/**
 * Kullanıcının ders ve konu bazlı çalışma hedefini temsil eden model sınıfı.
 * @author Melike Türkalp
 */
public class CalismaPlani {
// 1. kapsülleme - Encapsulation: değişkenler private
	// planId ve kullanıcıId değişmeyecek olarak planladı şimdilik. O yüzden final diye kurdum.
    private final int planId;
    private final int kullaniciId;
    
    private String dersAdi;
    private String konu;
    private int hedefSureDakika;
    private LocalDate planTarihi;
    private String aciklama;
    
 // 2. kurucu metod (Constructor): Nesne oluşturulurken ilk değerlerin atanması lazim.
    
    public CalismaPlani(int planId, int kullaniciId,String dersAdi, String konu, int hedefSureDakika,LocalDate planTarihi,String aciklama) {
    	
    	//pozitifSayiDoğrula metodu girişlerin uygun olup olmadığına bakar ve daha sonra id olarak kaydeder.
        this.planId = pozitifSayiDogrula(planId, "Plan ID");
        this.kullaniciId =
                pozitifSayiDogrula(kullaniciId, "Kullanıcı ID");
        
        this.dersAdi = zorunluMetinDogrula(dersAdi, "Ders adı");
        //ders adı metin girişi olarak alınmak zorunda. bu yüzden zorunluMetinDogrula metodu kullanılıyor.
        this.konu = zorunluMetinDogrula(konu, "Konu");
        
        this.hedefSureDakika = sureDogrula(hedefSureDakika);
        this.planTarihi = tarihDogrula(planTarihi);
        this.aciklama = aciklamaDogrula(aciklama);
    }
        //Girişlerin doğru yapılmasını sağlayan şart koşullarını işeren metotlar
        
        private static int pozitifSayiDogrula(int deger, String alanAdi) {
            if (deger <= 0) {
                throw new IllegalArgumentException(
                        alanAdi + " sıfırdan büyük olmalıdır.");
            }

            return deger;
        }
        private static String zorunluMetinDogrula(
                String deger, String alanAdi) {

            if (deger == null || deger.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        alanAdi + " boş bırakılamaz.");
            }

            if (deger.contains(";") || deger.contains("\n") || deger.contains("\r")) {
                throw new IllegalArgumentException(alanAdi + " içinde ';' veya satır sonu kullanılamaz.");
            }
            return deger.trim();
        }

        private static String aciklamaDogrula(String aciklama) {
            if (aciklama == null) return "";
            if (aciklama.contains(";") || aciklama.contains("\n") || aciklama.contains("\r")) {
                throw new IllegalArgumentException("Açıklamada ';' veya satır sonu kullanılamaz.");
            }
            return aciklama.trim();
        }

        private static int sureDogrula(int dakika) {
            pozitifSayiDogrula(dakika, "Hedef süre");
            if (dakika > 480) {
                throw new IllegalArgumentException("Hedef süre en fazla 480 dakika olabilir.");
            }
            return dakika;
        }

        private static LocalDate tarihDogrula(LocalDate tarih) {
            if (tarih == null) {
                throw new IllegalArgumentException(
                        "Plan tarihi boş bırakılamaz.");
            }

            return tarih;
        
    }
 // 3. GETTER VE SETTER METOTLARI
    // planId değiştirilmez ama kullaniciId (şuanlık )oluşturulduktan sonra değiştirilmez (Setter yazılmaz)
    
    public int getPlanId() { return planId; }
    public int getKullaniciId() { return kullaniciId; }

    public String getDersAdi() { return dersAdi; }
    public void setDersAdi(String dersAdi) 
    {
    	this.dersAdi = zorunluMetinDogrula(dersAdi, "Ders adı");
    }

    public String getKonu() { return konu; }
    public void setKonu(String konu) {
    	this.konu = zorunluMetinDogrula(konu, "Konu");
    }

    public int getHedefSureDakika() { return hedefSureDakika; }
    public void setHedefSureDakika(int hedefSureDakika) {
    	this.hedefSureDakika = sureDogrula(hedefSureDakika);
    }

    public LocalDate getPlanTarihi() { return planTarihi; }
    public void setPlanTarihi(LocalDate planTarihi) {
    	this.planTarihi = tarihDogrula(planTarihi);
    }

    public String getAciklama() { return aciklama; }
    public void setAciklama(String aciklama) { this.aciklama = aciklamaDogrula(aciklama); }
    
 // nesneyi okunabilir biçimde yazdırmak için toString() metodunu Override etmeliyiz 
    @Override
    public String toString() {
        return "Plan [ID=" + planId + ", Kullanıcı=" + kullaniciId + ", Ders=" + dersAdi + 
               ", Konu=" + konu + ", Hedef=" + hedefSureDakika + " dk, Tarih=" + planTarihi + "]";
    }
    private static final String BOS_DEGER = "__BOS__";

    public String dosyayaFormatla() {
        String temizAciklama = (aciklama == null || aciklama.isEmpty()) ? BOS_DEGER : aciklama;
        return planId + ";" + kullaniciId + ";" + dersAdi + ";" + konu + ";" +
               hedefSureDakika + ";" + planTarihi.toString() + ";" + temizAciklama;
    }

    public static CalismaPlani dosyadanOlustur(String satir) {
        String[] p = satir.split(";", -1);
        if (p.length < 7) {
            throw new IllegalArgumentException("Eksik sütunlu satır: " + satir);
        }
        return new CalismaPlani(
            Integer.parseInt(p[0].trim()),
            Integer.parseInt(p[1].trim()),
            p[2],
            p[3],
            Integer.parseInt(p[4].trim()),
            LocalDate.parse(p[5].trim()),
            p[6].equals(BOS_DEGER) ? "" : p[6]
        );
    }

}