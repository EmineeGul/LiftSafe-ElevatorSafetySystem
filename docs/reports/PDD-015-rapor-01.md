# PDD-015 – Asansör Yönetimi Backend ve Veritabanı Entegrasyonu

Geriye dönük teknik kayıt · [Prompt](../prompts/015-asansor-backend-veritabani-entegrasyonu.md)

**Amaç** — LiftSafe projesinde daha önce geliştirilen Asansör Yönetimi ve Yeni Asansör Ekleme ekranlarını gerçek backend ve PostgreSQL veritabanıyla entegre et.

**Mevcut kanıt** — Liste ve kayıt API’leri için istemci, servis ve şema mevcut.

**Kaynaklar** — [AsansorServisi.js](../../frontend/src/services/AsansorServisi.js), [AsansorController.java](../../backend/src/main/java/com/liftsafe/controller/AsansorController.java), [AsansorServisi.java](../../backend/src/main/java/com/liftsafe/service/AsansorServisi.java), [V2__asansor_yonetimi_tablolari.sql](../../backend/src/main/resources/db/migration/V2__asansor_yonetimi_tablolari.sql)

**Doğrulama** — Kaynak incelemesiyle sınırlı. PostgreSQL üzerinde kalıcılık doğrulanmadı.
