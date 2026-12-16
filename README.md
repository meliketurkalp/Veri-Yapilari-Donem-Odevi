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
* `planAra(planId)`, ortak listedeki planı `IkiliAramaAgaci` üzerinden bulur. Listeye ekleme, dosyadan yükleme ve silme sırasında indeks güncellenir. AVL dönüşleri ağacı dengede tutar. Plan kimlikleri sıralı gelse bile indekste arama, ekleme ve silme O(log n) sürer. Bağlı listede silinecek düğümü bulmak ise O(n) sürebilir.
* İlk hafta plan kimliğine göre doğrusal arama ayrı bir örnekte denendi. [İlk hafta kodu](https://github.com/meliketurkalp/Veri-Yapilari-Donem-Odevi/commit/c1bc1058affeb5dc34a25a45c07ea7bd8f3d4601)

### Berfin — Swing Arayüz ve Arama/Sıralama

- **GirisEkrani, KayitEkrani:** Giriş ve kayıt ekranları, `KullaniciServisi` üzerinden çalışır. Kayıtta ad, soyad, bölüm ve sınıf alınır. Şifreler özetlenerek saklanır.
- **AnaEkran:** Çalışma planlarını listeler, ekler, günceller ve siler (`PlanServisi`). Ders/konu araması, tarihe ve süreye göre sıralama, "Sıradaki Görev" (`GorevKuyrugu`), takvim ve mesajlar bu ekrandan açılır. Yönetici plan eklemez/silmez, sadece görüntüler.
- **TakvimEkrani:** Aylık takvim, güne tıklayınca gün detayı. Yönetici görünümünde plan sahibinin adı da görünür.
- **OgrenciPaneli:** Solda takvim, ortada günün görevleri. Görevler ✔ (tamamlandı), ○ (bekliyor), ✘ (geçmişte yapılmadı), ➜ (yarına aktarıldı) işaretleriyle gösterilir. Günlük ilerleme çubuğu `HesaplamaMotoru`'ndan gelir. Yapılmayan görev yarına aktarılabilir, silinen görev `GeriAlYigini` ile geri alınabilir. Geçmiş günler değiştirilemez.
- **YoneticiPaneli:** Öğrencileri haftalık başarı yüzdesine göre sıralar (kendi yazdığımız birleştirme sıralaması, O(n log n)), tebrik mesajı gönderir ve kullanıcı siler.
- **AramaSiralamaMotoru:** Doğrusal arama O(n), kararlı insertion sort (tarih ve süreye göre).
- **CalismaPlanlamaMotoru:** Planlardan çalışma sırası önerir. Önce tarih, aynı gün içinde uzun plan öne alınır.
- **UygulamaServisleri:** Arayüzün tüm servis ve listelere eriştiği ortak merkez. İlk açılışta eski `kullanicilar.txt` hesaplarını yeni sisteme aktarır.
- **MesajDeposu, GorevDurumDeposu:** Tebrik mesajlarını ve ertelenen görevleri dosyada tutar.
- Veriler `data/` klasöründeki metin dosyalarında tutulur (planlar, kullanıcılar, çalışma kayıtları, günlük onaylar, mesajlar).

### Merve — Karma Tablo (Hash Table) 
#### Dosya İşlemleri (Veri Kalıcılığı) ve Hash Tablosu Entegrasyonu

Projede kullanılan veri yapıları (Hash Tablosu ve Çift Yönlü Bağlı Liste) ile model nesnelerinin program kapandıktan sonra kaybolmaması için **Java File I/O (`BufferedReader` / `BufferedWriter`)** tabanlı kalıcı depolama altyapısı oluşturulmuştur.

#### Genel Mimari ve Teknik Özellikler
* **Tampon Bellekli Okuma/Yazma:** Disk erişim maliyetini azaltmak ve satır bazlı işlem (`readLine()`, `newLine()`) yapabilmek için standart `FileReader` ve `FileWriter` sınıfları `BufferedReader` ve `BufferedWriter` ile sarmalanmıştır.
* **Otomatik Dizin Yönetimi:** Kayıt dosyalarının bulunduğu `data/` klasörünün eksik olması durumunda `FileNotFoundException` hatasını önlemek için `dosya.getParentFile().mkdirs()` kontrolü eklenmiştir.
* **Veri Formatı:** Tüm kayıtlar `.txt` dosyalarında noktalı virgül (`;`) ayıracı ile yapılandırılmış satırlar halinde tutulmaktadır.
* **Tutarlı Güncelleme ve Silme:** Kayıt silme ve güncelleme işlemlerinde veri bütünlüğünü korumak amacıyla dosyalar `FileWriter(..., false)` (üzerine yazma) moduyla güncel bellek durumuna göre yeniden yazılır.

---

#### Modül Bazlı Yapılan Geliştirmeler

#### 1. Hash Tablosu Modülü (`HashTable.java`, `Node.java`, `Main.java`)
* **Yapı ve Çakışma Çözümü:** Sabit `10` boyutlu (`size = 10`) dizi üzerinde, çakışmaları (collision) önlemek için **Separate Chaining (Ayrık Zincirleme - Tek Yönlü Bağlı Liste)** yöntemi uygulanmıştır.
* **Hash Fonksiyonu:** Öğrenci okul numarasının son rakamını negatif değerlere karşı güvenli şekilde hesaplayan `Math.abs(key) % size` fonksiyonu kullanılmıştır.
* **CRUD ve Kalıcılık:** `ekle`, `ara`, `guncelle`, `sil` ve `yazdir` işlemlerinin yanı sıra `dosyayaKaydet()` ve `dosyadanYukle()` metotları eklenmiştir.
* **Konsol Arayüzü:** `Main.java` içerisinde kullanıcı etkileşimli `Scanner` menüsü oluşturulmuş; program başlatıldığında `data/hash_kayitlari.txt` dosyasındaki kayıtların otomatik olarak belleğe yüklenmesi sağlanmıştır.

#### 2. Model Sınıfları ve Dosya Yöneticileri (`src/model/`)
Mevcut model sınıflarının değişken yapıları korunarak her sınıfa nesneyi dosya satırına dönüştüren `dosyayaFormatla()` ve satırdan nesne üreten `dosyadanOlustur(String satir)` metotları eklenmiş, her biri için ayrı CRUD dosya yöneticisi yazılmıştır:
* **`Kullanici` & `KullaniciDosyaIslemleri`:** Kullanıcı bilgilerini `data/kullanicilar.txt` dosyasında saklar; ekleme, listeleme, ID ile arama, güncelleme ve silme işlemlerini gerçekleştirir.
* **`CalismaKaydi` & `CalismaKaydiDosyaIslemleri`:** Gerçekleşen çalışma oturumlarını `data/calisma_kayitlari.txt` dosyasında kalıcı olarak yönetir.
* **`GunlukOnay` & `GunlukOnayDosyaIslemleri`:** Günlük çalışma onay durumlarını ve zaman damgalarını (`LocalDateTime`) `data/gunluk_onaylar.txt` dosyasında tutar.

#### 3. Çift Yönlü Bağlı Liste ve Çalışma Planları (`src/tr/edu/inonubm/studyapp/`)
* **`CalismaPlani` & `CiftYonluBagliListe<T>`:** Çift yönlü bağlı liste üzerinde tutulan çalışma planlarının kalıcı olması için `dosyayaKaydet()`, `dosyadanYukle()`, `planAra()`, `planGuncelle()` ve `planSil()` metotları eklenerek verilerin `data/calisma_planlari.txt` dosyasıyla senkronize çalışması sağlanmıştır.

---

#### Veri Dosyaları Yapısı (`data/`)
```text
data/
├── hash_kayitlari.txt      # Hash Tablosu öğrenci numarası ve isim kayıtları (okulNo;isim)
├── kullanicilar.txt        # Sistem kullanıcı kayıtları
├── calisma_planlari.txt    # Çift yönlü bağlı listede tutulan çalışma planları
├── calisma_kayitlari.txt   # Tamamlanan çalışma süresi ve oturum kayıtları
└── gunluk_onaylar.txt      # Günlük onay durumları ve zaman bilgileri


## Çalıştırma Adımları
1. Depoyu bilgisayarınıza klonlayın ve projeyi Eclipse IDE üzerinden içe aktarın (**File > Import > Existing Projects into Workspace**).
2. Projenin JDK sürümünü (Java 17/21) kontrol edin.
3. Uygulamayı başlatmak için src/tr/edu/inonubm/studyapp/gui/GirisEkrani.java dosyasına sağ tıklayıp Run As > Java Application seçin. Uygulama proje kök klasöründen çalıştırılmalıdır (data/ klasörü orada oluşur).
4. Mevcut aşamadaki testleri çalıştırmak için `src/tr/edu/inonubm/studyapp/METADS_Plan.java` (veya `deneme.AramaDenemesi`, `deneme.KarmaTabloDenemesi` ve `model.Main` örneklerine) sağ tıklayıp **Run As > Java Application** seçeneğini kullanın.

## Yararlanılan Kaynaklar
* Veri Yapıları ders notları, laboratuvar föyleri ve *C & Java ile Veri Yapılarına Giriş* (Olcay Taner Yıldız).
* Proje planlama, Java doğrulama/veri yapısı kavramlarını pekiştirme, hata ayıklama ve README dokümantasyonunu düzenleme süreçlerinde yapay zekâ araçlarından (ChatGPT, Gemini) öğrenme ve rehberlik amaçlı yararlanılmış; kodlar anlaşılarak ve test edilerek projeye dahil edilmiştir.
