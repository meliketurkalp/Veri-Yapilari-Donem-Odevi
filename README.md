# METADS — Bireysel Çalışma Planı ve Hedef Takip Sistemi

**Ders:** Veri Yapıları (2026 Güz Dönemi)  
**Proje Kodu:** VY-005  
**Geliştirme Ortamı:** Java (Eclipse), Java Swing. JDK 17 veya üzeri gerekir (JDK 21 ile derlenip denenmiştir). Harici kütüphane kullanılmaz.  
**Başlangıç sınıfı:** `tr.edu.inonubm.studyapp.METADS_Plan`

## Proje Özeti
METADS; kullanıcıların ders ve konu bazlı çalışma planları oluşturmasını, gerçekleşen çalışma sürelerini kaydetmesini, günlük/haftalık ilerlemelerini takip etmesini ve hedeflerini arayarak sıralamasını sağlayan bir masaüstü uygulamasıdır. Veriler veritabanı kullanılmadan, proje içindeki `data/` klasöründe metin dosyalarında tutulur. Açılışta dosyalardaki veriler bellekteki veri yapılarına yüklenir; ekleme, silme, güncelleme, arama ve sıralama işlemleri veri yapıları üzerinde yapılır; kaydederken veriler dosyaya toplu olarak baştan yazılır. Uygulama yalnızca Swing arayüzüyle çalışır, konsol uygulaması değildir.

## Kurulum ve Çalıştırma
1. **Gereksinimler:** JDK 17 veya üzeri ve Eclipse (veya Java projesi açabilen başka bir IDE). Harici kütüphane gerekmez.
2. **Projeyi açma:** Eclipse'te `File → Import → Existing Projects into Workspace` ile proje klasörünü seçin (veya depoyu `Git` ile klonlayıp içe aktarın). Kaynak klasörü `src`'tir.
3. **Karakter kodlaması:** Projeye sağ tık → `Properties → Resource → Text file encoding` bölümünde **UTF-8** seçili olmalıdır (Türkçe karakterler için).
4. **Çalıştırma:** `tr.edu.inonubm.studyapp.METADS_Plan` sınıfına sağ tık → `Run As → Java Application`. Giriş ekranı açılır. Çalışma klasörü proje kökü olmalıdır, çünkü veri dosyalarına `data/` göreli yoluyla erişilir (Eclipse varsayılan olarak bunu kullanır).
5. **İlk kullanım:** `data/` klasörü yoksa uygulama kendisi oluşturur; ilk açılışta veri dosyaları boştur. Giriş ekranından kayıt ekranına geçip rol olarak **Öğrenci** veya **Yönetici** seçerek hesap oluşturun, ardından giriş yapıp plan ekleyin. Hazır örnek veri dosyası bulunmamaktadır, veriler arayüzden girilir.
6. **Not:** Veri dosyaları uygulama çalışırken güncellendiği için aynı anda iki uygulama penceresi açılmamalıdır (son kaydeden dosyayı baştan yazar).

## Mimari ve Paket Yapısı
* **Ana paket:** `tr.edu.inonubm.studyapp` (`METADS_Plan` başlangıç sınıfı)
* **Modeller (`model`):** `Kullanici`, `CalismaPlani`, `CalismaKaydi`, `GunlukOnay`, `SilmeIslemi` ve dosya satırı dönüşümü için `KullaniciDosyaIslemleri`, `CalismaKaydiDosyaIslemleri`, `GunlukOnayDosyaIslemleri`
* **Veri Yapıları (`structure`):** `Dugum<T>`, `CiftYonluBagliListe<T>`, `AgacDugumu`, `IkiliAramaAgaci` (AVL), `GorevKuyrugu`, `GeriAlYigini`, `HashTable`, `Node`, `KimlikIsimTablosu`
* **Servisler (`service`):** `PlanServisi`, `KullaniciServisi`, `KayitServisi`, `GunlukTakipServisi`, `HesaplamaMotoru`, `AramaSiralamaMotoru`, `CalismaPlanlamaMotoru`, `CalismaSirasiServisi`, `UygulamaServisleri` (ortak liste ve servislerin kurulduğu, dosyaların yüklendiği merkez)
* **Arayüz (`gui`):** `GirisEkrani`, `KayitEkrani`, `SifreSifirlaEkrani`, `GirisDogrulama`, `AnaEkran`, `TakvimEkrani`, `OgrenciPaneli`, `YoneticiPaneli`, `GorevDurumDeposu`, `MesajDeposu`
* **Deneme (`deneme`):** `KarmaTabloDenemesi` (karma tablo deneme sınıfı)

