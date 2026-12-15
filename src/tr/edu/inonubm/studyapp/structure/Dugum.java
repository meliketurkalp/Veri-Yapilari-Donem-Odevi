package tr.edu.inonubm.studyapp.structure;

/**
 * Çift yönlü bağlı listede veri ve komşu düğüm referanslarını tutan jenerik düğüm sınıfı.
 * <p>
 * Projede farklı model nesnelerini (örneğin CalismaPlani, Kullanici, CalismaKaydi)
 * tek bir düğüm şablonuyla taşıyabilmek için generik <T> tip parametresi kullanılmıştır.
 * Düğüm yalnızca kendi verisini ve önceki/sonraki komşularının referanslarını saklar;
 * bağlantıların ekleme ve silme sırasındaki güncellenmesi CiftYonluBagliListe<T> tarafından yönetilir.
 *
 * @param <T> Düğümün taşıdığı veri tipi
 * @author Melike Türkalp
 */

/*
- Dugum<T>, veriyi ve çift yönlü bağlantıları tutan sınıfım.
- <T> sayesinde aynı düğüm tasarımını farklı model tipleriyle kod tekrarı yapmadan kullanabiliyorum.
- veri taşınan nesneye, onceki ve sonraki ise komşu düğümlere referans tutuyor.
- Yeni düğümün bağlantıları başlangıçta null; bunları bağlı listenin ekleme ve silme metotları düzenleyecek.
- Çalışma planının bilgilerini modelde, bağlantılarını düğümde, liste yönetimini CiftYonluBagliListe<T>'de tutarak sorumlulukları ayırıyorum.
*/

public class Dugum<T> {

    // Düğümün bellekte tuttuğu asıl nesne referansı (örneğin bir CalismaPlani nesnesi)
    private T veri;

    // Bir önceki düğümün referansı (geri yönde dolaşma ve çift yönlü bağlantı için)
    private Dugum<T> onceki;

    // Bir sonraki düğümün referansı (ileri yönde dolaşma ve listeyi gezme için)
    private Dugum<T> sonraki;

    /**
     * Verilen nesne ile yeni bir düğüm oluşturur.
     * Düğüm ilk üretildiğinde henüz listeye bağlanmadığı için onceki ve sonraki referansları null başlar.
     *
     * @param veri Düğümde saklanacak veri nesnesi
     */
    public Dugum(T veri) {
        this.veri = veri;
        this.onceki = null;
        this.sonraki = null;
    }

    // Düğümün tuttuğu veriyi döndürür
    public T getVeri() {
        return veri;
    }

    // Düğümün tuttuğu veri referansını günceller
    public void setVeri(T veri) {
        this.veri = veri;
    }

    // Önceki düğüm referansını döndürür
    public Dugum<T> getOnceki() {
        return onceki;
    }

    // Önceki düğüm referansını ayarlar
    public void setOnceki(Dugum<T> onceki) {
        this.onceki = onceki;
    }

    // Sonraki düğüm referansını döndürür
    public Dugum<T> getSonraki() {
        return sonraki;
    }

    // Sonraki düğüm referansını ayarlar
    public void setSonraki(Dugum<T> sonraki) {
        this.sonraki = sonraki;
    }
}