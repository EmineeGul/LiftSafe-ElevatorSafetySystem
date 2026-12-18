# PDD-029 – Bakım Yönetimi ve Listeleme Modülü Geliştirmesi

## 1. Görevin amacı

LiftSafe – Asansör Güvenlik ve Bakım Uygunluk Denetim Sistemi projesinin Bakım Yönetimi ve Listeleme modülünü geliştir.

Proje dizini:

C:\YDG\LiftSafe

Bu görev kapsamında:

- React frontend geliştirmesi.
- Spring Boot backend geliştirmesi.
- PostgreSQL veritabanı geliştirmesi.
- Flyway migration.
- REST API entegrasyonu.
- Mevcut modüllerle veri entegrasyonu.
- PDD dokümantasyonu.

gerçekleştirilecektir.

Kullanıcı tarafından sağlanan Stitch tasarım görselini frontend geliştirmesinde doğrudan referans al.

Mevcut tasarımı yeniden yorumlama veya farklı bir tasarım oluşturma.

Geliştirmeye başlamadan önce AGENTS.md dosyasını oku ve bütün kurallarına uy.

## 2. PDD yaklaşımı

Bu görev Prompt-Driven Development yaklaşımı kapsamında gerçekleştirilecektir.

Geliştirmeye başlamadan önce bu promptun tamamını, hiçbir bölümünü çıkarmadan aşağıdaki dosyaya kaydet:

docs/prompts/029-bakim-yonetimi-ve-listeleme-modulu.md

PDD indeksine PDD-029 kaydını ekle.

Bu prompt özgün geliştirme promptu olarak arşivlenmelidir.

Geliştirme tamamlandıktan sonra ilgili geliştirme raporu oluşturulacaktır.

Önemli:

- Stitch tasarım promptunu oluşturma.
- Stitch tasarım promptunu PDD arşivine ekleme.
- Stitch görselini dokümantasyon klasörüne kopyalama.
- docs/designs/ klasörüne müdahale etme.
- Kullanıcının sağladığı görseli yalnızca frontend uygulama referansı olarak kullan.

Stitch promptları ve tasarım görselleri kullanıcı tarafından daha sonra ayrıca arşivlenecektir.

## 3. Mevcut proje durumunun incelenmesi

Mevcut proje mimarisini ve yalnızca bu görevle ilgili kaynak dosyalarını incele.

Teknolojiler:

- Java 17.
- Spring Boot.
- React.
- Vite.
- PostgreSQL.
- Flyway.
- Spring Security.
- JWT.
- JUnit 5.
- Mockito.

Mevcut geliştirilmiş modüller:

- Kimlik doğrulama.
- Şirket yöneticisi paneli.
- Dashboard.
- Asansör Yönetimi.
- Yeni Asansör Ekleme.
- Asansör Detay.
- Asansör Bilgilerini Düzenleme.
- Fotoğraf ve Belge Yönetimi.
- Asansör İşlem Geçmişi.
- Asansör Arşivleme ve Geri Yükleme.

Son tamamlanan PDD kaydı PDD-028'dir.

Son raporlanan Unit Test sonucu:

Tests run: 199

Failures: 0

Errors: 0

Skipped: 0

BUILD SUCCESS

Mevcut 199 Unit Testi koru.

Önceki PDD kayıtlarını değiştirme.

Mevcut V5 migration dosyasının oluşturulduğu ancak gerçek PostgreSQL üzerinde uygulanmasının henüz doğrulanmadığı bilgisine dikkat et.

## 4. Geliştirme kapsamı

Bu aşamada yalnızca Bakım Yönetimi ve Listeleme ekranını ve bu ekranın çalışması için gerekli backend ve veritabanı altyapısını geliştir.

Aşağıdaki ekranları henüz oluşturma:

- Yeni Bakım Planlama.
- Bakım Detay.
- Bakım Gerçekleştirme.
- Bakım Kontrol Listesi.
- Bakım Düzenleme.
- Bakım Takvimi.
- Bakım Raporu Detay.

Bu ekranlar sonraki PDD görevlerinde ayrı ayrı geliştirilecektir.

Henüz geliştirilmemiş işlemler için sahte başarı mesajları, çalışmayan API çağrıları veya tamamlanmış gibi görünen ekranlar oluşturma.

İlgili butonların ve işlem menülerinin tasarımını hazırla ancak henüz desteklenmeyen işlemleri açıklamalı şekilde pasif tut.

## 5. Mevcut frontend tasarımının korunması

Kullanıcının sağladığı Stitch tasarım görselini doğrudan referans al.

Mevcut aşağıdaki bileşenleri değiştirme:

- LiftSafe logosu.
- Sol navigasyon menüsü.
- Menü sıralaması.
- Menü ikonları.
- Üst navigasyon çubuğu.
- Şirket bilgileri.
- Kullanıcı profil alanı.
- Bildirim alanı.
- Kurumsal renk paleti.
- Tipografi.
- Ortak layout yapısı.

Mevcut SirketAdminLayout bileşenini kullan.

Sol navigasyon menüsünde Bakım Yönetimi seçeneğini aktif göster.

Önerilen route:

/bakimlar

Mevcut route yapısına göre uygun adresi belirle.

Masaüstü odaklı ve responsive bir web arayüzü oluştur.

1440 × 900 piksel ekran boyutunu temel al.

