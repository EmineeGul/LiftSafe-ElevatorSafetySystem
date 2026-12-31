# Kimlik ve oturum · İş kuralları

[Kapsam](base.md) · [Gereksinimler](requirements.md) · [Yetki](authorization.md) · [Uygulama](implementation.md) · [Testler](testing.md)

FR-01, NFR-01, BR-01 · Girişte hesap ve şirket etkinliğini kontrol et. Çıkışta oturumu sonlandır.

Kontrol noktaları · [ErisimDenetimi](../../../backend/src/main/java/com/liftsafe/service/ErisimDenetimi.java) · [KimlikDogrulamaServisi](../../../backend/src/main/java/com/liftsafe/service/KimlikDogrulamaServisi.java)

İlgili senaryolar · [KimlikDogrulamaServisiTest](../../../backend/src/test/java/com/liftsafe/unit/service/KimlikDogrulamaServisiTest.java) · [GirisE2E](../../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java)

[PDD-008](../../history/README.md#pdd-008) · [KimlikDogrulamaController](../../../backend/src/main/java/com/liftsafe/controller/KimlikDogrulamaController.java) · [KimlikDogrulamaServisiTest](../../../backend/src/test/java/com/liftsafe/unit/service/KimlikDogrulamaServisiTest.java) · [Sonuçlar](../../traceability.md#kimlik) · [Dizin](../../README.md)

Genel kabul PARTIAL. [PDD-081-B test raporu](../../../docs/reports/081-B-final.md)
