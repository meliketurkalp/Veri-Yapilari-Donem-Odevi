# METADS — Bireysel Çalışma Planı ve Hedef Takip Sistemi

**Ders:** Veri Yapıları (2026 Güz Dönemi)  
**Proje Kodu:** VY-005  
**Geliştirme Ortamı:** Java (Eclipse / VS Code), Java Swing

## Proje Özeti
METADS; kullanıcıların ders ve konu bazlı çalışma planları oluşturmasını, gerçekleşen çalışma sürelerini kaydetmesini, günlük/haftalık ilerlemelerini takip etmesini ve hedeflerini arayarak sıralamasını sağlayan bir masaüstü uygulamasıdır. Veriler veritabanı kullanılmadan, proje içinde özel uzantılı metin dosyalarında tutulacak; açılışta bellekteki veri yapılarına yüklenip değişiklik sonrası dosyaya toplu olarak yazılacaktır.

## Mimari ve Paket Yapısı
* **Ana paket:** `tr.edu.inonubm.studyapp` (`METADS_Plan` başlangıç sınıfı)
* **Modeller (`model`):** `Kullanici`, `CalismaPlani`, `CalismaKaydi`, `GunlukOnay`, `SilmeIslemi`
* **Veri Yapıları (`structure`):** `Dugum<T>`, `CiftYonluBagliListe<T>`, `KarmaTablo`, `AgacDugumu`, `IkiliAramaAgaci`, `GorevKuyrugu`, `GeriAlYigini`
* **Servisler (`service`):** `PlanServisi`, `KullaniciServisi`, `KayitServisi`, `GunlukTakipServisi`, `HesaplamaMotoru`, `AramaSiralamaMotoru`, `CalismaPlanlamaMotoru`, `CalismaSirasiServisi`, `DosyaYonetimi`
* **Arayüz (`gui`):** Giriş, kayıt, ana ekran, takvim, gün detayı ve yönetici ekranları

**Genel Akış:** Arayüz ekranları (`Berfin`) işlemleri doğrudan veri yapılarına değil, servis katmanına iletir. `PlanServisi` (`Melike`), `Kayit/Hesaplama` (`Diyar`), `Arama/Sıralama` (`Berfin`) ve `DosyaYonetimi` (`Merve`) ortak `CiftYonluBagliListe` üzerinde çalışır; hızlı erişim `KarmaTablo` (`Merve`), sıralı/kuyruk işlemleri ise ağaç ve kuyruk yapıları (`Ahmet`) ile desteklenir.

## Güncel Görev Dağılımı ve Sorumluluklar

| Üye | Sorumlu Olduğu Sınıflar | Görev Sınırı |
| :--- | :--- | :--- |
| **Melike** | `METADS_Plan`, `CalismaPlani`, `Dugum<T>`, `CiftYonluBagliListe<T>`, `PlanServisi` | Plan işlemlerini yürütür; ortak bağlı liste ve indeks tutarlılığını sağlar. |
| **Diyar** | `Kullanici`, `CalismaKaydi`, `GunlukOnay`, `SilmeIslemi`, `KullaniciServisi`, `KayitServisi`, `GunlukTakipServisi`, `HesaplamaMotoru`, `GeriAlYigini` | Kayıt ilişkilerini, süre/ilerleme hesaplamalarını, günlük onay kurallarını ve geri alma yapısını geliştirir. |
| **Ahmet** | `AgacDugumu`, `IkiliAramaAgaci`, `GorevKuyrugu`, `CalismaSirasiServisi` | Ağaç ve kuyruk veri yapılarının iç işlemlerini ve çalışma sırası akışını geliştirir. |
| **Berfin** | `gui` ekranları, `AramaSiralamaMotoru`, `CalismaPlanlamaMotoru` | Swing ekranlarını servislere bağlar; filtreleme, sıralama ve çalışma sırası önerisini geliştirir. |
| **Merve** | `KarmaTablo` (gerekirse `HashKaydi`), `DosyaYonetimi` | Anahtar/kimlik ile hızlı erişimi, çakışma çözümünü ve metin dosyası kalıcılığını geliştirir. |

## Mevcut Geliştirme Durumu ve Bireysel Katkılar

### Melike — Plan Modeli ve Çift Yönlü Bağlı Liste
* `CalismaPlani.java`: Plan ve kullanıcı kimlikleri (`final int`), ders, konu, hedef süre, `LocalDate` tarih ve açıklama alanları ile doğrulama kontrolleri (`pozitifSayiDogrula`, `zorunluMetinDogrula`, `tarihDogrula`) yazıldı.
* `Dugum.java`: Her model tipiyle çalışabilen jenerik `Dugum<T>` yapısı (`veri`, `onceki`, `sonraki`) oluşturuldu.
* `CiftYonluBagliListe.java`: `bas`, `son` ve `boyut` takibi ile `O(1)` sona ekleme (`ekle`) ve `O(n)` ileri dolaşma (`dolas`) metotları geliştirildi.
* `METADS_Plan.java`: Boş liste dolaşma, örnek plan ekleme/listeleme, bağımsız düğüm kontrolü ve geçersiz süre (`IllegalArgumentException`) denemeleri konsol üzerinden test edildi.
* *Sıradaki adım:* `sil` metodunu tamamlamak, geri bağlantıları test etmek ve `PlanServisi` üzerinden diğer yapılarla entegre etmek.

