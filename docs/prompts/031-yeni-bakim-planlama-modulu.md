# PDD-031 – Yeni Bakım Planlama Modülü Geliştirmesi

## 1. Görevin amacı

LiftSafe – Asansör Güvenlik ve Bakım Uygunluk Denetim Sistemi projesinin Yeni Bakım Planlama modülünü geliştir.

Proje dizini:

C:\YDG\LiftSafe

Bu görev kapsamında:

- React frontend.
- Spring Boot backend.
- PostgreSQL veritabanı.
- Flyway migration.
- REST API entegrasyonu.
- Bakım Yönetimi entegrasyonu.
- Dashboard entegrasyonu.
- Asansör Yönetimi entegrasyonu.
- PDD dokümantasyonu.

geliştirmelerini gerçekleştir.

Kullanıcının sağladığı Stitch tasarım görselini doğrudan referans al.

Geliştirmeye başlamadan önce AGENTS.md dosyasını oku ve bütün kurallarına uy.

## 2. PDD yaklaşımı

Geliştirmeye başlamadan önce bu promptun tamamını, hiçbir bölümünü çıkarmadan özgün haliyle aşağıdaki dosyaya kaydet:

docs/prompts/031-yeni-bakim-planlama-modulu.md

PDD indeksine PDD-031 kaydını ekle.

Geliştirme sonunda ilgili geliştirme raporunu oluştur.

Önemli kurallar:

- Stitch tasarım promptunu oluşturma veya arşivleme.
- Stitch görselini dokümantasyon klasörüne kopyalama.
- docs/designs/ klasörüne müdahale etme.
- Kullanıcının verdiği görseli yalnızca frontend geliştirme referansı olarak kullan.
- Önceki PDD promptlarını ve raporlarını değiştirme.

Stitch tasarım belgeleri kullanıcı tarafından daha sonra ayrıca arşivlenecektir.

## 3. Mevcut proje durumunun incelenmesi

Öncelikle ilgili kaynak dosyalarını ve aşağıdaki belgeleri incele:

- PDD-029 geliştirme promptu ve raporu.
- PDD-030 test promptu ve raporu.
- Bakım Yönetimi modül dokümantasyonu.
- Asansör Yönetimi modül dokümantasyonu.
- Mevcut veritabanı migration dosyaları.
- Mevcut güvenlik ve şirket izolasyonu altyapısı.

Mevcut teknolojiler:

- Java 17.
- Spring Boot.
- React.
- Vite.
- PostgreSQL 17.9.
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
- Asansör Ekleme.
- Asansör Detay.
- Asansör Düzenleme.
- Asansör Fotoğraf ve Belge Yönetimi.
- Asansör İşlem Geçmişi.
- Asansör Arşivleme ve Geri Yükleme.
- Bakım Yönetimi ve Listeleme.

Son tamamlanan PDD kaydı PDD-030'dur.

Son doğrulanan test sonuçları:

- Tests run: 217
- Failures: 0
- Errors: 0
- Skipped: 0
- BUILD SUCCESS

Mevcut 217 test çalıştırmasını koru.

PDD-030 raporunda tespit edilen, şirket nesnesi mevcutken şirket kimliğinin null olması durumundaki NullPointerException riskini incele.

Risk gerçek production kodunda mevcutsa ortak yetkilendirme kontrolünde minimum kapsamlı düzeltme yap ve yetkisiz isteğin 403 ile reddedilmesini sağla.

Bu düzeltmeyi ayrıca raporla. İlgili regresyon testini PDD-032 test aşamasına eklenmek üzere kaydet.

## 4. Geliştirme kapsamı

Bu aşamada yalnızca Yeni Bakım Planlama ekranını ve bu ekranın tamamen çalışması için gerekli altyapıyı geliştir.

Aşağıdaki ekranları henüz oluşturma:

- Bakım Detay.
- Bakım Düzenleme.
- Bakım Gerçekleştirme.
- Bakım Kontrol Listesi Doldurma.
- Bakım Tamamlama.
- Bakım Raporu.
- Bakım Takvimi.
- Kontrol Listesi Şablon Yönetimi.
- Arıza Yönetimi.
- Güvenlik Denetimleri.
- Kullanıcı Yönetimi.

Henüz geliştirilmemiş modüller için sahte veriler veya çalışmayan API endpointleri oluşturma.

Yeni Bakım Planlama ekranının ihtiyaç duyduğu ortak veri erişim altyapısını gerekli olduğu ölçüde geliştir.

## 5. Frontend tasarımı

Kullanıcının sağladığı Stitch görseline mümkün olduğunca sadık kal.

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

Sol navigasyon menüsünde Bakım Yönetimi aktif kalmalıdır.

Önerilen route:

/bakimlar/yeni

Mevcut route standartlarına göre uygun adresi belirle.

Bakım Yönetimi ekranında daha önce pasif bırakılan Yeni Bakım Planla butonunu aktif hale getir ve yeni ekrana bağla.

Masaüstü odaklı responsive web tasarımı oluştur.

Temel ekran boyutu 1440 × 900 piksel olmalıdır.

Mobil uygulama görünümü oluşturma.

## 6. Kurumsal renk paleti

Mevcut LiftSafe renklerini koru:

- Ana koyu lacivert: #08283D
- Ana petrol yeşili: #008C83
- Koyu metin: #0F172A
- İkincil metin: #64748B
- Metalik gri: #94A3B8
- Açık arka plan: #F8FAFC
- Kart arka planı: #FFFFFF
- Kenarlık: #E2E8F0
- Hata: #DC2626
- Uyarı: #D97706
- Başarı: #059669

Mevcut CSS değişkenlerini ve ortak bileşenleri tekrar kullan.