Mobil uygulama görünümü veya alt navigasyon menüsü oluşturma.

## 6. Kurumsal renk paleti

Mevcut LiftSafe renk paletini koru:

- Ana koyu lacivert: #08283D
- Ana petrol yeşili: #008C83
- Koyu metin: #0F172A
- İkincil metin: #64748B
- Metalik gri: #94A3B8
- Açık arka plan: #F8FAFC
- Kart arka planı: #FFFFFF
- Kenarlık: #E2E8F0

Mevcut CSS değişkenleri ve ortak stil sınıfları bulunuyorsa bunları tekrar kullan.

Diğer sayfaların tasarımını etkileyecek global CSS değişikliklerinden kaçın.

## 7. Sayfa başlığı

Breadcrumb:

Ana Sayfa / Bakım Yönetimi

Ana başlık:

Bakım Yönetimi

Alt açıklama:

Asansörlerin bakım planlarını, teknik personel görevlerini, tamamlanan bakım kayıtlarını ve geciken bakım işlemlerini tek bir ekrandan yönetin.

Başlığın sağ tarafında:

- Dışa Aktar.
- Takvimi Görüntüle.
- Yeni Bakım Planla.

butonları bulunmalıdır.

Yeni Bakım Planla ana petrol yeşili işlem butonu olmalıdır.

Takvim ve Yeni Bakım Planlama ekranları henüz geliştirilmediği için ilgili butonları tasarımda koru ancak açıklamalı olarak pasif tut.

Dışa Aktar işlemi mevcut ortak dışa aktarma altyapısıyla gerçekleştirilebiliyorsa gerçek bakım verileriyle çalışmasını sağla.

Aksi durumda ayrı bir dışa aktarma altyapısı geliştirmeden sonraki aşamaya bırak.

## 8. Özet istatistik kartları

Stitch tasarımına uygun olarak yan yana altı adet kompakt istatistik kartı oluştur:

1. Toplam Bakım Kaydı.
2. Planlanan Bakımlar.
3. Devam Eden Bakımlar.
4. Tamamlanan Bakımlar.
5. Geciken Bakımlar.
6. İptal Edilen Bakımlar.

Bütün istatistikler gerçek backend verilerinden alınmalıdır.

Tasarım görselindeki 128, 18, 6, 96 ve 4 gibi değerler örnek tasarım verileridir.

Bu değerleri sabit olarak frontend koduna yazma.

Veritabanında kayıt bulunmuyorsa sıfır göster.

İstatistik kartlarına tıklandığında ilgili bakım durumuna göre tablo filtrelenmelidir.

Kartlar mevcut Asansör Yönetimi ekranındaki istatistik kartlarıyla aynı tasarım diline sahip olmalıdır.

Toplam bakım kaydı ile durum bazlı istatistiklerin anlamlarını açıkça tanımla.

Aynı bakım kaydının durum kartlarında yanlışlıkla birden fazla kez sayılmasını engelle.

## 9. Aylık bakım performansı

İstatistik kartlarının altında Stitch tasarımındaki kompakt sütun grafiğini oluştur.

Başlık:

Aylık Bakım Performansı

Son altı takvim ayını göster.

Grafik serileri:

- Planlanan Bakımlar.
- Tamamlanan Bakımlar.
- Geciken Bakımlar.

Mevcut grafik bileşenlerini veya grafik kütüphanesini mümkün olduğunca tekrar kullan.

Gereksiz yeni bağımlılık ekleme.

Grafik verilerini backend üzerinden al.

Veri bulunmayan aylarda sıfır göster.

Planlanan bakım sayısının planlanan tarih üzerinden, tamamlanan bakım sayısının gerçekleşme tarihi üzerinden hesaplanmasını sağla.

Geçmiş aylardaki gecikme verilerinin güvenilir şekilde hesaplanabilmesi için gerekli tarih alanlarını değerlendir.

Geciken bakım serisinin hesaplama yöntemini açıkça tanımla ve dokümante et.

Mevcut durumdan güvenilir şekilde çıkarılamayan geçmiş performans değerlerini uydurma.

Grafik alanını gereksiz şekilde büyütme.

## 10. Yaklaşan bakımlar

Grafiğin sağ tarafında Yaklaşan Bakımlar alanını oluştur.

Bugün dahil olmak üzere önümüzdeki yedi takvim günü içerisinde gerçekleştirilmesi planlanan, henüz başlamamış bakım kayıtlarını göster.

Her kayıt için:

- Asansör kodu.
- Bina adı.
- Planlanan bakım tarihi.
- Sorumlu teknik personel.
- Kalan süre.

bilgileri bulunmalıdır.

Bugün yapılacak bakımları belirgin şekilde göster.

En yakın tarihli bakım üst sırada olmalıdır.

Tamamlanan, iptal edilen ve arşivlenmiş asansörlere ait bakım kayıtlarını yaklaşan bakım listesine dahil etme.

Kayıt bulunmadığında uygun boş durum göster.

Takvimi Görüntüle bağlantısını tasarıma uygun yerleştir ancak henüz geliştirilmemiş takvim ekranına yönlendirme yapma.

## 11. Bakım durumu sekmeleri

Bakım kayıtları tablosunun üzerinde yatay sekme yapısı oluştur:

- Tüm Bakımlar.
- Planlanan.
- Devam Eden.
- Tamamlanan.
- Geciken.
- İptal Edilen.

Varsayılan sekme Tüm Bakımlar olmalıdır.

Aktif sekmeyi petrol yeşili renk ve alt çizgi ile vurgula.

Sekmelerde ilgili gerçek kayıt sayısını göster.

Sekme değiştirildiğinde backend sorgusunu ilgili duruma göre güncelle.

Sayfalama ilk sayfaya dönmelidir.

Sekmeler ile istatistik kartları ve durum filtreleri birbiriyle tutarlı çalışmalıdır.

## 12. Arama ve filtreleme

Arama kutusu placeholder:

Bakım numarası, asansör kodu veya bina adı ile ara...

Arama aşağıdaki alanları kapsamalıdır:

- Bakım numarası.
- Asansör kodu.
- Bina adı.

Arama büyük-küçük harf duyarlılığı açısından mevcut proje standartlarıyla uyumlu olmalıdır.

Filtreler:

- Asansör.
- Bakım Türü.
- Bakım Durumu.
- Sorumlu Personel.
- Öncelik.
- Tarih Aralığı.

Bakım türleri:

- Periyodik Bakım.
- Önleyici Bakım.
- Düzeltici Bakım.
- Arıza Sonrası Bakım.

Öncelikler:

- Düşük.
- Normal.
- Yüksek.
- Kritik.

Tarih aralığı seçenekleri:

- Bugün.
- Bu Hafta.
- Bu Ay.
- Son 30 Gün.
- Özel Tarih Aralığı.

Tarih filtreleri varsayılan olarak planlanan bakım tarihi üzerinden çalışmalıdır.

Özel tarih aralığında başlangıç ve bitiş tarihlerini doğrula.

Aktif filtreleri kullanıcıya göster.

Filtreler tek tek kaldırılabilmelidir.

Filtreleri Temizle işlemi bulunmalıdır.

Asansör ve personel filtreleri gerçek backend kayıtlarından alınmalıdır.

Geçmiş kayıtların filtrelenebilmesi için arşivlenmiş asansörler ve artık aktif olmayan personel gerektiğinde uygun durum etiketiyle filtre seçeneklerinde gösterilebilir.

Arama ve filtreleme işlemlerini backend tarafında gerçekleştir.

Gereksiz API çağrılarını önlemek için arama kutusunda uygun debounce mekanizması kullan.

Eski API yanıtlarının yeni sorgu sonuçlarının üzerine yazmasını engelle.

## 13. Bakım kayıtları tablosu

Tablo başlığı:

Bakım Kayıtları

Başlığın yanında gerçek toplam kayıt sayısını göster.

Tablo sütunları:

- Bakım Numarası.
- Asansör / Bina.
- Bakım Türü.
- Planlanan Tarih.
- Gerçekleşme Tarihi.
- Sorumlu Personel.
- Öncelik.
- Bakım Sonucu.
- Durum.
- İşlemler.

Asansör kodunun altında bina adı göster.

Sorumlu personel alanında mevcut tasarıma uygun profil simgesi veya baş harfleri kullanılabilir.

Henüz tamamlanmamış bakımların gerçekleşme tarihi ve bakım sonucu alanlarında kısa çizgi göster.

Bakım numarasını sonraki Bakım Detay ekranı için uygun şekilde hazırla.

Henüz detay ekranı geliştirilmediği için çalışmayan yönlendirme oluşturma.

Tablonun bütün sütunları erişilebilir olmalıdır.

Özellikle İşlemler sütununun ekran dışında kaybolmasını engelle.

Mevcut tablo ve sayfalama bileşenlerini mümkün olduğunca tekrar kullan.

## 14. Bakım durumları ve durum geçişleri

Veritabanında saklanan temel bakım durumları:

- PLANLANDI
- DEVAM_EDIYOR
- TAMAMLANDI
- IPTAL_EDILDI

GECIKTI durumunu planlanan tarih ve mevcut bakım durumuna göre backend tarafından hesaplanan gösterim durumu olarak modelle.

Temel iş akışı:

PLANLANDI → DEVAM_EDIYOR → TAMAMLANDI

Henüz başlamamış ve planlanan tarihi geçmiş bakım:

GECIKTI

Başlatılmış bir bakımın planlanan tarihi geçerse:

- DEVAM_EDIYOR durumu korunmalıdır.
- Gecikme bilgisi ayrıca gösterilebilmelidir.

Planlanan tarihi bugün olan bakım, gün sona ermeden gecikmiş kabul edilmemelidir.

Tarih hesaplamalarında mevcut Clock ve zaman dilimi altyapısını kullan.

İptal edilmiş veya tamamlanmış bakım kayıtlarını gecikmiş aktif bakım olarak gösterme.

Gecikme durumunu yalnızca frontend üzerinden hesaplama.

Backend listeleme, filtreleme ve istatistik sorguları aynı iş kuralını kullanmalıdır.

Bakım durumu ile asansörün aktif, pasif veya arşivlenmiş kayıt durumu birbirinden bağımsızdır.

Bakım durumu ile asansörün güvenlik ve uygunluk durumu birbirinden bağımsızdır.

## 15. Bakım sonuçları

Bakım sonucu kategorileri:

- SORUN_TESPIT_EDILMEDI
- DUZELTICI_ISLEM_GEREKLI
- KRITIK_BULGU_TESPIT_EDILDI

Frontend tarafında Türkçe karşılıklarını göster.

Henüz tamamlanmamış bakımlarda bakım sonucu oluşturma.

Tamamlanan bakımın gerçekleşme tarihi ve bakım sonucu bulunması gerektiğini veri modeli seviyesinde dikkate al.

Kritik bulguları belirgin şekilde vurgula.

Bakım sonucunun olumlu olması, asansörün otomatik olarak kullanıma uygun olduğu anlamına gelmez.

Bakım tamamlanması sonucunda otomatik güvenlik denetimi veya uygunluk onayı oluşturma.

Henüz geliştirilmemiş güvenlik denetimi modülüne sahte kayıt gönderme.

## 16. Durum ve öncelik rozetleri

Bakım durumu renkleri:

- Planlandı: Mavi.
- Devam Ediyor: Petrol yeşili.
- Tamamlandı: Yeşil.
- Gecikti: Kırmızı.
- İptal Edildi: Gri.

Öncelik renkleri:

- Düşük: Gri veya nötr.
- Normal: Mavi.
- Yüksek: Turuncu.
- Kritik: Kırmızı.

Geciken bakımın planlanan tarihini kırmızı göster.

Tarih altında gecikme süresini göster.

Örnek:

10.12.2026

5 gün gecikti

Bu değerler backend tarafından hesaplanan gerçek bilgilerden alınmalıdır.

Yaklaşan bakım tarihlerini gerektiğinde turuncu renkle vurgula.

## 17. Bakım işlem menüleri

Her tablo satırında üç noktalı işlem menüsü oluştur.

Bakım durumuna göre aşağıdaki seçenekleri göster.

Planlanan bakımlar:

- Detayı Görüntüle.
- Düzenle.
- Personel Ata / Değiştir.
- Bakımı Başlat.
- Yeniden Planla.
- Bakımı İptal Et.

Devam eden bakımlar:

- Detayı Görüntüle.
- Bakım İşlemine Devam Et.
- Kontrol Listesini Görüntüle.

Tamamlanan bakımlar:

- Detayı Görüntüle.
- Bakım Raporunu Görüntüle.
- Bakım Raporunu İndir.

Geciken bakımlar:

- Detayı Görüntüle.
- Yeniden Planla.
- Personel Ata / Değiştir.
- Bakımı Başlat.

İptal edilen bakımlar:

- Detayı Görüntüle.
- İptal Gerekçesini Görüntüle.

Bu aşamada henüz geliştirilmemiş detay, düzenleme, personel atama, başlatma, iptal ve bakım gerçekleştirme işlemlerini tamamlanmış gibi gösterme.

İşlem seçeneklerini sonraki PDD görevlerine uygun şekilde hazırla.

Henüz desteklenmeyen işlemleri açıklamalı olarak pasif tut.

Liste ekranından tek tıklamayla bakım tamamlama işlemi oluşturma.

Tamamlanmış veya iptal edilmiş bakım kayıtlarını silme işlemi oluşturma.

## 18. Kritik bakım uyarıları

Geciken bakım kayıtları bulunuyorsa tablonun üzerinde kompakt bir uyarı alanı göster.

Örnek:

4 asansörün planlanan bakım tarihi geçmiştir.

Uyarı sayısı gerçek backend verilerinden alınmalıdır.

Bakım kaydı sayısı ile farklı asansör sayısını birbirine karıştırma.

Uyarının yanında:

Geciken Bakımları Görüntüle

bağlantısı bulunmalıdır.

Bağlantıya tıklandığında geciken bakım filtresini uygula.

Kritik öncelikli bakım kayıtlarının kolayca fark edilmesini sağla.

Geciken bakım bulunmadığında gereksiz uyarı alanı gösterme.

## 19. Sayfalama ve sıralama

Tablonun altında:

- Toplam kayıt sayısı.
- Görüntülenen kayıt aralığı.
- Sayfa başına kayıt sayısı.
- Önceki sayfa.
- Sonraki sayfa.
- Sayfa numaraları.

bulunmalıdır.

Varsayılan sayfa büyüklüğü 10 olmalıdır.

Sayfa büyüklüğü seçenekleri:

- 10.
- 25.
- 50.

Sıralama yapılabilecek alanlar:

- Bakım numarası.
- Planlanan tarih.
- Öncelik.
- Bakım durumu.

Backend tarafında izin verilen sıralama alanlarını sınırlandır.

Geçersiz sayfalama ve sıralama parametrelerini doğrula.

Bütün bakım kayıtlarını tek seferde frontend tarafına yükleyerek sayfalama yapma.

## 20. Boş durumlar ve hata yönetimi

Aşağıdaki durumları birbirinden ayır:

- Henüz bakım kaydı bulunmaması.
- Arama sonucunda kayıt bulunamaması.
- Filtre sonucunda kayıt bulunamaması.
- Verilerin yükleniyor olması.
- Verilerin yüklenememesi.
- Oturumun sona ermesi.
- Yetkisiz erişim.

Henüz kayıt bulunmadığında:

Henüz bakım kaydı oluşturulmamış.

Arama sonucu bulunmadığında:

Arama kriterlerinize uygun bakım kaydı bulunamadı.

Filtreleri Temizle seçeneği sun.