**Genel Akış:** `METADS_Plan` önce `UygulamaServisleri.getir()` ile ortak listeleri (kullanıcı, plan, çalışma kaydı, günlük onay) ve servisleri kurar, `data/` dosyalarını yükler; ardından `GirisEkrani` ile arayüzü başlatır. Arayüz ekranları işlemleri büyük ölçüde servis katmanı üzerinden yürütür; ekranlar aynı ortak listeleri ve servisleri `UygulamaServisleri.getir()` ile paylaşır, kopya veri üretmez.

```text
METADS_Plan
 ├─ UygulamaServisleri.getir()  → ortak listeler + servisler kurulur, data/ dosyaları yüklenir
 └─ GirisEkrani                 → giriş / kayıt (KullaniciServisi)
      └─ AnaEkran               → plan listesi (PlanServisi), arama/sıralama (AramaSiralamaMotoru),
                                  sıradaki görev (CalismaSirasiServisi, GorevKuyrugu)
           ├─ OgrenciPaneli     → günlük görevler, ilerleme (HesaplamaMotoru),
                                  çalışma kaydı (KayitServisi), günlük onay (GunlukTakipServisi), geri al (GeriAlYigini)
           ├─ TakvimEkrani      → aylık takvim, gün detayı
           └─ YoneticiPaneli    → öğrenci listesi ve haftalık özetler
```

## Kullanılan Veri Yapıları ve Tercih Gerekçeleri

| Veri yapısı | Projedeki kullanım yeri | Neden tercih edildi |
| :--- | :--- | :--- |
| **Çift yönlü bağlı liste** (`Dugum<T>`, `CiftYonluBagliListe<T>`) | Dört ortak ana liste: planlar, kullanıcılar, çalışma kayıtları, günlük onaylar | Kayıt sayısı değişkendir; dizideki gibi sabit boyut ve ortadan silmede kaydırma gerekmez. Sona ekleme O(1)'dir, düğümde önceki/sonraki bağı olduğu için silme ve geriye dolaşma kolaydır. |
| **AVL ağacı** (`AgacDugumu`, `IkiliAramaAgaci`) | Plan kimliğine göre hızlı arama; ortak plan listesinin içinde, listedeki aynı plan nesnelerine referans verir | Listede kimlikle arama O(n)'dir, dengeli ağaçta O(log n). Kimlikler sıralı gelse bile ağaç dönüşlerle dengede kalır. |
| **Karma tablo** (`HashTable`, `Node`, `KimlikIsimTablosu`) | Kullanıcı kimliğinden kullanıcı adını bulma (ekranlarda plan sahibinin adı) | Anahtara göre ortalama O(1) erişim. Çakışmalar ayrık zincirleme (separate chaining) ile çözülür. |
| **Kuyruk (FIFO)** (`GorevKuyrugu`) | "Sıradaki Görev" / çalışma sırası | Seçilen planlar eklenme sırasıyla işlenir. |
| **Yığın (LIFO)** (`GeriAlYigini`) | Silinen planı ve bağlı çalışma kayıtlarını geri alma (`SilmeIslemi`) | Son silinen işlem ilk geri alınır. |
| **Arama ve sıralama algoritmaları** (`AramaSiralamaMotoru`, `YoneticiPaneli`) | Plan arama/sıralama, yönetici haftalık sıralaması | Hazır sıralama yerine kendi yazdığımız doğrusal arama, kararlı insertion sort ve birleştirme sıralaması kullanılır. |

Her üyenin kendi yapılarına ilişkin ayrıntılı açıklama aşağıdaki bireysel katkı bölümlerindedir.