Diğer ekranları etkileyecek global CSS değişiklikleri yapma.

## 7. Sayfa başlığı ve yerleşimi

Breadcrumb:

Ana Sayfa / Bakım Yönetimi / Yeni Bakım Planla

Ana başlık:

Yeni Bakım Planla

Alt açıklama:

Asansör seçimi yaparak bakım kapsamını, planlanan tarih ve saati, sorumlu teknik personeli ve bakım gereksinimlerini belirleyin.

Başlığın sağ tarafında Bakım Listesine Dön butonu bulunmalıdır.

Ana içerik alanını yaklaşık yüzde 70 ve yüzde 30 oranında iki sütuna ayır.

Sol sütun:

- Bakım Yapılacak Asansör.
- Bakım Genel Bilgileri.
- Bakım Tarihi ve Saat Planlaması.
- Teknik Personel Atama.
- Bakım Kapsamı ve Kontrol Listesi.
- Özel Bakım Talimatları.
- Ek Belgeler ve Fotoğraflar.

Sağ sütun:

- Asansör Özeti.
- Personel Müsaitliği.
- Bakım Planı Özeti.
- Planlama Kontrolleri.

Bütün planlama işlemleri tek sayfadan gerçekleştirilmelidir.

Çok aşamalı wizard oluşturma.

## 8. Asansör seçimi

Arama yapılabilen gelişmiş bir asansör seçim alanı oluştur.

Arama aşağıdaki bilgileri kapsamalıdır:

- Asansör kodu.
- Asansör adı.
- Bina adı.
- Marka.
- Model.

Seçim listesinde:

- Asansör kodu.
- Asansör adı.
- Bina adı.
- Marka ve model.
- İl ve ilçe.
- Güncel bakım durumu.

gösterilmelidir.

Verileri gerçek backend üzerinden al.

Mevcut asansör listeleme API altyapısını mümkün olduğunca tekrar kullan.

Şirket yöneticisi yalnızca kendi şirketine ait asansörleri seçebilmelidir.

Arşivlenmiş asansörlere yeni bakım planlanmasını kesinlikle engelle.

Pasif asansörler için PDD-029 kapsamında belirlenen mevcut iş kurallarını uygula.

Kullanıma uygun olmayan aktif asansörlerin düzeltici bakım amacıyla seçilmesini engelleme.

Seçilen asansörün bilgilerini hem seçim alanında hem sağ sütundaki Asansör Özeti kartında göster.

Asansör seçimi değiştiğinde önceki asansöre bağlı seçimleri ve çakışma kontrollerini yeniden değerlendir.

Tasarım görselindeki örnek asansörleri gerçek veri olarak kullanma.

## 9. Bakım genel bilgileri

Aşağıdaki form alanlarını oluştur:

- Bakım Numarası.
- Bakım Başlığı.
- Bakım Türü.
- Öncelik Seviyesi.
- İlişkili Arıza Kaydı.
- İlişkili Güvenlik Bulgusu.

Bakım numarası backend tarafından otomatik oluşturulmalıdır.

Örnek format:

BKM-0129

Bakım numarası şirket kapsamında benzersiz olmalıdır.

Eşzamanlı kayıt oluşturma işlemlerinde güvenli bir numara üretim mekanizması kullan.

MAX(id)+1 veya kayıt sayısı + 1 gibi çakışmaya açık yöntemler kullanma.

Kayıt oluşturulmadan önce kesinleşmemiş bakım numarasını kesin numara olarak gösterme.

Gerekirse formda "Kayıt sırasında oluşturulacak" ifadesini kullan.

Bakım başlığı zorunlu olmalıdır.

Makul uzunluk sınırı belirle ve frontend/backend/veritabanı arasında tutarlı uygula.

Bakım türleri:

- Periyodik Bakım.
- Önleyici Bakım.
- Düzeltici Bakım.
- Arıza Sonrası Bakım.

Mevcut BakimTuru enum yapısını tekrar kullan.

Öncelik seçenekleri:

- Düşük.
- Normal.
- Yüksek.
- Kritik.

Varsayılan öncelik Normal olmalıdır.

Arıza Yönetimi ve Güvenlik Denetimleri henüz geliştirilmediği için ilişkili arıza ve güvenlik bulgusu alanlarını tasarımda koru ancak açıklamalı olarak pasif tut.

Sahte arıza veya güvenlik bulgusu kayıtları oluşturma.

Henüz mevcut olmayan tablolara foreign key oluşturma.

## 10. Tarih ve saat planlaması

Aşağıdaki alanları oluştur:

- Planlanan Bakım Tarihi.
- Planlanan Başlangıç Saati.
- Tahmini Bitiş Saati.
- Tahmini Bakım Süresi.

Başlangıç ve bitiş saatlerinden tahmini bakım süresini otomatik hesapla.

İş kuralları:

- Geçmiş tarihe bakım planlanamaz.
- Bugün için geçmiş başlangıç saatine bakım planlanamaz.
- Bitiş saati başlangıç saatinden sonra olmalıdır.
- Sıfır veya negatif süreli bakım oluşturulamaz.
- Bu aşamada aynı takvim günü içerisinde başlayıp biten bakım planları desteklenmelidir.
- Süre backend tarafından yeniden hesaplanmalıdır.
- Frontend tarafından gönderilen hesaplanmış süreye güvenilmemelidir.

Mevcut Clock ve zaman dilimi altyapısını kullan.

Tarih ve saat hesaplamalarında frontend ve backend arasında tutarlılık sağla.

Takvim ekranı henüz geliştirilmediğinden Takvimi Görüntüle bağlantısını açıklamalı şekilde pasif tut.

## 11. Teknik personel atama

