# PDD-018 – Asansör Detay Modülü

- PDD numarası: PDD-018
- Başlık: Asansör Detay Modülü
- Arşivleme türü: Geriye dönük yeniden oluşturulmuş prompt
- Durum: Geçmiş geliştirme
- Geliştirme tarihi: Belirtilmemiş

---

LiftSafe şirket yöneticisi panelinde Asansör Detay modülünü frontend, backend ve veritabanı katmanlarıyla birlikte geliştir.

Sana verilen Stitch tasarımlarını referans al.

Mevcut Asansör Yönetimi modülünü, şirket yöneticisi layout yapısını ve kimlik doğrulama sistemini koru.

Sayfa adresi:

/asansorler/:id

## Ortak detay ekranı

Asansör detay sayfasında gerçek backend verilerini kullan.

Üst bölümde ilgili asansörün:

- Asansör kodu.
- Asansör adı.
- Bina ve konum bilgileri.
- Marka ve model.
- Ana fotoğraf.
- Mevcut durum bilgileri.
- Uygunluk durumu.
- Düzenleme işlemi.

bulunmalıdır.

Asansör Yönetimi tablosundan ilgili detay ekranına erişilebilmelidir.

Bulunmayan veya yetkisiz asansör kayıtları için uygun hata ekranı göster.

## Güvenlik Denetimleri sekmesi

Mevcut güvenlik denetimi bilgilerini göster.

Denetim modülü henüz geliştirilmemişse sahte denetim kayıtları oluşturma.

Gerçek veri bulunmadığında anlaşılır boş durum ekranı göster.

Henüz geliştirilmemiş güvenlik denetimi modülünün tamamını bu görev kapsamında oluşturma.

## Uygunluk Değerlendirmesi sekmesi

Asansörün mevcut uygunluk durumunu göster.

Değerlendirme yapılmamışsa değerlendirilmedi durumunu koru.

Sahte uygunluk raporları veya güvenlik puanları oluşturma.

Asansörü otomatik olarak güvenli ilan eden yeni bir değerlendirme algoritması geliştirme.

## Fotoğraflar ve Belgeler sekmesi

Mevcut dosya yönetimi altyapısını incele ve tekrar kullan.

Fotoğraf işlemleri:

- Mevcut fotoğrafların listelenmesi.
- Yeni fotoğraf yüklenmesi.
- Fotoğraf önizleme.
- Ana fotoğraf belirleme.
- Fotoğraf silme.
- Dosya boyutu, format ve adet kontrolü.

Teknik belge işlemleri:

- Mevcut belgelerin listelenmesi.
- Yeni teknik belge yüklenmesi.
- Belge türü ve dosya bilgilerinin gösterilmesi.
- Belge görüntüleme.
- Belge indirme.
- Belge silme.

Mevcut dosya depolama yöntemini koru.

Gereksiz ikinci bir dosya depolama sistemi oluşturma.

Kimlik doğrulaması gerektiren dosyaları güvenli API istekleri üzerinden getir.

Frontend tarafında geçici Blob URL kullanılıyorsa gerekli durumlarda temizle.

Şirket kapsamını kimliği doğrulanmış kullanıcı üzerinden belirle.

Fotoğraf veya belgenin gerçekten ilgili asansöre ait olduğunu doğrula.

Başka şirkete veya başka asansöre ait dosyalara erişimi engelle.

Bir asansör için birden fazla ana fotoğraf oluşmasını engelleyecek mevcut iş kurallarını uygula.

Dosya ve veritabanı kayıtlarının tutarlılığını koru.

## İşlem Geçmişi sekmesi

Asansöre ait gerçekleştirilen işlemleri kayıt altına al.

Mevcut işlem geçmişi altyapısı bulunmuyorsa gerekli yeni Flyway migration dosyasını oluştur.

Önerilen tablo:

asansor_islem_gecmisi

Temel alanlar:

- id
- asansor_id
- islem_turu
- kullanici_id
- aciklama
- islem_tarihi

Mevcut veri modeline göre gerekli alanları uyumlu şekilde düzenle.

Aşağıdaki başarılı işlemler için geçmiş kaydı oluştur:

- Asansör oluşturma.
- Fotoğraf ekleme.
- Fotoğraf silme.
- Ana fotoğraf değiştirme.
- Teknik belge ekleme.
- Teknik belge silme.

Başarısız işlemleri başarılı işlem olarak kaydetme.

İşlemi gerçekleştiren kullanıcıyı oturum üzerinden belirle.

İşlem geçmişi kayıtları sonradan kullanıcı tarafından değiştirilememelidir.

Geçmişte gerçekleştiği doğrulanamayan işlemler için sahte kayıt oluşturma.

İşlem geçmişinde:

- Tarih aralığı filtreleme.
- İşlem türü filtreleme.
- Sıralama.
- Sayfalama.

işlemlerini destekle.

## Mimari ve güvenlik

Mevcut Entity, Repository, DTO, Service ve Controller katmanlarını koru.

Constructor injection kullan.

Lombok kullanma.

Entity nesnelerini doğrudan API yanıtı olarak döndürme.

Şirket izolasyonunu bütün yeni endpointlerde uygula.

Mevcut migration dosyalarını değiştirme.

Gerekliyse yeni sıralı migration dosyası oluştur.

Frontend bileşenlerini modüler şekilde geliştir.

Önemli iş mantıklarını kısa Türkçe yorumlarla açıkla.

## Doğrulama

Mevcut 35 Unit Testi koru.

Backend ve frontend build işlemlerini doğrula.

Gerçek asansör detay bilgilerinin getirildiğini kontrol et.

Fotoğraf ve belge işlemlerinin mevcut veritabanı yapısıyla uyumlu olduğunu doğrula.

İşlem geçmişi kayıtlarının doğru oluşturulduğunu kontrol et.

Bu aşamada yeni Unit Test geliştirme.

Yeni testler ayrı bir geliştirme aşamasında oluşturulacaktır.

Jenkinsfile dosyasını değiştirme.

Diğer modüllerin kapsamını genişletme.

Not: Stitch tasarım promptları ve görselleri kullanıcı tarafından ayrıca arşivlenecektir.