## Veri Saklama ve Açılış/Kaydetme Akışı
1. **Açılışta** `data/` klasöründeki dosyalar bir kez okunur, satırlar doğrulanır ve ilgili veri yapılarına yüklenir. Açılışta dosyaların üzerine yazılmaz ve hazır örnek veri eklenmez.
2. **Değişiklik** (ekleme, güncelleme, silme, sıralama, arama) veri yapıları üzerinde yapılır: doğrulama → ilgili veri yapılarını güncelleme → kaydetme → ekranı yenileme.
3. **Kaydetmede** veri yapısındaki veriler dosyaya toplu olarak baştan yazılır; dosya üzerinde satır satır değişiklik yapılmaz.

| Dosya (`data/`) | İçerik |
| :--- | :--- |
| `calisma_planlari.txt` | Çalışma planları (`CiftYonluBagliListe`) |
| `kullanicilar.txt` | Kullanıcı kayıtları |
| `calisma_kayitlari.txt` | Gerçekleşen çalışma kayıtları |
| `gunluk_onaylar.txt` | Günlük onay durumları |
| `hash_kayitlari.txt` | Kullanıcı kimliği ve kullanıcı adı (karma tablo) |
| `gorev_durumlari.txt` | Görev durumu (bekliyor, tamamlandı, ertelendi) ve erteleme bağı |
| `mesajlar.txt` | Yöneticinin gönderdiği tebrik mesajları |

Satırlar noktalı virgül (`;`) ile ayrılmış alanlardan oluşur. Kullanıcı, plan, kayıt ve onay dosyalarında bozuk veya eksik satır atlanır.

## Temel Tasarım Kararları
* Tüm kimlikler `int`'tir ve oluşturulduktan sonra değiştirilmez.
* Tarihler bellekte `LocalDate`, dosyada standart (ISO) tarih metni olarak tutulur.
* Tamamlanma durumu ve ilerleme, çalışma kayıtlarının toplamından hesaplanır (`HesaplamaMotoru`).
* Gecikmiş hedef, plan tarihi geçmiş ve hedef tamamlanmamışsa gösterilir; planın tarihi değiştirilmez.
* Çalışma kaydı değiştiğinde ilgili günün onayı kaldırılır.
* Yarına erteleme, kullanıcının isteğiyle yeni bir plan (kopya) oluşturur ve kaynak görevle bağlantısı `GorevDurumDeposu`'nda tutulur.

## Güncel Görev Dağılımı ve Sorumluluklar

| Üye | Sorumlu Olduğu Sınıflar | Görev Sınırı |
| :--- | :--- | :--- |
| **Melike** | `METADS_Plan`, `CalismaPlani`, `Dugum<T>`, `CiftYonluBagliListe<T>`, `PlanServisi` | Plan işlemlerini yürütür; ortak bağlı liste ve indeks tutarlılığını sağlar. |
| **Diyar** | `Kullanici`, `CalismaKaydi`, `GunlukOnay`, `SilmeIslemi`, `KullaniciServisi`, `KayitServisi`, `GunlukTakipServisi`, `HesaplamaMotoru`, `GeriAlYigini` | Kayıt ilişkilerini, süre/ilerleme hesaplamalarını, günlük onay kurallarını ve geri alma yapısını geliştirir. |
| **Ahmet** | `AgacDugumu`, `IkiliAramaAgaci`, `GorevKuyrugu`, `CalismaSirasiServisi` | Ağaç ve kuyruk veri yapılarının iç işlemlerini ve çalışma sırası akışını geliştirir. |
| **Berfin** | `gui` ekranları, `UygulamaServisleri`, `AramaSiralamaMotoru`, `CalismaPlanlamaMotoru` | Swing ekranlarını servislere bağlar; filtreleme, sıralama ve çalışma sırası önerisini geliştirir. |
| **Merve** | `HashTable`, `Node`, `KimlikIsimTablosu`, `model` paketindeki `*DosyaIslemleri` sınıfları | Anahtar/kimlik ile hızlı erişimi, çakışma çözümünü ve metin dosyası kalıcılığını geliştirir. |

