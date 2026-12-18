# PDD-008 – Spring Security ve JWT Kimlik Doğrulama

Geriye dönük teknik kayıt · [Prompt](../prompts/008-spring-security-jwt-kimlik-dogrulama.md)

**Amaç** — LiftSafe projesinin backend kimlik doğrulama ve yetkilendirme altyapısını geliştir.

**Mevcut kanıt** — BCrypt, imzalı JWT ve rol kuralları tanımlı.

**Kaynaklar** — [GuvenlikYapilandirmasi.java](../../backend/src/main/java/com/liftsafe/config/GuvenlikYapilandirmasi.java), [KimlikDogrulamaServisi.java](../../backend/src/main/java/com/liftsafe/service/KimlikDogrulamaServisi.java)

**Doğrulama** — Kaynak incelemesiyle sınırlı. Gerçek HTTP güvenlik zinciri doğrulanmadı.
