# PDD-012 – Asansör Yönetimi Listeleme Ekranı

- PDD numarası: PDD-012
- Başlık: Asansör Yönetimi Listeleme Ekranı
- Arşivleme türü: Geriye dönük yeniden oluşturulmuş prompt
- Durum: Geçmiş geliştirme
- Geliştirme tarihi: Belirtilmemiş

---

LiftSafe şirket yöneticisi panelinde Asansör Yönetimi ekranını geliştir.

Sana verilen Stitch tasarımını referans al.

Mevcut SirketAdminLayout, Sidebar ve Header bileşenlerini tekrar kullan.

Sayfanın üst bölümünde:

- Asansör Yönetimi başlığı.
- Açıklama metni.
- Dışa Aktar butonu.
- Yeni Asansör Ekle butonu.
- Beş adet genel istatistik kartı.

bulunmalıdır.

Arama alanında aşağıdaki bilgilere göre arama yapılabilmelidir:

- Asansör kodu.
- Bina adı.
- Adres.

Filtreleme seçenekleri:

- Asansör tipi.
- İl ve ilçe.
- Uygunluk durumu.
- Bakım durumu.
- Aktif veya pasif kayıt durumu.

Asansör tiplerinde elektrikli ve hidrolik seçeneklerini destekle.

Uygunluk durumları:

- Uygun.
- Şartlı uygun.
- Uygun değil.
- Değerlendirilmedi.

Bakım durumları:

- Güncel.
- Yaklaşan.
- Gecikmiş.

Filtreleri temizleme işlemi bulunmalıdır.

Asansör tablosunda aşağıdaki bilgiler gösterilmelidir:

- Asansör kodu.
- Bina ve konum bilgileri.
- Marka ve model.
- Asansör tipi.
- Kilogram ve kişi kapasitesi.
- Son bakım tarihi.
- Sonraki bakım tarihi.
- Uygunluk durumu.
- İlgili işlem seçenekleri.

Uygunluk durumlarını anlaşılır renkli rozetlerle göster.

Tablo sıralama ve sayfalama işlemlerini desteklemelidir.

Varsayılan sayfa boyutu 10 kayıt olmalıdır.

Arama veya filtreleme sonucunda kayıt bulunmadığında uygun boş durum ekranı göster.

Bu aşamada backend henüz geliştirilmediği için ayrı bir örnek veri dosyası kullanılabilir.

Arama, filtreleme, sıralama ve sayfalama işlemleri örnek veriler üzerinde gerçekten çalışmalıdır.

Önerilen bileşenler:

- AsansorYonetimiSayfasi
- AsansorIstatistikleri
- AsansorFiltreleri
- AsansorTablosu
- UygunlukDurumuRozeti
- Sayfalama

Mevcut frontend katmanlı mimarisini koru.

State, filtreleme, sıralama ve sayfalama mantıklarını kısa Türkçe yorumlarla açıkla.

İleride Selenium testlerinde kullanılabilecek anlamlı data-testid değerleri ekle.

Frontend build işlemini doğrula.

Bu aşamada asansör backend ve veritabanı geliştirmelerini gerçekleştirme.

Not: Stitch tasarım promptu ve görselleri kullanıcı tarafından ayrıca arşivlenecektir.
