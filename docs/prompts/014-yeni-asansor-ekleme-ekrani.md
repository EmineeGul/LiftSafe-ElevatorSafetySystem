# PDD-014 – Yeni Asansör Ekleme Ekranı

- PDD numarası: PDD-014
- Başlık: Yeni Asansör Ekleme Ekranı
- Arşivleme türü: Geriye dönük yeniden oluşturulmuş prompt
- Durum: Geçmiş geliştirme
- Geliştirme tarihi: Belirtilmemiş

---

LiftSafe şirket yöneticisi panelinde Yeni Asansör Ekleme ekranını geliştir.

Sana verilen Stitch tasarımını referans al.

Mevcut şirket yöneticisi layout yapısını kullan.

Asansör Yönetimi ekranındaki Yeni Asansör Ekle butonunu ilgili sayfaya bağla.

Sayfa adresi:

/asansorler/yeni

Form iki sütunlu bir yapıya sahip olmalıdır.

Sol sütunda aşağıdaki bölümler bulunmalıdır:

1. Genel Bilgiler

- Asansör kodu.
- Asansör adı.
- Marka.
- Model.
- Seri numarası.
- Üretim yılı.
- Montaj tarihi.
- Hizmete başlama tarihi.

2. Bina ve Konum

- Bina adı.
- Bina tipi.
- İl.
- İlçe.
- Mahalle.
- Blok.
- Açık adres.
- Bina içerisindeki konum.

İl değiştirildiğinde mevcut ilçe seçimini sıfırla.

3. Teknik Özellikler

- Asansör tahrik tipi.
- Kullanım tipi.
- Kilogram kapasitesi.
- Kişi kapasitesi.
- Durak sayısı.
- Seyir mesafesi.
- Nominal hız.
- Makine dairesi bilgisi.
- Kapı tipi.
- Kontrol sistemi.

4. Bakım ve Denetim

- Son bakım tarihi.
- Sonraki bakım tarihi.
- Bakım periyodu.
- Son denetim tarihi.
- Sonraki denetim tarihi.
- Sorumlu teknisyen.

5. Teknik Belgeler

PDF ve desteklenen görsel formatlarında belge yüklenebilmelidir.

Belge adı, türü ve dosya bilgileri gösterilmelidir.

6. Ek Bilgiler ve Teknik Notlar

Teknik açıklama ve notların girilebileceği alan oluştur.

Sağ sütunda:

- Asansör Fotoğrafları.
- Canlı Kayıt Özeti.
- Başlangıç Durumları.

bölümleri bulunmalıdır.

Fotoğraf yükleme alanında:

- JPG, PNG ve WEBP desteği.
- Fotoğraf önizleme.
- Fotoğraf kaldırma.
- Ana fotoğraf belirleme.
- Dosya boyutu ve adet kontrolü.

bulunmalıdır.

Geçici önizleme için oluşturulan object URL değerlerini gerektiğinde temizle.

Formdaki değişikliklere göre kayıt özetini canlı güncelle.

Yeni oluşturulan asansörün başlangıç durumları:

- Kayıt durumu: Aktif.
- Güvenlik denetimi: Henüz yapılmadı.
- Uygunluk durumu: Değerlendirilmedi.
- Bakım planı: Henüz oluşturulmadı.

Yeni kayıt oluşturulurken asansörü otomatik olarak güvenli veya uygun ilan etme.

Zorunlu alan, sayısal değer, tarih ilişkisi ve dosya doğrulamalarını gerçekleştir.

Form gönderimi sırasında geçersiz alanları anlaşılır şekilde göster.

Mevcut React bileşen mimarisini koru.

Form alanlarını, doğrulama işlemlerini ve state yönetimini modüler şekilde oluştur.

Önemli kod bölümlerine kısa Türkçe yorumlar ekle.

Bu aşamada frontend ekranını hazırla. Gerçek veritabanı kayıt işlemleri sonraki backend entegrasyonu aşamasında gerçekleştirilecektir.

Henüz gerçekleşmeyen kayıt işlemlerini başarılı veritabanı işlemi olarak gösterme.

Frontend build işlemini doğrula.

Not: Stitch tasarım promptu ve görselleri kullanıcı tarafından ayrıca arşivlenecektir.
