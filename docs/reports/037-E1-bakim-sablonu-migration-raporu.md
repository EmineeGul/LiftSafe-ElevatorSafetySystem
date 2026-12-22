# PDD-037-E1 – Bakım Şablonu Migration Düzenlemesi

[Özgün prompt](../prompts/037-E1-bakim-sablonu-migration.md) · 22.12.2026 · PDD-037 açık

[V9__bakim_sablonu_korumasi.sql](../../backend/src/main/resources/db/migration/V9__bakim_sablonu_korumasi.sql) mevcut tetikleyicinin fonksiyonunu değiştirir. V8 dosyası, tetikleyici bağlantısı ve yeni bakımın maddelerini üreten dal korundu. Migration mevcut satırları değiştirmez.

## İzole PostgreSQL 17.9 doğrulaması

SQL dosyaları psql ile sırayla uygulandı. V8 sonrasında örnek planlar eklendi. V9 öncesi ve sonrası değerlendirme satırlarının özeti eşleşti. V9 sonrasında yeni planda 14 madde oluştu. Başlatılmamış planda geçerli şablon değişikliğiyle 14 boş madde yerine bir madde oluştu.

Devam eden, tamamlanan, iptal edilen, başlatma geçmişi olan, değerlendirilmiş, sürümü artmış, kanıtlı, bulgulu ve taslaklı kayıtlar değişikliği reddetti. Aynı komutta başlatma ve şablon değiştirme ile uyumsuz kimlik de reddedildi. Değerlendirme özeti ve kanıt sayısı korundu.

İki oturumda başlatma işlemi satırı kilitledi. İkinci oturumun kilidi beklediği gözlendi. İlk işlem commit edildikten sonra şablon değişikliği SQLSTATE 23514 ile reddedildi. Durum DEVAM_EDIYOR ve eski şablon korundu.

İlk denemelerde ortam, başlatıcı ve doğrulama betiği sorunları giderildi. Son koşu başarılı. Geçici PostgreSQL süreçleri (34064, 32660, 14664) kapatıldı. Uygulama sunucuları ve birim testleri çalıştırılmadı. Gerçek veritabanına erişilmedi.
