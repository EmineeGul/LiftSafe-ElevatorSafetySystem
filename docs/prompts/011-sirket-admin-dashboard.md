# PDD-011 – Şirket Admin Dashboard Geliştirmesi

- PDD numarası: PDD-011
- Başlık: Şirket Admin Dashboard Geliştirmesi
- Arşivleme türü: Geriye dönük yeniden oluşturulmuş prompt
- Durum: Geçmiş geliştirme
- Geliştirme tarihi: Belirtilmemiş

---

LiftSafe projesinin şirket yöneticisi ana sayfasını geliştir.

Sana verilen Stitch tasarımını referans al.

Bu proje React ve Vite ile geliştirilen bir masaüstü web uygulamasıdır.

Mevcut frontend katmanlı mimarisini koru.

Şirket yöneticisinin bütün ekranlarında kullanılabilecek ortak bir layout oluştur.

Sol menüde aşağıdaki bölümler bulunmalıdır:

- Ana Sayfa
- Asansörler
- Bakım Yönetimi
- Arıza Yönetimi
- Güvenlik Denetimleri
- Uygunluk Değerlendirmesi
- Takvim
- Kullanıcı Yönetimi
- Raporlar
- Ayarlar

Sol menünün alt kısmında oturum açan kullanıcının bilgileri, rolü ve çıkış işlemi bulunmalıdır.

Üst bölümde:

- Breadcrumb navigasyonu.
- Şirket adı.
- Bildirim alanı.
- Kullanıcı profil alanı.

bulunmalıdır.

Dashboard içerisinde:

- Genel istatistik kartları.
- Asansör uygunluk durumu grafiği.
- Bakım ve denetim istatistikleri.
- Hızlı işlemler.
- Güvenlik uyarıları tablosu.
- Yaklaşan işlemler tablosu.
- Son sistem hareketleri.

bulunmalıdır.

Uygunluk durumları için halka grafik kullan.

Bakım ve denetim istatistikleri için karşılaştırmalı sütun grafiği kullan.

Oturum açan kullanıcının ve şirketin bilgilerini mevcut kimlik doğrulama sisteminden al.

Henüz backend modülleri geliştirilmemiş alanlarda geçici örnek veriler kullanılabilir. Bu verileri ayrı dosyalarda tut ve gerçek veritabanı verisi olarak gösterme.

Önerilen bileşenler:

- SirketAdminLayout
- Sidebar
- Header
- DashboardSayfasi
- IstatistikKarti
- UygunlukGrafigi
- BakimDenetimGrafigi
- HizliIslemler
- GuvenlikUyarilariTablosu
- YaklasanIslemlerTablosu
- SonSistemHareketleri

Bütün ekranı tek bir büyük JSX dosyası içerisinde oluşturma.

Ortak bileşenleri sonraki modüllerde tekrar kullanılabilecek şekilde geliştir.

React state, props ve bileşen mantığına ilişkin kısa Türkçe yorumlar ekle.

Mevcut giriş ve JWT mekanizmasını bozma.

Frontend build işlemini doğrula.

Bu aşamada diğer iş modüllerinin backend ve veritabanı geliştirmelerini gerçekleştirme.

Not: Stitch tasarım promptu ve görselleri kullanıcı tarafından ayrıca arşivlenecektir.
