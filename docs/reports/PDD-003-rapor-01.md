# PDD-003 – Entity Katmanının Oluşturulması

Geriye dönük teknik kayıt · [Prompt](../prompts/003-entity-katmani.md)

**Amaç** — LiftSafe projesinin mevcut PostgreSQL ve Flyway tablolarına uygun Entity sınıflarını oluştur.

**Mevcut kanıt** — Hesap, şirket ve rol ilişkileri Java nesnelerine eşlenmiş.

**Kaynaklar** — [Kullanici.java](../../backend/src/main/java/com/liftsafe/entity/Kullanici.java), [Sirket.java](../../backend/src/main/java/com/liftsafe/entity/Sirket.java), [Rol.java](../../backend/src/main/java/com/liftsafe/entity/Rol.java)

**Doğrulama** — Kaynak incelemesiyle sınırlı. Canlı JPA eşlemesi doğrulanmadı.
