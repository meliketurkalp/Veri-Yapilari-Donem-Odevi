package tr.edu.inonubm.studyapp.structure;
import java.io.*;
import tr.edu.inonubm.studyapp.model.CalismaPlani;

/**
 * Verileri çift yönlü bağlı düğümlerde tutar.
 *
 * @param <T> Listede taşınacak veri tipi
 * @author Melike Türkalp
 */
public class CiftYonluBagliListe<T> {

    private Dugum<T> bas;
    private Dugum<T> son;
    private int boyut;

    public CiftYonluBagliListe() {
        this.bas = null;
        this.son = null;
        this.boyut = 0;
    }
    /* yeni bri liste oluşurken henüzz düğüm yok
     * ilk düğüm yok -> bas = null
     * son dügüm yok -> son = null
     * eleman sayısı = 0
     */
    
    public void ekle(T veri) {
    	/*
    	 * CalismaPlani verilerini alan metot.
    	 */
    	
        Dugum<T> yeniDugum = new Dugum<>(veri);
        
        /*liste boşsa tek bir düğüm tanımlanır. 
         * baş ve son aynı düğümde  referans tutar.
         * liste boş değilse son düğümün sonraki bağını yeni düğüme bağlayacağız.
         * yeni düğümün önceki bağını mevcut son düğüme bağlayacağız.
         */


        if (bas == null) {
            bas = yeniDugum;
            son = yeniDugum;
        } else {
            son.setSonraki(yeniDugum);
            yeniDugum.setOnceki(son);
            son = yeniDugum;
        }

        boyut++;
    }
 /* dolaşırken geçici kullanmamızın sebebi liste başını korumak. 
  * liste boşsa başlangıç null olur. döngü çalışmaz.
  * Başlangıçta hem bas hem gecici birinci düğümü gösterir.
  * gecici değişkenini bir sonraki düğüme geçirir.
  */
    public void dolas() {

        Dugum<T> gecici = bas;

        while (gecici != null) {
            System.out.println(gecici.getVeri());
            gecici = gecici.getSonraki();
        }
    }
    
    private static final String DOSYA_YOLU = "data/calisma_planlari.txt";

    // Bağlı listedeki tüm planları dosyaya yazar
    public void dosyayaKaydet() {
        File dosya = new File(DOSYA_YOLU);
        if (dosya.getParentFile() != null) dosya.getParentFile().mkdirs();

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(dosya, false))) {
            Dugum<T> gecici = bas;
            while (gecici != null) {
                if (gecici.getVeri() instanceof CalismaPlani) {
                    writer.write(((CalismaPlani) gecici.getVeri()).dosyayaFormatla());
                    writer.newLine();
                }
                gecici = gecici.getSonraki();
            }
        } catch (IOException e) {
            System.out.println("Plan dosyası yazma hatası: " + e.getMessage());
        }
    }

    // Dosyadaki planları okuyup bağlı listeye yükler
    @SuppressWarnings("unchecked")
    public void dosyadanYukle() {
        File dosya = new File(DOSYA_YOLU);
        if (!dosya.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(dosya))) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                if (!satir.trim().isEmpty()) {
                    CalismaPlani plan = CalismaPlani.dosyadanOlustur(satir);
                    ekle((T) plan);
                }
            }
        } catch (IOException e) {
            System.out.println("Plan dosyası okuma hatası: " + e.getMessage());
        }
    }

    // Plan ID'ye göre arama
    public CalismaPlani planAra(int planId) {
        Dugum<T> gecici = bas;
        while (gecici != null) {
            if (gecici.getVeri() instanceof CalismaPlani) {
                CalismaPlani plan = (CalismaPlani) gecici.getVeri();
                if (plan.getPlanId() == planId) return plan;
            }
            gecici = gecici.getSonraki();
        }
        return null;
    }

    // Plan ID'ye göre güncelleme
    public boolean planGuncelle(int planId, String yeniDers, String yeniKonu, int yeniSure, java.time.LocalDate yeniTarih, String yeniAciklama) {
        CalismaPlani mevcut = planAra(planId);
        if (mevcut == null) return false;

        mevcut.setDersAdi(yeniDers);
        mevcut.setKonu(yeniKonu);
        mevcut.setHedefSureDakika(yeniSure);
        mevcut.setPlanTarihi(yeniTarih);
        mevcut.setAciklama(yeniAciklama);
        dosyayaKaydet();
        return true;
    }

    // Plan ID'ye göre çift yönlü listeden silme
    public boolean planSil(int planId) {
        Dugum<T> gecici = bas;
        while (gecici != null) {
            if (gecici.getVeri() instanceof CalismaPlani && ((CalismaPlani) gecici.getVeri()).getPlanId() == planId) {
                if (gecici == bas && gecici == son) {
                    bas = null;
                    son = null;
                } else if (gecici == bas) {
                    bas = bas.getSonraki();
                    bas.setOnceki(null);
                } else if (gecici == son) {
                    son = son.getOnceki();
                    son.setSonraki(null);
                } else {
                    gecici.getOnceki().setSonraki(gecici.getSonraki());
                    gecici.getSonraki().setOnceki(gecici.getOnceki());
                }
                boyut--;
                dosyayaKaydet();
                return true;
            }
            gecici = gecici.getSonraki();
        }
        return false;
    }
}