Yüklenme durumunda mevcut tasarım diline uygun skeleton veya yüklenme göstergesi kullan.

API hatalarını boş veri olarak gizleme.

Veri yüklenemediğinde yeniden deneme seçeneği sun.

Sahte bakım kayıtları veya sabit istatistikler kullanma.

## 21. PostgreSQL veritabanı geliştirmesi

Mevcut Flyway migration dosyalarını, Asansor, Sirket ve Kullanici entity sınıflarını incele.

Mevcut migration dosyalarını değiştirme.

Son migration V5 ise yeni migration V6 olmalıdır.

Gerçek migration sırasını kontrol et.

Önerilen dosya adı:

V6__bakim_yonetimi_tablolari.sql

Bakım kayıtlarının saklanması için mevcut mimariye uygun bir tablo oluştur.

Önerilen tablo adı:

bakimlar

Asgari veri alanları:

- id
- sirket_id
- asansor_id
- bakim_numarasi
- bakim_turu
- bakim_durumu
- oncelik
- planlanan_tarih
- baslama_tarihi
- tamamlanma_tarihi
- sorumlu_personel_id
- bakim_sonucu
- aciklama
- iptal_nedeni
- iptal_tarihi
- olusturan_kullanici_id
- olusturma_tarihi
- guncelleyen_kullanici_id
- guncelleme_tarihi
- version

Alan isimlerini mevcut proje standartlarıyla uyumlu hale getir.

Henüz geliştirilmemiş bakım gerçekleştirme, kontrol listesi ve rapor modülleri için gereksiz tablolar oluşturma.

Gelecekteki modüllerin mevcut bakım kaydıyla ilişkilendirilebilmesini sağla.

Gerekli veritabanı kuralları:

- Primary Key.
- Foreign Key.
- NOT NULL.
- UNIQUE.
- CHECK constraint.
- Uygun indeksler.

Bakım numarası şirket kapsamında benzersiz olmalıdır.

Bakım numarası üretimi sonraki Yeni Bakım Planlama aşamasında gerçekleştirilecektir.

Gelecekte eşzamanlı kayıt oluşturma sırasında çakışmaya neden olacak MAX(id)+1 gibi güvensiz numara üretme yöntemleri kullanma.

Şirket, asansör ve personel ilişkilerinin farklı şirketler arasında kurulmasını önleyecek veri bütünlüğü kurallarını mevcut şemaya uygun şekilde değerlendir.

Tamamlanmış bakım kayıtlarının geçmişini koru.

Kontrolsüz CASCADE DELETE kullanma.

Planlanan tarih, şirket, asansör, bakım durumu, bakım türü ve personel alanları için gerekli sorgu indekslerini değerlendir.

Mevcut veri modelini gereksiz şekilde karmaşıklaştırma.

## 22. Bakım işlem geçmişi altyapısı

Bakım durum değişikliklerinin ve önemli işlemlerin sonraki PDD aşamalarında izlenebilmesi için uygun işlem geçmişi altyapısını hazırla.

Mevcut Asansör İşlem Geçmişi mekanizmasını incele.

Bakım işlemlerinin kendi kayıt kimliği üzerinden izlenmesi gerekiyorsa ayrı ve uygun bir bakım işlem geçmişi tablosu oluştur.

Önerilen tablo:

bakim_islem_gecmisi

Önerilen alanlar:

- id
- bakim_id
- islem_turu
- kullanici_id
- onceki_durum
- yeni_durum
- aciklama
- islem_tarihi

Bu aşamada yalnızca altyapıyı hazırla.

Gerçekleşmemiş bakım işlemleri için sahte geçmiş kayıtları oluşturma.

Başarılı ve başarısız işlemleri birbirine karıştırma.

İşlem geçmişinin silinmesini veya yetkisiz değiştirilmesini engelleyecek mimariyi koru.

## 23. Backend katmanlı mimari

Mevcut Spring Boot katmanlı mimarisini koru.

Önerilen sınıflar:

Entity:

- Bakim.java
- BakimIslemGecmisi.java

Enum:

- BakimTuru.java
- BakimDurumu.java
- BakimOnceligi.java
- BakimSonucu.java

Repository:

- BakimRepository.java
- BakimIslemGecmisiRepository.java
- BakimSorgulari.java

Service:

- BakimServisi.java

Controller:

- BakimController.java

DTO:

- BakimListeSatiri.java
- BakimListeSorgusu.java
- BakimListeYaniti.java
- BakimIstatistikYaniti.java
- BakimPerformansYaniti.java
- YaklasanBakimYaniti.java

Sınıf isimleri öneridir.

Mevcut proje paket yapısına ve isimlendirme standartlarına göre karar ver.

Constructor injection kullan.

Lombok kullanma.

Entity nesnelerini doğrudan API yanıtı olarak döndürme.

Gerekli DTO dönüşümlerini gerçekleştir.

Repository sorgularını şirket kapsamına göre oluştur.

Salt okunur servis işlemlerinde uygun transaction yönetimini kullan.

N+1 sorgu problemlerinden kaçın.

Mevcut exception yönetimi ve HTTP hata sözleşmesini koru.

Önemli iş mantıklarını kısa Türkçe yorumlarla açıkla.

## 24. REST API geliştirmesi