## Mevcut Geliştirme Durumu ve Bireysel Katkılar

### Melike — Plan Modeli, Çift Yönlü Bağlı Liste, Plan Servisi ve Uygulama Başlangıcı

* `CalismaPlani`: `planId`, `kullaniciId`, `dersAdi`, `konu`, `hedefSureDakika`, `planTarihi` (`LocalDate`), `aciklama` alanlarını tutar. Kimlikler `final int`'tir, oluşturulduktan sonra değişmez. Kurucu ve `set` metotları değerleri doğrular (boş metin, `;`/satır sonu, süre 1–480 dk, tarih). `dosyayaFormatla()` planı tek satıra, `dosyadanOlustur()` satırı plana çevirir (bozuk satırda hata fırlatır, çağıran atlar).
* `Dugum<T>`: Jenerik düğüm. `veri`, `onceki`, `sonraki` referanslarını tutar; her model tipiyle çalışır.
* `CiftYonluBagliListe<T>`: Planların tutulduğu ortak ana liste. `bas`, `son`, `boyut` takibi; sona ekleme O(1); düğüm silme (tek, baştaki, sondaki, ortadaki düğüm durumları); ileri ve geri dolaşma; kimliğe göre güncelleme ve silme. Plan nesneleri ayrıca `IkiliAramaAgaci` (AVL, Ahmet) indeksine konur; liste ve ağaç aynı nesneyi gösterir, kopya yoktur, `planAra(id)` O(log n)'dir. Dosya yolu kurucudan verilir; yol verilmeyen listeler (örneğin `kullaniciPlanlariniGetir` sonucu) dosyaya yazmaz. Dosyaya kaydetme/yükleme metotlarını Merve, `planAra` ile AVL indeksinin listeye bağlanmasını Ahmet ekledi (kendi bölümlerine bakınız). Bu metotlarda dosya yolunun kurucudan alınması, UTF-8 ile okuma/yazma, bozuk satırın atlanması ve tekrarlanan plan kimliğinin yüklenmemesi düzeltmelerini ben yaptım.
* `PlanServisi`: Ekranların plan işlemleri için kullandığı servis. `planEkle` aynı kimlikli planı reddeder, listeye ve AVL'ye ekleyip dosyaya kaydeder. `planGuncelle` önce tüm alanları doğrular, hata varsa plana hiç dokunmaz; sonra günceller ve kaydeder (plan kimliği değişmediği için AVL indeksi tutarlı kalır). `planSil` listeden ve AVL'den siler, kaydeder. `kullaniciPlanlariniGetir` aynı plan nesnelerini (kopyalamadan) ayrı bir listede verir.
* `METADS_Plan`: Başlangıç sınıfıdır. `UygulamaServisleri.getir()` ile ortak listeleri ve servisleri kurup `data/` dosyalarını yükler, ardından `GirisEkrani`'nı açar. Konsolda kalmaz. Açılışta dosyaların üzerine yazılmaz.
* Kurallara uyum: Değişiklik akışı doğrulama → liste ve indeks güncelleme → kaydetme → ekran yenileme sırasıyla işler. Veriler dosyaya toplu olarak baştan yazılır. Tarihler bellekte `LocalDate`, dosyada ISO metindir. Plan dosyasındaki bozuk satırda uygulama çökmez.
* Bilinen sınırlar: `planSil(id)` listeyi gezdiği için O(n)'dir. Yeni plan kimliği arayüzde en büyük kimlik + 1 ile üretilir; silinen en büyük kimlik yeniden verilebilir.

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
- **GirisDogrulama, SifreSifirlaEkrani:** Giriş alanlarının kontrolü ve şifre sıfırlama.
- **AnaEkran:** Giriş sonrası açılan ana ekrandır. Çalışma planlarını tabloda listeler. Öğrenci kendi planlarını görür; plan ekler, günceller ve siler (`PlanServisi`). Geçmiş tarihli planlar değiştirilemez ve silinemez, ertelenen görevin kendisi güncellenemez.
  - Ders/konu araması, tarihe ve hedef süreye göre sıralama yapılır (`AramaSiralamaMotoru`).
  - "Durum" sütunu görevleri Tamamlandı, Ertelendi, Yapılmadı veya Bekliyor olarak renklerle gösterir. Durum filtresi ve özet sayılar bulunur. Ertelenen görevin kopyasında kaynak görevin numarası yazar.
  - "Sıradaki Görev" çalışılacak görevi önerir (`CalismaSirasiServisi`, `GorevKuyrugu`).
  - Öğrenci buradan takvimi, öğrenci panelini ve mesajlarını açar.
  - Yönetici tüm öğrencilerin planlarını görür, plan ekleyemez veya silemez. Buradan yönetici panelini ve takvimi açar.