Arama yapılabilen teknik personel seçim alanı oluştur.

Personel kartlarında mevcut gerçek verilerden elde edilebilen aşağıdaki bilgiler gösterilmelidir:

- Profil fotoğrafı veya baş harfleri.
- Ad ve soyad.
- Teknik uzmanlık alanı.
- Mevcut açık görev sayısı.
- Seçilen tarih ve saatteki müsaitlik durumu.

Yalnızca:

- İlgili şirkete bağlı.
- Aktif.
- Teknik görev almaya yetkili.
- Mevcut rol kurallarına uygun.

personeller listelenmelidir.

Mevcut Kullanici entity ve rol altyapısını tekrar kullan.

Bir bakım planına bir sorumlu teknik personel atanabilmelidir.

Uzmanlık bilgisi mevcut veri modelinde bulunmuyorsa uydurma uzmanlık bilgisi gösterme.

Kullanıcı Yönetimi modülü henüz geliştirilmediği için bu görev kapsamında yeni kullanıcı oluşturma ekranı geliştirme.

Gerçek teknik personel bulunmuyorsa anlaşılır boş durum göster.

Sahte teknisyen veya kullanıcı hesabı oluşturma.

Personel ataması backend tarafından yeniden doğrulanmalıdır.

## 12. Asansör ve personel zaman çakışmaları

Bu bölüm kritik önceliklidir.

Aynı asansöre veya aynı teknik personele çakışan zaman aralıklarında birden fazla açık bakım görevi atanmasını engelle.

Zaman çakışması kuralı:

Mevcut başlangıç < Yeni bitiş

VE

Mevcut bitiş > Yeni başlangıç

Bitişik zaman aralıkları çakışma kabul edilmemelidir.

Örneğin:

- Mevcut bakım: 09.00–11.00
- Yeni bakım: 10.00–12.00
- Sonuç: Çakışma var.

- Mevcut bakım: 09.00–11.00
- Yeni bakım: 11.00–13.00
- Sonuç: Çakışma yok.

Aşağıdaki açık bakım durumlarını dikkate al:

- PLANLANDI
- DEVAM_EDIYOR

GECIKTI durumunun mevcut sistemde hesaplanan bir gösterim durumu olduğunu unutma.

Tamamlanan ve iptal edilen bakım kayıtları yeni planlama çakışması oluşturmamalıdır.

Çakışma kontrollerini hem asansör hem personel için ayrı ayrı gerçekleştir.

Frontend tarafında tarih, saat, asansör veya personel değiştiğinde müsaitlik kontrolünü güncelle.

Eski API yanıtlarının güncel seçimlerin üzerine yazmasını engelle.

Çakışma bulunduğunda anlaşılır hata mesajı göster.

Alternatif saat veya personel seçilebileceğini belirt.

Frontend müsaitlik kontrolünü tek başına yeterli kabul etme.

Bakım kaydedilirken transaction içerisinde çakışma kontrolünü yeniden gerçekleştir.

Eşzamanlı iki isteğin aynı zaman aralığında çakışan bakım kaydı oluşturmasını engelleyecek güvenilir bir PostgreSQL ve transaction stratejisi kullan.

Gerekirse ilgili asansör ve personel kayıtlarında tutarlı kilit sırası veya uygun veritabanı kısıtları kullan.

Arşivleme ve bakım planlama işlemleri arasında oluşabilecek eşzamanlılık yarışını da değerlendir.

Gerçek eşzamanlılık doğrulaması yapılmadıysa garanti edilmiş gibi raporlama.

## 13. Bakım kapsamı ve kontrol listesi

Seçilen bakım türüne uygun kontrol listesi şablonlarının seçilebildiği bir alan oluştur.

Önerilen başlangıç şablonları:

- Standart Periyodik Bakım.
- Elektrikli Asansör Bakımı.
- Hidrolik Asansör Bakımı.
- Düzeltici Bakım.
- Arıza Sonrası Teknik Kontrol.

Önerilen kategori yapısı:

- Kabin ve Kapı Sistemleri.
- Elektrik ve Kontrol Sistemleri.
- Mekanik Bileşenler.
- Tahrik ve Fren Sistemleri.
- Kuyu ve Makine Dairesi.
- Acil Durum Sistemleri.
- Genel Teknik Kontroller.

Seçilen şablonun kategorilerini açılıp kapanabilir yapıda göster.

Kategori bazında madde sayısını ve toplam madde sayısını göster.

Kontrol listesi şablonları gerçek backend ve veritabanı üzerinden yönetilmelidir.

Gerekli başlangıç şablonlarını Flyway üzerinden sürümlü, açıkça tanımlanmış örnek uygulama şablonları olarak oluşturabilirsin.

Bu şablonları resmi, mevzuata uygunluğu doğrulanmış veya eksiksiz teknik bakım standartları olarak sunma.

Gerçek saha kullanımından önce yetkili teknik uzman tarafından doğrulanması gerektiğini dokümante et.

Bakım türü ve asansör türüyle uyumsuz şablon seçimini backend tarafında engelle.

Şablon değişikliklerinin geçmiş bakım planlarını değiştirmesini önlemek için seçilen şablonun sürümünü veya ilgili kontrol maddelerinin planlama anındaki kopyasını bakım kaydıyla ilişkilendir.

Bu aşamada kontrol maddelerine sonuç girilmemelidir.

Kontrol maddelerini tamamlandı, uygun veya uygunsuz olarak işaretleme.

Kontrol Listesi Doldurma ekranını geliştirme.

Kontrol Listesi Şablon Yönetimi ekranını geliştirme.

## 14. Özel bakım talimatları

İsteğe bağlı çok satırlı metin alanı oluştur.

Placeholder:

Teknik personelin bakım sırasında özellikle dikkat etmesi gereken hususları ve özel görev talimatlarını yazınız...

Maksimum 1000 karakter.

Karakter sayacı göster.

Uzunluk sınırını backend tarafında da doğrula.

Girilen talimatları güvenli şekilde sakla ve göster.

## 15. Ek belgeler ve fotoğraflar

Sürükle ve bırak destekli dosya yükleme alanı oluştur.

Desteklenen dosya formatları:

- PDF.
- JPG.
- JPEG.
- PNG.

Dosya başına maksimum 10 MB.

Güvenli bir toplam dosya boyutu ve dosya adedi sınırı belirle. Mevcut dosya yönetimi standartlarıyla uyumlu olmasını sağla ve dokümante et.

Belge kategorileri:

- Önceki Bakım Raporu.
- Teknik Talimat.
- Arıza Fotoğrafı.
- Güvenlik Bulgusu Belgesi.
- Diğer.

Her dosya için:

- Dosya adı.
- Belge kategorisi.
- Dosya boyutu.
- Ön izleme.
- Kaldırma.

işlemleri bulunmalıdır.

Mevcut Asansör Fotoğraf ve Belge Yönetimi altyapısını incele.

Uygun ortak dosya doğrulama ve güvenlik bileşenlerini tekrar kullan.

Mevcut PostgreSQL bytea saklama yaklaşımıyla uyumlu bir çözüm geliştir.

Gereksiz ikinci bir dosya saklama mimarisi oluşturma.

Backend tarafında:

- Dosya boyutu.
- Dosya adedi.
- Toplam yükleme boyutu.
- Dosya uzantısı.
- MIME türü.
- Dosya imzası.
- Güvenli dosya adı.
- Şirket izolasyonu.

kontrollerini gerçekleştir.

Yalnızca frontend doğrulamasına güvenme.

Dosyaları bakım planı başarıyla kaydedilmeden bağımsız ve sahipsiz kayıtlar olarak saklama.

Bakım kaydı ve ek belgelerin kaydedilmesinde veri bütünlüğünü koru.

Dosya kaydı başarısız olduğunda yarım kalmış bakım planı oluşmasını engelle.

Ön izleme için kullanılan geçici Object URL kaynaklarını temizle.

Eklenen belgeler bakım öncesi referans belgesi olarak sınıflandırılmalıdır.

Henüz gerçekleştirilmemiş bakımın tamamlanma kanıtı olarak gösterilmemelidir.

## 16. Asansör özeti kartı

Sağ sütunda seçilen asansöre ait gerçek bilgileri göster:

- Asansör fotoğrafı.
- Asansör kodu.
- Asansör adı.
- Bina adı.
- Marka ve model.
- İl ve ilçe.
- Asansör türü.
- Kapasite.
- Son bakım tarihi.
- Sonraki planlanan bakım tarihi.
- Güncel bakım durumu.
- Son kullanım uygunluğu değerlendirmesi.

Asansör Detayını Görüntüle bağlantısı mevcut gerçek Asansör Detay ekranına yönlendirilmelidir.

Kaydedilmemiş form bilgileri varsa sayfadan ayrılmadan önce kullanıcı onayı al.

Asansör seçilmediğinde uygun boş durum göster.

## 17. Personel müsaitliği kartı

Sağ sütunda aşağıdaki bilgileri göster:

- Seçilen teknik personel.
- Planlanan bakım tarihi.
- Gün içerisindeki mevcut görevler.
- Seçilen bakım saat aralığı.
- Müsaitlik sonucu.

Stitch tasarımındaki kompakt günlük zaman çizelgesini oluştur.

09.00–18.00 aralığını temel al.

Seçilen görev bu saatler dışında bulunuyorsa zaman çizelgesini gerektiği ölçüde genişlet.

09.00–18.00 aralığını doğrulanmış personel çalışma saati olarak kabul etme.

Mevcut görevleri gri veya mavi, yeni bakım aralığını petrol yeşili, çakışan zaman aralıklarını kırmızı göster.

Personelin müsaitlik durumunu gerçek bakım planlarından hesapla.

Personelin izin, rapor veya vardiya bilgileri henüz sistemde bulunmuyorsa bunları uydurma.

Müsaitlik sonucunun yalnızca mevcut bakım görevi çakışmalarını ifade ettiğini açıkça belirt.

## 18. Bakım planı özeti

Form bilgileri değiştikçe güncellenen bir özet kartı oluştur.

Gösterilecek bilgiler:

- Bakım numarası.
- Asansör kodu.
- Bina adı.
- Bakım başlığı.
- Bakım türü.
- Öncelik.
- Planlanan tarih.
- Başlangıç saati.
- Bitiş saati.
- Tahmini süre.
- Sorumlu personel.
- Kontrol listesi.
- Ek belge sayısı.
- Başlangıç durumu.

Başlangıç durumu:

Planlandı

Bu durum kullanıcı tarafından değiştirilememelidir.

Henüz girilmemiş bilgiler için kısa çizgi göster.

Form özeti için gereksiz API çağrıları yapma.

## 19. Planlama kontrolleri kartı

Aşağıdaki doğrulama maddelerini göster:

- Asansör seçildi.
- Bakım başlığı girildi.
- Bakım türü belirlendi.
- Geçerli tarih ve saat seçildi.
- Teknik personel atandı.
- Personel zaman çakışması bulunmuyor.
- Asansör bakım planı çakışması bulunmuyor.
- Bakım kontrol listesi seçildi.
- Eklenen dosyalar geçerli.

Başarılı kontrolleri yeşil, eksik kontrolleri gri, hatalı kontrolleri kırmızı göster.