### Diyar — Kullanıcı, Kayıt, Onay Modelleri ve İlerleme Hesabı
* `Kullanici.java`, `CalismaKaydi.java`, `GunlukOnay.java`: Temel alanlar `int` kimlik ve `LocalDate` standartlarıyla oluşturuldu.
* `Main.java` (1. hafta denemesi): Örnek çalışma kayıtlarının toplam süresi, yüzde ilerleme ve kalan süre hesabı ile `.metads` uzantılı örnek metin dosyası okuma/yazma akışı test edildi.
* `HesaplamaMotoru`: Melike'nin ortak `CiftYonluBagliListe` yapısındaki gerçek plan ve çalışma kayıtlarından toplam dakika, kalan dakika, yüzde ilerleme ve günlük/haftalık toplam hesaplar. Berfin ekranda `ilerlemeYuzdesi(planId)` ve `kalanSureDakika(planId)` sonuçlarını gösterebilir.
* `KullaniciServisi`, `KayitServisi`, `GunlukTakipServisi`: Kullanıcı kaydı/girişi, çalışma kaydı ekleme/düzeltme/silme ve günlük onay işlemlerini ekranlardan ayrı yürütür. Kayıt değişince ilgili günün onayı kaldırılır.
* `SilmeIslemi` ve `GeriAlYigini`: `KayitServisi.planSilVeKayitlariKaldir(...)` planı Melike'nin `PlanServisi` üzerinden siler, bağlı çalışma kayıtlarını kaldırır ve son silineni geri alma yığınına koyar. `sonPlanSilmeyiGeriAl(...)` planla kayıtları birlikte geri getirir. Bu akış ortak plan listesiyle denendi.
* *Bağlantı bekleyen işler:* Berfin'in ayrı `arayuz` dalındaki ekranlarının bu servisleri çağırması; Merve'nin ortak `DosyaYonetimi` sınıfının servislerdeki `kaydet` geri çağrısına bağlanması; Melike'nin plan silme/geri alma akışını kendi `PlanServisi` açısından incelemesi. Bu bağlantılar henüz yapılmadığı için tam uygulama olarak sunulmamalıdır.

### Ahmet — Görev kuyruğu ve plan kimliğiyle arama
* `GorevKuyrugu`, çalışma planlarını eklenme sırasıyla tutar. `siradaki()` ilk planı gösterir, `cikar()` ilk planı çıkarır. Kuyruk boşken ikisi de `null` döner.
* `CalismaSirasiServisi`, ortak listedeki kullanıcı planlarını kimlikle sıraya alır. Örneğin 2 ve ardından 1 seçilirse önce plan 2 gösterilir. Plana bakmak sırayı korur, sıradan çıkarmak bir sonraki plana geçirir. Ortak listeden silinen planlar atlanır.
* `planAra(planId)`, ortak listedeki planı `IkiliAramaAgaci` üzerinden bulur. Listeye ekleme, dosyadan yükleme ve silme sırasında indeks güncellenir. Arama maliyeti ağaç yüksekliği kadardır.
* İlk hafta plan kimliğine göre doğrusal arama ayrı bir örnekte denendi. [İlk hafta kodu](https://github.com/meliketurkalp/Veri-Yapilari-Donem-Odevi/commit/c1bc1058affeb5dc34a25a45c07ea7bd8f3d4601)

### Berfin — Swing Arayüz Ön Çalışması
* `GirisEkrani.java` ve `KayıtEkrani.java`: Java Swing tabanlı temel giriş ve kayıt ekranı bileşenleri oluşturuldu.
* *Sıradaki adım:* Panelleri ortak paket yapısına taşıyıp servis katmanına bağlamak; arama/sıralama motorunu eklemek.

### Merve — Karma Tablo (Hash Table) Denemesi
* `HashTable.java`, `Node.java` ve `KarmaTabloDenemesi.java`: Temel karma tablo yapısı ve düğüm denemesi eklendi.
* *Sıradaki adım:* `DosyaYonetimi` sınıfını tamamlamak.

## Çalıştırma Adımları
1. Depoyu bilgisayarınıza klonlayın ve projeyi Eclipse IDE üzerinden içe aktarın (**File > Import > Existing Projects into Workspace**).
2. Projenin JDK sürümünü (Java 17/21) kontrol edin.
3. Mevcut aşamadaki testleri çalıştırmak için `src/tr/edu/inonubm/studyapp/METADS_Plan.java` (veya `deneme.AramaDenemesi`, `deneme.KarmaTabloDenemesi` ve `model.Main` örneklerine) sağ tıklayıp **Run As > Java Application** seçeneğini kullanın.

## Yararlanılan Kaynaklar
* Veri Yapıları ders notları, laboratuvar föyleri ve *C & Java ile Veri Yapılarına Giriş* (Olcay Taner Yıldız).
* Proje planlama, Java doğrulama/veri yapısı kavramlarını pekiştirme, hata ayıklama ve README dokümantasyonunu düzenleme süreçlerinde yapay zekâ araçlarından (ChatGPT, Gemini) öğrenme ve rehberlik amaçlı yararlanılmış; kodlar anlaşılarak ve test edilerek projeye dahil edilmiştir.
