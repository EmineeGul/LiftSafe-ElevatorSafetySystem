# PDD-020 – Asansör Bilgilerini Düzenleme Modülü

- PDD numarası: PDD-020
- Başlık: Asansör Bilgilerini Düzenleme Modülü
- Arşivleme türü: Geriye dönük yeniden oluşturulmuş prompt
- Durum: Geçmiş geliştirme
- Geliştirme tarihi: Belirtilmemiş

---

LiftSafe şirket yöneticisi panelinde Asansör Bilgilerini Düzenleme modülünü frontend, backend ve veritabanı katmanlarıyla birlikte geliştir.

Sana verilen Stitch tasarımını referans al.

Mevcut Asansör Ekleme ve Asansör Detay modüllerini incele.

Mevcut form bileşenlerini, doğrulama mekanizmalarını, dosya yönetimini ve işlem geçmişi altyapısını mümkün olduğunca tekrar kullan.

Sayfa adresi:

/asansorler/:id/duzenle

Asansör Detay ve Asansör Yönetimi ekranlarından düzenleme sayfasına erişilebilmelidir.

## Frontend form yapısı

Düzenlenecek asansörün gerçek verilerini backend üzerinden getir.

Form alanlarını mevcut bilgilerle doldur.

Sayfanın sol sütununda:

- Genel Bilgiler.
- Bina ve Konum.
- Teknik Özellikler.
- Bakım ve Planlama.
- Teknik Belgeler.
- Ek Bilgiler ve Teknik Notlar.

bölümleri bulunmalıdır.

Sağ sütunda:

- Asansör Fotoğrafları.
- Mevcut Asansör Durumu.
- Yapılan Değişiklikler.
- Son Güncelleme Bilgileri.

bölümleri bulunmalıdır.

Sayfanın alt kısmında İptal ve Değişiklikleri Kaydet butonları bulunmalıdır.

## Form doğrulamaları

Mevcut asansör kayıt doğrulamalarını tekrar kullan.

Zorunlu alanları, sayısal değerleri, tarih ilişkilerini ve teknik not uzunluklarını doğrula.

İl değiştirildiğinde mevcut ilçe seçimini sıfırla.

Asansör kodunun aynı şirket içerisinde benzersiz olması kuralını koru.

Güncellenen asansörün kendi mevcut kodunu kullanmasına izin ver.

Başka bir asansöre ait kodun kullanılmasını engelle.

Bakım planlama bilgileri mevcut iş kurallarına göre güncellenebilmelidir.

Gerçekleşmiş bakım ve güvenlik denetimi kayıtlarını genel asansör düzenleme formu üzerinden değiştirme.

Sorumlu teknisyenin ilgili şirkete ait olduğunu ve mevcut iş kurallarına uygunluğunu doğrula.

## Fotoğraf ve belge yönetimi

Mevcut fotoğraf ve teknik belge yönetimi altyapısını tekrar kullan.

Fotoğraf yükleme, önizleme, ana fotoğraf belirleme ve silme işlemlerini destekle.

Teknik belge yükleme, görüntüleme, indirme ve silme işlemlerini destekle.

Silme işlemlerinde kullanıcı onayı al.

Dosya işlemlerinin anında mı yoksa form kaydedildiğinde mi gerçekleştiğini açık şekilde yönet.

İptal işleminin daha önce kalıcı olarak gerçekleştirilmiş dosya işlemlerini otomatik geri alacağına dair yanlış bilgi verme.

## Mevcut asansör durumu

Asansörün mevcut güvenlik denetimi ve uygunluk bilgilerini göster.

Genel düzenleme formundan güvenlik denetimi sonuçlarının veya uygunluk kararının yetkisiz şekilde değiştirilmesine izin verme.

Teknik özelliklerin değişmesinin önceki değerlendirmeler üzerindeki olası etkisini dikkate al.

Henüz tanımlanmamış yeni bir güvenlik değerlendirme algoritması oluşturma.

## Canlı değişiklik özeti

Kullanıcının değiştirdiği alanları canlı olarak belirle.