Bu aşamada Bakım Yönetimi ve Listeleme ekranının ihtiyaç duyduğu gerçek REST API endpointlerini oluştur.

Önerilen endpointler:

GET /api/bakimlar

GET /api/bakimlar/istatistikler

GET /api/bakimlar/performans

GET /api/bakimlar/yaklasan

GET /api/bakimlar/filtre-secenekleri

Mevcut API standartlarına göre uygun endpoint isimlerini belirle.

Mevcut asansör ve personel listeleme endpointleri kullanılabiliyorsa gereksiz yeni endpoint oluşturma.

Listeleme endpointi aşağıdaki parametreleri desteklemelidir:

- Arama.
- Asansör kimliği.
- Bakım türü.
- Bakım durumu.
- Personel kimliği.
- Öncelik.
- Başlangıç tarihi.
- Bitiş tarihi.
- Sayfa.
- Sayfa büyüklüğü.
- Sıralama alanı.
- Sıralama yönü.

API yanıtında:

- Bakım kayıtları.
- Toplam kayıt sayısı.
- Toplam sayfa sayısı.
- Mevcut sayfa.
- Sayfa büyüklüğü.

bilgileri bulunmalıdır.

Frontend ile backend arasında tarih ve enum formatlarını tutarlı hale getir.

Yeni bakım oluşturma, güncelleme, başlatma, tamamlama ve iptal endpointlerini bu aşamada gereksiz yere geliştirme.

Bu işlemler ilgili PDD görevlerinde kendi ekranlarıyla birlikte geliştirilecektir.

## 25. Şirket izolasyonu ve yetkilendirme

LiftSafe mevcut multi-tenant şirket izolasyonu kurallarını koru.

Şirket yöneticisi yalnızca kendi şirketine ait bakım kayıtlarını görüntüleyebilmelidir.

Şirket kimliğini frontend tarafından gönderilen parametrelerden güvenilir kabul etme.

Şirket kapsamını kimliği doğrulanmış kullanıcı üzerinden belirle.

Aşağıdaki işlemlerin tamamında şirket kapsamını uygula:

- Bakım listeleme.
- Bakım arama.
- Bakım filtreleme.
- İstatistikler.
- Aylık performans grafiği.
- Yaklaşan bakımlar.
- Asansör filtre seçenekleri.
- Personel filtre seçenekleri.
- Destekleniyorsa dışa aktarma.

Başka şirkete ait bakım, asansör veya personel kimliği kullanılarak veri elde edilmesini engelle.

SIRKET_ADMIN rolünün erişimini mevcut Spring Security kurallarına göre tanımla.

SUPER_ADMIN, DENETCI ve TEKNISYEN rollerine mevcut yetki politikası dışında yeni erişim hakkı verme.

Teknisyenin kendi görevlerini yönetmesine ilişkin yetkilendirme sonraki ilgili geliştirme aşamasında ele alınacaktır.

Frontend tarafındaki buton görünürlüğünü tek başına güvenlik kontrolü olarak kabul etme.

## 26. Asansör arşiv yönetimi entegrasyonu

PDD-027 ve PDD-028 kapsamında geliştirilen arşiv yönetimi özelliklerini dikkate al.

Arşivlenmiş asansörlere ait geçmiş bakım kayıtları korunmalıdır.

Arşivlenmiş asansörlerin geçmiş bakım kayıtları şirket yöneticisi tarafından görüntülenebilmelidir.

Bu kayıtları bakım geçmişinden silme.

Arşivlenmiş asansörlere yeni bakım planlanmasına izin verilmemesi gerektiğini iş kurallarına ekle.

Pasif asansörlere yeni bakım planlanmasına ilişkin kuralı mevcut asansör durum politikasına göre belirle ve dokümante et.

Arşivlenmiş asansörleri aktif operasyonel bakım istatistiklerinden ve yaklaşan bakım listesinden çıkar.

Geçmiş bakım performansı hesaplanırken arşivlenmiş asansörlerin geçmişte tamamlanmış bakımlarını koru.

Arşivlenmiş asansörlere ait geçmiş kayıtları uygun durum etiketiyle göster.

Mevcut arşivleme servisini incele.

Bir asansörün planlanmış veya devam eden bakım kayıtları bulunuyorsa arşivleme işleminin bu kayıtları sessizce geçersiz hale getirmesini engelle.

Güvenli varsayılan olarak açık bakım kayıtları bulunan asansörün arşivlenmesini engelle ve kullanıcıya anlaşılır hata mesajı göster.

Mevcut arşivleme davranışına yapılan bu sınırlı entegrasyon değişikliğini ayrıca raporla.

Bakım kaydı bulunan asansörlerin geçmiş kayıtlarını kontrolsüz şekilde silme.

PDD-027 kapsamında uygulanan kalıcı silme engelini kaldırma.

## 27. Dashboard entegrasyonu

Mevcut şirket yöneticisi Dashboard ekranını incele.

Bakım Yönetimi modülünün gerçek verileriyle beslenebilecek mevcut alanları entegre et.

Özellikle:

- Planlanan bakımlar.
- Yaklaşan bakımlar.
- Geciken bakımlar.
- Tamamlanan bakımlar.
- Mevcut bakım performansı grafikleri.

Dashboard tasarımını değiştirme.

Sadece mevcut bileşenlerin veri kaynaklarını gerektiği ölçüde güncelle.

