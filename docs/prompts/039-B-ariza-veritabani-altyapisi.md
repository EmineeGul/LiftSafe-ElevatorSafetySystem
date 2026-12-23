# PDD-039-B – Arıza Yönetimi Veritabanı Altyapısı

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Minimum token kullan.



PDD-039-A tamamlandı. Mevcut V1–V9 migration dosyalarını koru.

## Görev

Arıza yönetimi için V10 Flyway migration oluştur. Mevcut bakım ve asansör veri modellerini referans al.



Arıza kayıtları ve arıza işlem geçmişi için gerekli tabloları oluştur.



Arıza kayıtlarında şu bilgileri destekle:

- Benzersiz arıza numarası, şirket ve asansör ilişkisi.
- Arıza başlığı, açıklaması, türü ve bildirim kaynağı.
- Öncelik, durum ve sorumlu teknik personel.
- Bildirim, gerçek müdahale başlangıcı ve çözüm zamanı.
- Çözüm açıklaması ve iptal gerekçesi.
- Oluşturan, güncelleyen, kayıt zamanları ve optimistic locking sürümü.

Durumlar:

- MUDAHALE_BEKLIYOR
- MUDAHALE_EDILIYOR
- COZUMLENDI
- IPTAL_EDILDI

Öncelikler: DUSUK, NORMAL, YUKSEK, KRITIK.



Arıza türleri:

- Kapı ve Kabin Sistemleri
- Elektrik ve Kontrol Sistemleri
- Mekanik Sistemler
- Tahrik ve Fren Sistemleri
- Acil Durum Sistemleri
- Diğer

## İş kuralları

- Yeni kayıt varsayılan olarak müdahale bekliyor durumunda oluşturulmalı.
- Personel ataması müdahale başlangıcı sayılmamalı.
- Kritik öncelik ve gecikme ayrı bir arıza durumu olmamalı.
- Şirketler arası ilişkileri engelle.
- Gerekli FK, UNIQUE, CHECK ve sorgu indekslerini oluştur.
- İşlem geçmişini koru.
- İptal edilen kayıtları fiziksel olarak silme.
- Arıza çözümü asansör uygunluğunu otomatik değiştirmemeli.
- Sahte kayıt ekleme.

İlgili JPA entity ve enum sınıflarını oluştur. Lombok kullanma.

## Doğrulama ve sınırlar

- İzole PostgreSQL ortamında V1–V10 migration doğrulaması yap.
- Backend derlemesini doğrula.
- Mevcut migration dosyalarını değiştirme.
- Yalnızca ilgili dosyaları incele.
- Controller, servis ve listeleme API'si geliştirme.
- Frontend kodunu değiştirme.
- Unit Test yazma veya 326 testi çalıştırma.
- Gerçek veritabanına dokunma.
- Uygulama sunucularını başlatma.
- Geçici PostgreSQL süreçlerini iş sonunda kapat.
- Git, GitHub ve Jenkins işlemleri yapma.

Prompt:



docs/prompts/039-B-ariza-veritabani-altyapisi.md



Rapor:



docs/reports/039-B-ariza-veritabani-altyapisi-raporu.md



İlgili indeksleri, ERD, veri sözlüğü ve migration geçmişini güncelle.



PDD-039 açık kalsın. Kısa sonuç raporu ver ve dur. C aşamasına geçme.
