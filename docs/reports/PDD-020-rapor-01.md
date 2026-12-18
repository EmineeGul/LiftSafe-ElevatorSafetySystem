# PDD-020 – Asansör Bilgilerini Düzenleme Modülü

Geriye dönük teknik kayıt · [Prompt](../prompts/020-asansor-bilgilerini-duzenleme-modulu.md)

**Amaç** — LiftSafe şirket yöneticisi panelinde Asansör Bilgilerini Düzenleme modülünü frontend, backend ve veritabanı katmanlarıyla birlikte geliştir.

**Mevcut kanıt** — Düzenleme formu, değişiklik takibi ve sürüm alanı mevcut.

**Kaynaklar** — [AsansorDuzenlemeSayfasi.jsx](../../frontend/src/pages/AsansorDuzenlemeSayfasi.jsx), [AsansorDegisiklikleri.java](../../backend/src/main/java/com/liftsafe/service/AsansorDegisiklikleri.java), [V4__asansor_duzenleme.sql](../../backend/src/main/resources/db/migration/V4__asansor_duzenleme.sql)

**Doğrulama** — Kaynak incelemesiyle sınırlı. Eşzamanlı yazma davranışı doğrulanmadı.
