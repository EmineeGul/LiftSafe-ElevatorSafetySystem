# PDD-041-D – Yeni Arıza Kaydı Veritabanı Altyapısı

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Minimum token kullan.



PDD-041-A/B/C tamamlandı. Mevcut V10 migration ve arıza entity sınıflarını incele.

## Görev

Yeni arıza kaydı için eksik veritabanı alanlarını belirle ve gerekiyorsa V11 migration oluştur.



Aşağıdaki bilgilerin saklanmasını destekle:

- Arıza tespit tarihi ve saati.
- Teknik gözlemler, belirtiler ve hata kodu.
- Öncelik gerekçesi.
- Bildirilen çalışma durumu ve güvenlik riski.
- Ek güvenlik bildirimleri.
- Bildirim kaynağı, kişi, iletişim bilgileri ve kanal.
- Planlanan müdahale zamanı ve tahmini süre.
- Ek teknik talimatlar.
- İlişkili bakım kaydı.
- Arıza bildirimi fotoğraf ve belgeleri.

Mevcut alanları tekrar oluşturma. Henüz geliştirilmeyen güvenlik denetimi ilişkisini sahte FK ile kurma.



Tasarımda bulunan Kuyu ve Makine Dairesi kategorisinin mevcut V10 kategorileriyle uyumunu kontrol et. Gerekli değişiklikleri mevcut kayıtları koruyarak yap.

## İş kuralları

- Şirket izolasyonu ve veri bütünlüğünü koru.
- Personel ataması isteğe bağlı olsun.
- Sistem kayıt zamanı ile bildirilen tespit zamanı ayrı tutulsun.
- Personel ataması müdahale başlangıcı sayılmasın.
- Bildirilen güvenlik durumu resmi kullanım uygunluğunu değiştirmesin.
- Arıza bildirim belgeleri gelecekteki müdahale kanıtlarından ayrı tutulsun.
- Mevcut V1–V10 migration dosyalarını değiştirme.
- İlgili JPA entity ve enum sınıflarını güncelle.

## Doğrulama ve sınırlar

İzole PostgreSQL ortamında migration doğrulaması ve backend derlemesi yap.



Yalnızca ilgili dosyaları incele. Sahte veri ekleme. API ve frontend geliştirme. Unit Test çalıştırma. Gerçek veritabanına dokunma. Geçici PostgreSQL süreçlerini kapat.



Git, GitHub, Jenkins, JaCoCo ve AI Agent işlemleri yapma.



Prompt:\
docs/prompts/041-D-yeni-ariza-kaydi-veritabani.md



Rapor:\
docs/reports/041-D-yeni-ariza-kaydi-veritabani-raporu.md



ERD, veri sözlüğü, migration geçmişi ve ilgili indeksleri güncelle.



PDD-041 açık kalsın. Kısa rapor ver ve dur. E aşamasına geçme.