Henüz backend tarafından kontrol edilmemiş müsaitlik bilgilerini başarılı olarak gösterme.

Kontrol devam ediyorsa uygun bekleme durumu göster.

Bu kart yalnızca bakım planlama doğrulamalarını temsil etmelidir.

Asansörün güvenli veya kullanıma uygun olduğu anlamına gelmemelidir.

## 20. Form doğrulama

Zorunlu alanlar:

- Asansör.
- Bakım başlığı.
- Bakım türü.
- Öncelik.
- Planlanan tarih.
- Başlangıç saati.
- Tahmini bitiş saati.
- Sorumlu teknik personel.
- Bakım kontrol listesi.

Frontend ve backend doğrulama kurallarını tutarlı hale getir.

Hata mesajlarını Türkçe ve ilgili form alanının altında göster.

Geçersiz formun gönderilmesini engelle.

Backend tarafında Bean Validation ve gerekli özel iş kuralı doğrulamalarını kullan.

Frontend tarafından gönderilen aşağıdaki değerleri güvenilir kabul etme:

- Şirket kimliği.
- Bakım numarası.
- Başlangıç durumu.
- Bakım sonucu.
- Oluşturan kullanıcı.
- Oluşturulma zamanı.
- Gerçekleşme tarihi.
- Hesaplanmış süre.
- Müsaitlik sonucu.

Bu değerleri backend tarafından belirle veya doğrula.

## 21. Alt işlem çubuğu ve kayıt işlemi

Sayfanın alt kısmında erişilebilir işlem çubuğu oluştur.

Sol tarafta:

* ile işaretlenen alanların doldurulması zorunludur.

Sağ tarafta:

- Vazgeç.
- Bakımı Planla.

Bakımı Planla ana petrol yeşili buton olmalıdır.

Kayıt sırasında:

- Yükleniyor göstergesi göster.
- Tekrarlanan buton tıklamalarını engelle.
- Aynı formun istemeden birden fazla bakım kaydı oluşturmasını önle.
- Gerekli durumlarda backend tarafında tekrar gönderim güvenliğini sağla.

Başarılı kayıt sonrasında:

"Bakım planı başarıyla oluşturuldu."

bildirimini göster.

Bakım Detay ekranı henüz geliştirilmediği için başarılı kayıt sonrasında kullanıcıyı Bakım Yönetimi ve Listeleme ekranına yönlendir.

Yeni oluşturulan bakım kaydının listede kolayca bulunmasını sağla.

Bakım Detay ekranı sonraki PDD aşamasında geliştirildiğinde yönlendirme güncellenecektir.

Başarısız kayıt durumunda form bilgilerini koru.

Kullanıcının kaydedilmemiş değişiklikleri varsa sayfadan ayrılmadan önce onay al.

## 22. PostgreSQL veritabanı geliştirmesi

Mevcut V1–V6 migration dosyalarını incele.

Mevcut migration dosyalarını değiştirme.

Son migration V6 ise yeni migration:

V7__yeni_bakim_planlama_altyapisi.sql

Gerçek migration sırasını kontrol et.

Mevcut bakimlar tablosunu tekrar oluşturma.

Gerekli yeni alanları migration ile ekle.

Önerilen yeni alanlar:

- bakim_basligi
- planlanan_baslangic_saati
- tahmini_bitis_saati
- tahmini_sure_dakika
- ozel_talimatlar

Mevcut veri modelinde aynı amaca hizmet eden alanlar bulunuyorsa tekrar oluşturma.

Kontrol listesi ve ek belge altyapısı için önerilen tablolar:

- bakim_kontrol_listesi_sablonlari
- bakim_kontrol_listesi_kategorileri
- bakim_kontrol_listesi_maddeleri
- bakim_plan_kontrol_maddeleri
- bakim_belgeleri

Tablo isimleri öneridir.

Gerçek proje mimarisine uygun, gereksiz tekrar içermeyen veri modeli oluştur.

Gerekli olması halinde güvenli bakım numarası üretim altyapısını ekle.

Aşağıdaki veritabanı kurallarını değerlendir:

- Primary Key.
- Foreign Key.
- NOT NULL.
- UNIQUE.
- CHECK constraint.
- Şirket kapsamlı ilişkiler.
- Sorgu indeksleri.
- Tarih ve saat bütünlüğü.
- Şablon sürüm bütünlüğü.
- Dosya veri bütünlüğü.

Mevcut V6 bakım kayıtları bulunabileceğini dikkate al.

Yeni zorunlu alanların eklenmesi sırasında mevcut kayıtları bozacak migration oluşturma.

Geçmiş kayıtlar için bilinmeyen başlık, saat veya personel bilgilerini uydurma.

Gerekirse geriye dönük uyumlu migration stratejisi uygula ve raporla.

Kontrolsüz CASCADE DELETE kullanma.

Mevcut gerçek kayıtları silme veya değiştirme.

## 23. Backend katmanlı mimari

Mevcut Spring Boot katmanlı mimarisini koru.

Mevcut Bakim entity, repository, service ve controller sınıflarını gerektiği ölçüde genişlet.

Önerilen yeni sınıflar:

- BakimPlanlamaIstegi.java
- BakimPlanlamaYaniti.java
- BakimMusaitlikIstegi.java
- BakimMusaitlikYaniti.java
- BakimPlanlamaServisi.java
- BakimMusaitlikServisi.java
- BakimNumarasiServisi.java
- BakimKontrolListesiServisi.java
- BakimBelgeServisi.java

Gerekli entity, repository ve DTO sınıflarını gerçek ihtiyaçlara göre oluştur.

Her küçük işlem için gereksiz sınıf oluşturma.

Constructor injection kullan.

Lombok kullanma.