Her değişiklik için:

- Alan adı.
- Önceki değer.
- Yeni değer.

bilgilerini göster.

Bir alan önceki değerine döndürülürse değişiklik listesinden çıkar.

Her form değişikliğinde backend API isteği gönderme.

Son güncelleme tarihi ve güncelleyen kullanıcı bilgilerini gerçek backend verilerinden al.

Bilinmeyen değerler için sahte bilgi oluşturma.

## Backend güncelleme işlemi

Mevcut mimariye uygun güncelleme endpointi oluştur.

Önerilen endpoint:

PUT /api/asansorler/{id}

Mevcut API sözleşmesine uygun AsansorGuncellemeIstegi DTO sınıfını oluştur.

Yalnızca güncellenmesine izin verilen alanları kabul et.

Aşağıdaki alanların yetkisiz şekilde değiştirilmesini engelle:

- Asansör kimliği.
- Şirket kimliği.
- Kaydı oluşturan kullanıcı.
- Oluşturulma tarihi.
- Güvenlik denetimi sonuçları.
- Uygunluk kararı.
- Yetkilendirme bilgileri.

Şirket kapsamını kimliği doğrulanmış kullanıcının oturumundan belirle.

Başka şirkete ait asansörün güncellenmesini engelle.

Güncelleme işlemi yeni asansör kaydı oluşturmamalıdır.

Mevcut asansör kimliğini koru.

Transaction yönetimini uygun şekilde gerçekleştir.

Gerekli görülürse eşzamanlı güncellemelerde veri kaybını engellemek için optimistic locking yaklaşımını kullan.

Mevcut migration dosyalarını değiştirme.

Gerekliyse yeni Flyway migration dosyası oluştur.

## İşlem geçmişi entegrasyonu

Başarılı güncellemeleri mevcut işlem geçmişi altyapısına kaydet.

Değiştirilen alanların önceki ve yeni değerlerini kaydet.

İşlemi gerçekleştiren kullanıcıyı oturum üzerinden belirle.

İşlem tarihini backend üzerinden oluştur.

Başarısız güncellemelerde başarılı işlem geçmişi oluşturma.

Hiçbir değişiklik yapılmadığında gereksiz işlem geçmişi kaydı oluşturma.

Hassas bilgileri işlem geçmişine dahil etme.

## Kullanıcı deneyimi

Kaydetme işleminden önce form doğrulamalarını gerçekleştir.

İstek devam ederken tekrar eden form gönderimlerini engelle.

Başarısız işlemlerde kullanıcının girdiği değerleri koru.

Başarılı güncelleme sonrasında asansör detay ekranına yönlendir.

Kaydedilmemiş değişiklikler varken sayfadan ayrılma durumunda uygun kullanıcı uyarısı göster.

## Önerilen frontend bileşenleri

- AsansorDuzenlemeSayfasi.jsx
- AsansorDegisiklikOzeti.jsx
- AsansorMevcutDurumu.jsx
- AsansorSonGuncellemeBilgileri.jsx
- useAsansorDuzenleme.js

Mevcut AsansorServisi.js API servis katmanını tekrar kullan.

Gereksiz kod tekrarından kaçın.

## Doğrulama

Mevcut 35 Unit Testi koru.

Backend ve frontend build işlemlerini doğrula.

Güncellenen kaydın aynı asansör kimliğiyle PostgreSQL içerisinde saklandığını kontrol et.

İşlem geçmişi kayıtlarını doğrula.

Şirket izolasyonunu koru.

Bu aşamada yeni Unit Test geliştirme.

Integration Test, Selenium E2E Test ve Jenkinsfile üzerinde değişiklik yapma.

AGENTS.md içerisindeki süreç yönetimi kurallarına kesinlikle uy.

Yalnızca kendi başlattığın süreçleri kapat.

İşlem sonunda 8085 ve 5175 portlarının durumunu kontrol et.

Not: Stitch tasarım promptu ve görselleri kullanıcı tarafından ayrıca arşivlenecektir.
