package tr.edu.inonubm.studyapp;

import java.time.LocalDate;
import tr.edu.inonubm.studyapp.model.CalismaPlani;
import tr.edu.inonubm.studyapp.service.PlanServisi;
import tr.edu.inonubm.studyapp.structure.CiftYonluBagliListe;

/**
 * META-DS Bireysel Çalışma Planı ve Hedef Takip Sistemi Başlangıç ve Entegrasyon Sınıfı.
 * @author Melike Türkalp
 */
public class METADS_Plan {

    public static void main(String[] args) {
        uygulamayiBaslat();
    }

    public static void uygulamayiBaslat() {
        // 1. Tek Gerçek Veri Kaynağı olan ortak bağlı listeyi oluştur
        CiftYonluBagliListe<CalismaPlani> ortakPlanListesi = new CiftYonluBagliListe<>();

        // 2. PlanServisi'ni bu ortak listeye bağla (Berfin'in GUI ekranları bu servisi kullanacak)
        PlanServisi planServisi = new PlanServisi(ortakPlanListesi);

        // --- TEST SENARYOSU (Arayüz öncesi doğrulama) ---
        CalismaPlani plan1 = new CalismaPlani(
                1, 1, "Veri Yapıları", "Çift Yönlü Bağlı Liste",
                90, LocalDate.of(2026, 12, 15), "Temel düğüm bağlantıları"
        );
        CalismaPlani plan2 = new CalismaPlani(
                2, 1, "Veri Yapıları", "İkili Arama Ağacı",
                60, LocalDate.of(2026, 12, 16), "Arama ve silme mantığı"
        );
        CalismaPlani plan3 = new CalismaPlani(
                3, 2, "Algoritmalar", "Sıralama",
                45, LocalDate.of(2026, 12, 17), "Farklı kullanıcı planı"
        );

        planServisi.planEkle(plan1);
        planServisi.planEkle(plan2);
        planServisi.planEkle(plan3);

        System.out.println("=== 1. İleri Dolaşma (Baştan Sona) ===");
        ortakPlanListesi.dolas();

        System.out.println("\n=== 2. Geri Dolaşma (Sondan Başa - Çift Yönlülük Kanıtı) ===");
        ortakPlanListesi.geriyeDolas();

        System.out.println("\n=== 3. Güncelleme Testi (Plan ID: 2) ===");
        planServisi.planGuncelle(2, "Veri Yapıları", "BST & AVL", 75, LocalDate.of(2026, 12, 16), "Güncellendi");
        System.out.println("Bulunan güncellenmiş plan: " + planServisi.planBul(2));

        System.out.println("\n=== 4. Silme Testi (Plan ID: 1 siliniyor) ===");
        planServisi.planSil(1);
        System.out.println("Silme sonrası kalan boyut: " + ortakPlanListesi.getBoyut());
        ortakPlanListesi.dolas();

        // Arayüz (Berfin) bağlandığında buraya Swing ekranı çağrısı eklenecek:
        // SwingUtilities.invokeLater(() -> new GirisEkrani(planServisi, ...).setVisible(true));
    }
}