# PDD-039-B – Arıza Yönetimi Veritabanı Altyapısı

[Prompt](../prompts/039-B-ariza-veritabani-altyapisi.md) · 2026-12-23 · B tamamlandı · PDD-039 açık

[V10](../../backend/src/main/resources/db/migration/V10__ariza_yonetimi_tablolari.sql) iki tablo, şirket kapsamlı FK’ler, durum ve zaman kontrolleri, indeksler ve otomatik işlem geçmişi ekledi. Arıza numarası sistem genelinde benzersizdir. Bildirim kaynağı zorunlu serbest metindir. Atamada TEKNISYEN rolü aranır. Fiziksel silme tüm arızalar için engellenir. Asansör uygunluğu değişmez.

Ariza ve salt okunur ArizaIslemi entity sınıfları ile dört enum eklendi. Güncellemede uygulama güncelleyen kullanıcıyı sağlamalıdır. Geçmiş satırını tetikleyici yazar.

Boş ve izole PostgreSQL 17 kümesinde Flyway migrate ve validate 10 migration için başarılı oldu. Geçici küme kapatıldı ve temizlendi. Backend için mvn.cmd -o compile başarılı. Örnek kayıt eklenmedi, iş kuralları veriyle sınanmadı. Birim testleri ve uygulama sunucuları çalıştırılmadı. V1–V9 ve gerçek veritabanı değiştirilmedi.
