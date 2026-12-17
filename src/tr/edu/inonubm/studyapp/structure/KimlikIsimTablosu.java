package tr.edu.inonubm.studyapp.structure;

/**
 * Merve'nin HashTable (karma tablo) yapısını arayüz için açan ince katman.
 * HashTable'ın metotları paket içi olduğu için bu sınıf aynı pakette durur.
 * Kimlik (int) -> isim (String) eşlemesini O(1) ortalama sürede bulur; dosyaya yazmaz, sadece bellekte tutar.
 */
public class KimlikIsimTablosu {

    private final HashTable tablo = new HashTable();

    public void ekle(int kimlik, String isim) {
        tablo.bellegeEkle(kimlik, isim);
    }

    /** Kimliğe ait ismi döndürür, yoksa null. */
    public String isimBul(int kimlik) {
        Node dugum = tablo.ara(kimlik);
        return dugum == null ? null : dugum.isim;
    }
    // dosyaya kaydetme işlemi yapılsın diye eklendi **Merve**
    public void dosyayaKaydet() {
    tablo.dosyayaKaydet();
}
}
