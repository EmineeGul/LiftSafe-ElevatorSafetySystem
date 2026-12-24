# PDD-041-D – Yeni Arıza Kaydı Veritabanı Altyapısı

[Prompt](../prompts/041-D-yeni-ariza-kaydi-veritabani.md) · 2026-12-24 · PDD-041 açık

[V11](../../backend/src/main/resources/db/migration/V11__yeni_ariza_kaydi.sql) ve JPA eşlemeleri [veri sözlüğündeki](../database/03-veri-sozlugu.md) 20 isteğe bağlı alanı ve bildirim dosyalarının üst verilerini ekledi. V10 kategorileri korundu ve Kuyu ve Makine Dairesi eklendi. Mevcut kayıtlar güncellenmedi. Bildirim kaynağı, bildirim zamanı, sistem kayıt zamanı ve isteğe bağlı personel alanları korundu. Tespit ayrı tutulur. Atama müdahaleyi başlatmaz.

Bakım aynı şirket ve asansöre, dosya ve yükleyen aynı şirkete bağlıdır. Bildirim ekleri müdahale kanıtlarından ayrıdır. Resmi uygunluk değişmez. Denetim FK’si eklenmedi.

İlk V11 denemesinde FK söz dizimi hatası geri alındı. Düzeltme sonrası boş PostgreSQL 17 kümesinde Flyway V1–V10 ve ardından V11 uygulandı. 11 migration doğrulandı. mvn.cmd -o compile geçti. Geçici kümeler kapatıldı. Son kümenin PID’si 8160. Uygulama sunucusu başlatılmadı. 8085 ve 5175 boş. Örnek veri, kayıt bazlı sınama ve birim testi yok. Gerçek veritabanı, V1–V10 dosyaları, API ve frontend değişmedi.