Entity nesnelerini doğrudan API yanıtı olarak döndürme.

Mevcut exception ve hata yönetimi altyapısını tekrar kullan.

Önemli iş mantıklarını kısa Türkçe yorumlarla açıkla.

Türkçe karakter içermeyen Türkçe sınıf, değişken ve metot isimlendirmesi kullan.

Framework tarafından zorunlu tutulan isimleri değiştirme.

## 24. REST API geliştirmesi

Önerilen endpointler:

POST /api/bakimlar

GET /api/bakimlar/planlama/asansorler

GET /api/bakimlar/planlama/personeller

GET /api/bakimlar/planlama/kontrol-listeleri

GET /api/bakimlar/planlama/kontrol-listeleri/{id}

POST /api/bakimlar/planlama/musaitlik-kontrolu

Endpoint isimlerini mevcut API standartlarına göre belirle.

Mevcut asansör ve personel endpointleri ihtiyaçları karşılıyorsa gereksiz yeni endpoint oluşturma.

Bakım oluşturma ve dosya yükleme işlemlerini mevcut mimariye uygun şekilde bütünleştir.

Başarılı bakım oluşturma işlemi HTTP 201 döndürmelidir.

Yanıtta en az:

- Oluşturulan bakım kimliği.
- Bakım numarası.
- Bakım başlığı.
- Planlanan tarih.
- Başlangıç durumu.

bulunmalıdır.

Geçersiz veri, yetkisiz erişim ve zaman çakışması için mevcut hata sözleşmesine uygun HTTP durum kodları kullan.

Zaman çakışması için 409 Conflict kullanımını değerlendir.

Henüz geliştirilmemiş bakım düzenleme, başlatma, tamamlama ve iptal endpointlerini oluşturma.

## 25. Şirket izolasyonu ve yetkilendirme

LiftSafe multi-tenant şirket izolasyonu kurallarını koru.

Yalnızca yetkili SIRKET_ADMIN kullanıcıları yeni bakım planlayabilmelidir.

Şirket kimliğini kimliği doğrulanmış kullanıcı üzerinden belirle.

Aşağıdaki işlemlerin tamamında şirket kapsamını uygula:

- Asansör arama ve seçimi.
- Teknik personel listeleme.
- Personel müsaitliği.
- Asansör müsaitliği.
- Kontrol listesi erişimi.
- Bakım oluşturma.
- Ek belge kaydetme.
- Ek belge erişimi.
- İşlem geçmişi.

Global başlangıç kontrol listeleri varsa yalnızca açıkça tanımlanmış ortak şablonlara erişim ver.

Başka şirkete ait asansör, personel, bakım veya özel şablon kimlikleri üzerinden yetkisiz erişimi engelle.

Aktif olmayan kullanıcıların ve şirketlerin işlem yapmasını mevcut güvenlik politikası doğrultusunda engelle.

Frontend buton görünürlüğünü güvenlik kontrolü olarak kabul etme.

Diğer rollere mevcut yetki politikası dışında yeni erişim hakkı verme.

## 26. Bakım oluşturma iş kuralları

Yeni bakım kaydı oluşturulduğunda:

- Bakım numarası backend tarafından oluşturulmalıdır.
- Bakım durumu PLANLANDI olmalıdır.
- Bakım sonucu null olmalıdır.
- Gerçekleşme tarihi null olmalıdır.
- Gerçek başlangıç tarihi null olmalıdır.
- Tamamlanma tarihi null olmalıdır.
- İptal bilgileri boş olmalıdır.
- Sorumlu teknik personel kaydedilmelidir.
- Seçilen asansörle ilişki kurulmalıdır.
- Kontrol listesi planlama anındaki haliyle ilişkilendirilmelidir.
- Oluşturan kullanıcı kaydedilmelidir.
- Oluşturulma zamanı kaydedilmelidir.

Bakım planlamak, bakımın gerçekleştirilmesi anlamına gelmez.

Yeni bakım planı oluşturulduğunda:

- Asansörün son bakım tarihini değiştirme.
- Asansörün son güvenlik denetimi tarihini değiştirme.
- Asansörün kullanım uygunluğu sonucunu değiştirme.
- Asansörü otomatik olarak güvenli kabul etme.
- Kontrol listesi maddelerini tamamlanmış olarak işaretleme.
- Bakım sonucu oluşturma.

## 27. Asansör bakım tarihi entegrasyonu

Mevcut Asansör entity ve bakım tarihi hesaplama mekanizmasını incele.

Yeni bakım planı oluşturulduğunda asansörün sonraki planlanan bakım bilgisinin güncellenmesini sağla.

Ancak yeni oluşturulan bakımın tarihini doğrudan ve kontrolsüz şekilde mevcut sonraki bakım tarihinin üzerine yazma.

Bir asansöre ait birden fazla açık bakım planı bulunabileceğini dikkate al.

Mevcut bakım tarihi alanı periyodik bakım yükümlülüğünü temsil ediyorsa düzeltici veya arıza sonrası bakım planının bu tarihi yanlışlıkla değiştirmesini engelle.

Mevcut bakım tarihi semantiğine uygun bir hesaplama yöntemi belirle.

Gerekirse yaklaşan bakım tarihini açık bakım kayıtlarından türet.

Periyodik bakım yükümlülüğü ile planlanmış görev tarihini birbirine karıştırma.

Güncelleme yöntemini ve iş kuralını raporda açıkça belirt.

## 28. İşlem geçmişi

Başarılı bakım planlama işlemini mevcut bakim_islem_gecmisi tablosuna kaydet.

Önerilen işlem türü:

BAKIM_PLANLANDI

İşlem geçmişinde:

- Bakım kimliği.
- İşlemi gerçekleştiren kullanıcı.
- İşlem türü.
- Önceki durum.
- Yeni durum.
- Açıklama.
- İşlem zamanı.

bilgilerini sakla.

Yeni kayıtta önceki durumun bulunmadığını doğru şekilde temsil et.

Bakım planı oluşturulamadığında başarılı işlem geçmişi kaydı oluşturma.

Bakım kaydı, kontrol listesi, ek belgeler ve işlem geçmişi arasında transaction bütünlüğünü koru.

İşlem geçmişini kullanıcı tarafından düzenlenebilir veya silinebilir hale getirme.

## 29. Bakım Yönetimi ve Dashboard entegrasyonu

PDD-029 kapsamında geliştirilen Bakım Yönetimi ekranını gerçek yeni bakım kayıtlarıyla bütünleştir.

Yeni bakım planı oluşturulduktan sonra:

- Bakım kayıtları tablosunda görünmelidir.
- Toplam bakım kaydı sayısı güncellenmelidir.
- Planlanan bakım sayısı güncellenmelidir.
- Uygun tarih aralığındaysa yaklaşan bakımlar listesinde görünmelidir.
- Aylık bakım performansı grafiğine mevcut hesaplama kurallarıyla yansımalıdır.
- Asansör ve personel filtreleriyle bulunabilmelidir.

Dashboard ekranındaki ilgili gerçek bakım verileri de güncellenmelidir.

Tamamlanan bakım sayısını artırma.

Mevcut Dashboard tasarımını değiştirme.

Sahte istatistik oluşturma.

PDD-029 kapsamında eklenen açık bakım kaydı bulunan asansörlerin arşivlenmesini engelleyen kontrolü koru.

## 30. Frontend katmanlı mimari

Mevcut React klasör yapısını koru.

Önerilen bileşenler:

- YeniBakimPlanlamaSayfasi.jsx
- BakimAsansorSecimi.jsx
- BakimGenelBilgileri.jsx
- BakimTarihSaatPlanlamasi.jsx
- BakimPersonelSecimi.jsx
- BakimKontrolListesiSecimi.jsx
- BakimOzelTalimatlari.jsx
- BakimBelgeYukleme.jsx
- BakimAsansorOzeti.jsx
- PersonelMusaitlikKarti.jsx
- BakimPlaniOzeti.jsx
- BakimPlanlamaKontrolleri.jsx

Önerilen hook dosyaları:

- useBakimPlanlama.js
- useBakimMusaitlik.js

Önerilen yardımcı dosyalar:

- bakimFormDogrulama.js
- bakimTarihSaatHesaplama.js

Mevcut BakimServisi.js API servis dosyasını gerektiği ölçüde genişlet.

Önerilen stil dosyası:

yeni-bakim-planlama.css

Bütün ekranı tek büyük React bileşenine yazma.

Form state, doğrulama, API çağrıları, dosya işlemleri ve müsaitlik kontrollerini mantıklı şekilde ayır.

Mevcut ortak bileşenleri tekrar kullan.

Gereksiz bağımlılık ekleme.

Önemli React ve JavaScript işlemlerine kısa Türkçe yorumlar ekle.

Selenium testleri için anlamlı data-testid değerleri oluştur.

Örnekler:

- yeni-bakim-planlama-sayfasi
- bakim-asansor-secimi
- bakim-basligi-input
- bakim-turu-select
- bakim-oncelik-select
- bakim-planlanan-tarih
- bakim-baslangic-saati
- bakim-bitis-saati
- bakim-personel-secimi
- bakim-musaitlik-durumu
- bakim-kontrol-listesi-secimi
- bakim-ozel-talimatlar
- bakim-belge-yukleme
- bakim-planla-button
- bakim-vazgec-button

## 31. Gerçek veri politikası

Stitch tasarımındaki asansörler, personeller, bakım numaraları, tarihler ve görevler yalnızca tasarım amaçlı örnek verilerdir.

Bu kayıtları production veritabanına ekleme.

Frontend içerisinde sabit örnek bakım kayıtları oluşturma.

Gerçek personel bulunmuyorsa boş durum göster.

Gerçek asansör bulunmuyorsa boş durum göster.

Müsaitlik bilgilerini rastgele oluşturma.

Kontrol listesi başlangıç şablonları dışında sahte seed verileri ekleme.

Teknik doğrulamalar için yalnızca izole ve yapay test verileri kullan.

Kullanıcının gerçek kayıtlarına müdahale etme.

## 32. Doğrulama ve mevcut testlerin korunması

Bu aşamada yeni kapsamlı Unit Test geliştirmesi yapma.

Yeni Bakım Planlama modülünün Unit Testleri PDD-032 kapsamında ayrı olarak geliştirilecektir.

Mevcut 217 test çalıştırmasını koru.

Backend dizininde:

mvn.cmd test

komutunu çalıştır.

Backend build işlemini doğrula.

Frontend dizininde:

npm.cmd run build

komutunu çalıştır.

Mevcut testleri silme, devre dışı bırakma veya assertion kaldırma.

Yeni bağımlılıklar nedeniyle mevcut test fixture veya mock uyarlamaları gerekiyorsa minimum değişiklik yap ve raporla.

Mümkün olan güvenli doğrulamalar:

- Yeni Bakım Planlama ekranının açılması.
- Stitch tasarımına görsel uyum.
- Asansör seçimi.
- Teknik personel seçimi.
- Tarih ve saat doğrulaması.
- Süre hesaplaması.
- Asansör zaman çakışması.
- Personel zaman çakışması.
- Kontrol listesi seçimi.
- Dosya doğrulaması.
- Form özeti.
- Başarılı bakım kaydı.
- Başarısız kayıt durumunda veri bütünlüğü.
- Bakım listesine yansıma.
- Dashboard entegrasyonu.
- Asansör bakım tarihi entegrasyonu.
- İşlem geçmişi.
- Şirket izolasyonu.
- Arşivlenmiş asansörlere bakım atanmasının engellenmesi.