- **TakvimEkrani:** Aylık takvim, güne tıklayınca gün detayı. Yönetici görünümünde plan sahibinin adı da görünür.
- **OgrenciPaneli:** Solda takvim, ortada günün görevleri. Görevler ✔ (tamamlandı), ○ (bekliyor), ✘ (geçmişte yapılmadı), ➜ (ertelendi) işaretleriyle gösterilir. Günlük ilerleme çubuğu `HesaplamaMotoru`'ndan gelen süreyle hesaplanır. Yapılmayan görev yarına ertelenebilir, silinen görev `GeriAlYigini` ile geri alınabilir. Geçmiş günler değiştirilemez.
- **Erteleme:** Yarına açılan kopyada kaynak görevin numarası gösterilir. Ertelenen görev günün yüzdesini düşürür. Kopya silinirse kaynak yeniden bekliyor olur.
- **YoneticiPaneli:** Öğrencileri haftalık başarı yüzdesine göre sıralar (kendi yazdığımız birleştirme sıralaması, O(n log n)). Haftalık tamamlanan, ertelenen ve yapılmayan görev sayılarını gösterir. Tebrik mesajı gönderir ve kullanıcı siler.
- **AramaSiralamaMotoru:** Doğrusal arama O(n), kararlı insertion sort (tarih ve süreye göre).
- **CalismaPlanlamaMotoru:** Planlardan çalışma sırası önerir. Önce tarih, aynı gün içinde uzun plan öne alınır.
- **UygulamaServisleri:** Arayüzün tüm servis ve listelere eriştiği ortak merkez. İlk açılışta eski `kullanicilar.txt` hesaplarını yeni sisteme aktarır.
- **MesajDeposu, GorevDurumDeposu:** Tebrik mesajlarını ve görev durumlarını dosyada tutar.
- Veriler `data/` klasöründeki metin dosyalarında tutulur (planlar, kullanıcılar, çalışma kayıtları, günlük onaylar, mesajlar, görev durumları).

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
├── hash_kayitlari.txt      # Hash Tablosu öğrenci numarası ve isim kayıtları (kullaniciId;KullaniciAdi)
├── kullanicilar.txt        # Sistem kullanıcı kayıtları
├── calisma_planlari.txt    # Çift yönlü bağlı listede tutulan çalışma planları
├── calisma_kayitlari.txt   # Tamamlanan çalışma süresi ve oturum kayıtları
└── gunluk_onaylar.txt      # Günlük onay durumları ve zaman bilgileri
```
## Bilinen Sınırlar
* Yeni plan kimliği arayüzde en büyük kimlik + 1 ile üretildiği için silinen en büyük kimlik yeniden verilebilir.
* `data/calisma_kayitlari.txt` veya `data/gunluk_onaylar.txt` içinde bozuk bir satır varsa uygulama açılışta hata verir; plan, kullanıcı ve karma tablo dosyalarındaki bozuk satırlar atlanır.
* Çalışma kaydı düzeltilince kaldırılan günlük onay, bir sonraki kayıt işlemine kadar dosyaya yazılmayabilir.
* Çalışma kaydı süresine üst sınır konmadığı için çok büyük değerlerde toplam süre taşabilir.
* Veri dosyaları `.txt` uzantılıdır.
* `planSil(id)` bağlı listede düğümü bulmak için listeyi gezdiğinden O(n)'dir.