Henüz geliştirilmemiş güvenlik denetimi ve arıza modülleri için sahte veriler oluşturma.

Asansörün son bakım tarihi veya sonraki bakım tarihini yalnızca bakım listesi görüntülendi diye değiştirme.

Bu alanların güncellenmesi gerçek bakım tamamlama ve bakım planlama işlemlerinin geliştirildiği sonraki PDD aşamalarında gerçekleştirilecektir.

## 28. Frontend katmanlı mimari

Mevcut React klasör yapısını koru.

Önerilen bileşenler:

- BakimYonetimiSayfasi.jsx
- BakimIstatistikleri.jsx
- BakimPerformansGrafigi.jsx
- YaklasanBakimlar.jsx
- BakimDurumuSekmeleri.jsx
- BakimFiltreleri.jsx
- BakimTablosu.jsx
- BakimDurumuRozeti.jsx
- BakimOncelikRozeti.jsx
- BakimIslemMenusu.jsx
- BakimGecikmeUyarisi.jsx

Önerilen hook:

- useBakimListeleme.js

Önerilen API servis dosyası:

- BakimServisi.js

Önerilen stil dosyası:

- bakim-yonetimi.css

Mevcut ortak bileşenleri tekrar kullan.

Bütün ekranı tek bir büyük React bileşenine yazma.

State, props, useEffect, API çağrıları, filtreleme ve sayfalama mantığını düzenli şekilde ayır.

Önemli React ve JavaScript işlemlerine kısa Türkçe açıklamalar ekle.

Gereksiz bağımlılık ekleme.

Selenium testleri için anlamlı data-testid değerleri kullan.

Örnek:

- bakim-yonetimi-sayfasi
- bakim-arama-input
- bakim-durum-filtresi
- bakim-turu-filtresi
- bakim-personel-filtresi
- bakim-oncelik-filtresi
- bakim-tarih-filtresi
- bakim-tablosu
- bakim-yeni-planla-button
- bakim-geciken-sekmesi
- bakim-filtre-temizle
- bakim-sayfalama

Mevcut data-testid standartlarına uy.

## 29. Gerçek veri ve örnek veri politikası

Stitch tasarımındaki bakım kayıtları, bina isimleri, personel isimleri ve istatistikler yalnızca tasarım amaçlı örnek verilerdir.

Bu verileri production veritabanına ekleme.

Frontend içerisinde sabit bakım kayıtları oluşturma.

Gerçek veritabanı boşsa ekran boş durum göstermelidir.

Gerekli teknik doğrulamalar için yalnızca izole ve yapay test kayıtları kullan.

Kullanıcının mevcut gerçek asansör kayıtlarına sahte bakım geçmişi ekleme.

Geçici test verilerinin kalıcı production verisi haline gelmesini engelle.

## 30. Doğrulama ve mevcut testlerin korunması

Bu aşamada yeni kapsamlı Unit Test geliştirmesi yapma.

Yeni bakım modülünün Unit Testleri PDD-030 kapsamında ayrı olarak gerçekleştirilecektir.

Mevcut 199 Unit Testi koru.

Backend dizininde:

mvn.cmd test

komutuyla regresyon kontrolü gerçekleştir.

Backend build işlemini doğrula.

Frontend build işlemini doğrula:

npm.cmd run build

Mevcut testlerin başarısız olması durumunda nedeni incele.

Testleri silme, devre dışı bırakma veya assertion kaldırma.

Mevcut iş kurallarını yalnızca testleri geçirmek amacıyla değiştirme.

Arşiv yönetimiyle yapılan entegrasyon nedeniyle mevcut testlerde gerekli fixture veya mock uyarlaması gerekiyorsa kapsamı minimum tut ve raporla.

Mümkün olan güvenli manuel doğrulamalar:

- Bakım Yönetimi sayfasının açılması.
- Mevcut layout yapısının korunması.
- Stitch tasarımına görsel uyum.
- Boş bakım tablosunun doğru görüntülenmesi.
- Gerçek API bağlantısı.
- Arama ve filtreleme.
- Sayfalama.
- Sıralama.
- İstatistik kartları.
- Grafik alanı.
- Yaklaşan bakımlar.
- Şirket izolasyonu.
- Arşivlenmiş asansörlere ait geçmiş kayıtların korunması.
- Açık bakım kaydı bulunan asansörün arşivlenmesinin engellenmesi.
- Hata ve yüklenme durumları.

Mevcut V5 migration ve yeni migration dosyasının gerçek PostgreSQL üzerinde uygulanabilirliğini yalnızca güvenli ve yetkili bir doğrulama ortamı mevcutsa kontrol et.

Kullanıcının gerçek veritabanında izinsiz veri değişikliği veya yıkıcı migration işlemi gerçekleştirme.

Gerçek PostgreSQL doğrulaması yapılamadıysa bunu açıkça raporla.

Tarayıcı kontrolü gerçekleştirilemediyse yapılmış gibi gösterme.

Unit Test başarısını gerçek veritabanı, HTTP yetkilendirmesi veya Selenium doğrulaması olarak raporlama.

## 31. PDD geliştirme raporu

Geliştirme tamamlandığında aşağıdaki dosyayı oluştur:

docs/reports/029-bakim-yonetimi-ve-listeleme-modulu-raporu.md

Raporda aşağıdaki bilgiler bulunmalıdır:

- PDD numarası.
- Geliştirme amacı.
- Oluşturulan frontend dosyaları.
- Oluşturulan backend dosyaları.
- Değiştirilen dosyalar.
- Yeni veritabanı tabloları.
- Yeni migration bilgileri.
- Yeni API endpointleri.
- Gerçekleştirilen iş kuralları.
- Bakım durumu hesaplama yöntemi.
- İstatistik hesaplama yöntemi.
- Şirket izolasyonu.
- Asansör arşiv yönetimi entegrasyonu.
- Dashboard entegrasyonu.
- Gerçek Maven test sonuçları.
- Backend build sonucu.
- Frontend build sonucu.
- Gerçekleştirilen manuel kontroller.
- Doğrulanamayan işlemler.
- Bilinen eksiklikler.
- Sonraki PDD aşamalarına bırakılan işlemler.

Gerçekleşmemiş geliştirmeleri tamamlanmış gibi raporlama.

## 32. Mevcut teknik dokümantasyonun güncellenmesi

PDD-001 ile PDD-028 arasındaki geçmiş prompt ve rapor kayıtlarını koru.

Aşağıdaki mevcut dokümantasyon bölümlerini gerekli ölçüde güncelle:

docs/README.md

docs/prompts/README.md

docs/reports/README.md

docs/architecture/

docs/requirements/

docs/database/

docs/modules/

docs/testing/

Bakım Yönetimi modülü için aşağıdaki dosyayı oluştur:

docs/modules/bakim-yonetimi/README.md

Yeni modül dokümantasyonunda:

- Modülün amacı.
- Mevcut özellikleri.
- Frontend bileşenleri.
- Backend sınıfları.
- API endpointleri.
- Veritabanı ilişkileri.
- Yetkilendirme.
- İş kuralları.
- İlgili PDD kayıtları.
- Henüz geliştirilmemiş özellikler.
- Test ihtiyaçları.

bulunmalıdır.

Mevcut gereksinim numaralarını koru.

Yeni gereksinimlere benzersiz numaralar ver:

- FR
- NFR
- BR
- DR

İlgili gereksinimleri PDD-029 ile ilişkilendir.

ER diyagramını yeni tablolar ve ilişkilerle güncelle.

Veri sözlüğünü gerçek migration dosyasına göre güncelle.

Flyway migration geçmişini güncelle.

Gereksinim izlenebilirlik matrisini güncelle.

Yeni bakım Unit Testlerini henüz yazılmadığı için tamamlanmış gösterme.

Mevcut 199 testin sonuçlarını gerçek çalıştırma çıktısına göre güncelle.

Stitch tasarım promptlarını ve görsellerini arşivleme.

## 33. Zorunlu çalışma kuralları

AGENTS.md dosyasındaki bütün kurallara uy.

Backend portu:

8085

Frontend portu:

5175

Portları değiştirme.

Backend veya frontend sunucusu başlatılması gerekiyorsa yalnızca gerekli doğrulama süresince çalıştır.

Başlattığın süreçlerin PID bilgilerini takip et.

İşlem başarılı veya başarısız olsa bile kendi başlattığın bütün süreçleri kapat.

Kullanıcıya, Jenkins'e, PostgreSQL'e veya başka projelere ait süreçleri kapatma.

İşlem sonunda 8085 ve 5175 portlarının durumunu kontrol et.

Git ve GitHub işlemleri kesinlikle yasaktır.

- Git add yapma.
- Git commit yapma.
- Git push yapma.
- Git pull yapma.
- Git fetch yapma.
- GitHub API kullanma.
- GitHub CLI kullanma.
- Branch oluşturma veya değiştirme.
- Git yapılandırmasına müdahale etme.
- Pull request oluşturma.

Bütün değişiklikleri yerel bilgisayarda bırak.

GitHub işlemlerini kullanıcı kendisi gerçekleştirecektir.

Jenkinsfile dosyasını değiştirme.

Jenkins job yapılandırmasına müdahale etme.

Mevcut AGENTS.md kurallarını değiştirme veya kaldırma.

Minimum token tüketimiyle yalnızca gerekli kaynak dosyalarına odaklan.

Görev kapsamı dışındaki modüllerin geliştirmesine başlama.

## 34. Sonuç raporu

Görev tamamlandığında kısa ve doğrulanabilir bir sonuç raporu ver.

Raporda:

- PDD-029 durumu.
- Frontend geliştirme sonucu.
- Backend geliştirme sonucu.
- Yeni migration dosyası.
- Oluşturulan tablolar.
- Oluşturulan API endpointleri.
- Mevcut Unit Test sonuçları.
- Backend build sonucu.
- Frontend build sonucu.
- Gerçek PostgreSQL doğrulama durumu.
- Tarayıcı doğrulama durumu.
- Asansör arşiv entegrasyonu.
- Güncellenen PDD dokümantasyonu.
- Bilinen eksiklikler.
- 8085 ve 5175 portlarının durumu.
- Git ve GitHub işlemi yapılmadığı bilgisi.

bulunmalıdır.

PDD-029 özgün prompt dosyasının ve geliştirme raporunun bağlantılarını ver.

Görev tamamlandıktan sonra dur.

Yeni Unit Test geliştirmesine veya Yeni Bakım Planlama ekranına kendiliğinden başlama.