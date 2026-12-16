package tr.edu.inonubm.studyapp.structure;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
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
    private final IkiliAramaAgaci planIndeksi = new IkiliAramaAgaci();
    private static final String DOSYA_YOLU = "data/calisma_planlari.txt";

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
    	if (veri == null) {
            return;
        }
    	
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
        if (veri instanceof CalismaPlani) {
            planIndeksi.ekle((CalismaPlani) veri);
        }
    }
    
 /* dolaşırken geçici kullanmamızın sebebi liste başını korumak. 
  * liste boşsa başlangıç null olur. döngü çalışmaz.
  * Başlangıçta hem bas hem gecici birinci düğümü gösterir.
  * gecici değişkenini bir sonraki düğüme geçirir.
  */
    public boolean sil(T hedefVeri) {
        if (hedefVeri == null || bas == null) {
            return false;
        }

        Dugum<T> gecici = bas;
        while (gecici != null) {
            if (hedefVeri.equals(gecici.getVeri())) {
                dugumuCikar(gecici);
                if (hedefVeri instanceof CalismaPlani) {
                    planIndeksi.sil(((CalismaPlani) hedefVeri).getPlanId());
                }
                return true;
            }
            gecici = gecici.getSonraki();
        }
        return false;
    }
    
    private void dugumuCikar(Dugum<T> silinecek) {
        if (silinecek == bas && silinecek == son) {
            bas = null;
            son = null;
        } else if (silinecek == bas) {
            bas = bas.getSonraki();
            bas.setOnceki(null);
        } else if (silinecek == son) {
            son = son.getOnceki();
            son.setSonraki(null);
        } else {
            silinecek.getOnceki().setSonraki(silinecek.getSonraki());
            silinecek.getSonraki().setOnceki(silinecek.getOnceki());
        }
        boyut--;
    }
    
    public void dolas() {

        Dugum<T> gecici = bas;

        while (gecici != null) {
            System.out.println(gecici.getVeri());
            gecici = gecici.getSonraki();
        }
    }
    
    public void geriyeDolas() {
        Dugum<T> gecici = son;
        while (gecici != null) {
            System.out.println(gecici.getVeri());
            gecici = gecici.getOnceki();
        }
    }
    
 // Listedeki tüm elemanları List olarak döndürür (arayüz ekranları için)
    public java.util.List<T> listele() {
        java.util.List<T> sonuc = new java.util.ArrayList<>();
        Dugum<T> gecici = bas;
        while (gecici != null) {
            sonuc.add(gecici.getVeri());
            gecici = gecici.getSonraki();
        }
        return sonuc;
    }
    public Dugum<T> getBas() {
        return bas;
    }

    public Dugum<T> getSon() {
        return son;
    }

    public int getBoyut() {
        return boyut;
    }

    public boolean bosMu() {
        return boyut == 0;
    }
    
    //private static final String DOSYA_YOLU = "data/calisma_planlari.txt";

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
        if (!dosya.exists()) {
            try {
                if (dosya.getParentFile() != null) dosya.getParentFile().mkdirs();
                dosya.createNewFile();
            } catch (IOException e) {
                System.out.println("Plan dosyası oluşturulamadı: " + e.getMessage());
            }
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(dosya))) {
            String satir;
            while ((satir = reader.readLine()) != null) {
                if (satir.trim().isEmpty()) continue;
                try {
                    CalismaPlani plan = CalismaPlani.dosyadanOlustur(satir);
                    ekle((T) plan);
                } catch (Exception e) {
                    System.out.println("Bozuk plan satırı atlandı: " + satir);
                }
            }
        } catch (IOException e) {
            System.out.println("Plan dosyası okuma hatası: " + e.getMessage());
        }
    }


    // Plan ID'ye göre arama
    public CalismaPlani planAra(int planId) {
        return planIndeksi.ara(planId);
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
                planIndeksi.sil(planId);
                dosyayaKaydet();
                return true;
            }
            gecici = gecici.getSonraki();
        }
        return false;
    }
}