V7 migration dosyasını mümkünse izole PostgreSQL ortamında doğrula.

İzole ortamda mevcut migration zincirinin Flyway üzerinden uygulanmasını mümkün olduğunda kontrol et.

Yalnızca SQL çalıştırılması ile gerçek Flyway doğrulamasını birbirine karıştırma.

Gerçek HTTP/JWT entegrasyonu, eşzamanlılık ve transaction rollback doğrulaması gerçekleştirilemediyse açıkça raporla.

Yapay API yanıtlarıyla yapılan tarayıcı kontrolünü gerçek backend entegrasyonu olarak raporlama.

Kullanıcının gerçek PostgreSQL veritabanında izinsiz veri değişikliği yapma.

## 33. PDD geliştirme raporu

Görev tamamlandığında aşağıdaki dosyayı oluştur:

docs/reports/031-yeni-bakim-planlama-modulu-raporu.md

Raporda:

- PDD numarası.
- Geliştirme amacı.
- Oluşturulan frontend dosyaları.
- Oluşturulan backend dosyaları.
- Değiştirilen dosyalar.
- Yeni migration.
- Yeni tablolar ve alanlar.
- API endpointleri.
- Bakım numarası üretim yöntemi.
- Tarih ve saat iş kuralları.
- Personel ve asansör çakışma kontrolü.
- Eşzamanlılık stratejisi.
- Kontrol listesi sürüm yönetimi.
- Dosya güvenliği.
- Şirket izolasyonu.
- Asansör bakım tarihi entegrasyonu.
- Bakım Yönetimi entegrasyonu.
- Dashboard entegrasyonu.
- İşlem geçmişi.
- PDD-030 kapsamında tespit edilen null şirket kimliği riskinin durumu.
- Gerçek Maven test sonuçları.
- Backend ve frontend build sonuçları.
- PostgreSQL ve Flyway doğrulama sonuçları.
- Tarayıcı doğrulama sonuçları.
- Bilinen eksiklikler.
- Doğrulanamayan davranışlar.
- PDD-032 kapsamında gerekli test senaryoları.

bulunmalıdır.

Gerçekleştirilmeyen işlemleri tamamlanmış gibi raporlama.

## 34. Teknik dokümantasyon

Aşağıdaki mevcut dokümantasyon bölümlerini gerekli ölçüde güncelle:

- docs/README.md
- docs/prompts/README.md
- docs/reports/README.md
- docs/architecture/
- docs/requirements/
- docs/database/
- docs/modules/bakim-yonetimi/
- docs/modules/asansor-yonetimi/
- docs/testing/

Yeni gereksinimlere benzersiz FR, NFR, BR ve DR numaraları ver.

Mevcut gereksinim numaralarını değiştirme.

ER diyagramını gerçek yeni tablolarla güncelle.

Veri sözlüğünü gerçek migration dosyasına göre güncelle.

Flyway migration geçmişini güncelle.

Gereksinim izlenebilirlik matrisini güncelle.

Yeni bakım planlama gereksinimlerini PDD-031 ile ilişkilendir.

Henüz yazılmamış Unit Testleri tamamlanmış gösterme.

PDD-032 kapsamında gerekli test ihtiyaçlarını kaydet.

Önceki PDD kayıtlarını koru.

Stitch dokümantasyonuna müdahale etme.

## 35. Zorunlu çalışma kuralları

AGENTS.md dosyasındaki bütün kurallara uy.

Backend portu:

8085

Frontend portu:

5175

Portları değiştirme.

Sunucu başlatılması gerekiyorsa yalnızca gerekli doğrulama süresince çalıştır.

Başlattığın süreçlerin PID bilgilerini takip et.

İşlem başarılı veya başarısız olsa bile kendi başlattığın bütün sunucu süreçlerini ve ilgili alt süreçleri kapat.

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

AGENTS.md içerisindeki mevcut kuralları değiştirme veya kaldırma.

Minimum token tüketimiyle yalnızca gerekli kaynak dosyalarına odaklan.

Gereksiz refactoring gerçekleştirme.

Görev kapsamı dışındaki modüllerin geliştirmesine başlama.

## 36. Sonuç raporu

Görev tamamlandığında kısa ve doğrulanabilir bir sonuç raporu ver.

Raporda:

- PDD-031 durumu.
- React frontend sonucu.
- Spring Boot backend sonucu.
- Yeni migration.
- Yeni tablolar.
- Yeni API endpointleri.
- Bakım planlama sonucu.
- Personel atama sonucu.
- Zaman çakışması kontrolleri.
- Kontrol listesi altyapısı.
- Dosya yönetimi.
- Bakım Yönetimi entegrasyonu.
- Dashboard entegrasyonu.
- Asansör Yönetimi entegrasyonu.
- Mevcut 217 testin durumu.
- Backend build sonucu.
- Frontend build sonucu.
- PostgreSQL ve Flyway doğrulama durumu.
- Tarayıcı doğrulama durumu.
- Tespit edilen eksiklikler.
- Güncellenen PDD belgeleri.
- 8085 ve 5175 portlarının durumu.
- Git ve GitHub işlemi yapılmadığı bilgisi.

bulunmalıdır.

PDD-031 özgün prompt ve geliştirme raporu dosyalarının bağlantılarını ver.

Görev tamamlandıktan sonra dur.

PDD-032 Unit Test geliştirmesine veya Bakım Detay ekranına kendiliğinden başlama.