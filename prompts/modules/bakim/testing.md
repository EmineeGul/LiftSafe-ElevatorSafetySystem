# Bakım · Testler

[Kapsam](base.md) · [Gereksinimler](requirements.md) · [Yetki](authorization.md) · [İş kuralları](business-rules.md) · [Uygulama](implementation.md)

FR-07, FR-15–18, BR-07–08, DR-05–06 · [Uygulanan kural](business-rules.md)

[BakimServisiTest](../../../backend/src/test/java/com/liftsafe/unit/service/BakimServisiTest.java) · [BakimPlanlamaServisiTest](../../../backend/src/test/java/com/liftsafe/unit/service/BakimPlanlamaServisiTest.java) · [BakimGerceklestirmeTest](../../../backend/src/test/java/com/liftsafe/unit/service/BakimGerceklestirmeTest.java) · [BakimArizaE2E](../../../backend/src/e2e/java/com/liftsafe/e2e/BakimArizaE2E.java)

[Ajan eşlemeleri](../../traceability.md#bakim) · 60 kayıt. Test dosyasının varlığı tek başına geçiş kanıtı sağlamaz.

[PDD-029](../../history/README.md#pdd-029) · [BakimBulguController](../../../backend/src/main/java/com/liftsafe/controller/BakimBulguController.java) · [BakimServisiTest](../../../backend/src/test/java/com/liftsafe/unit/service/BakimServisiTest.java) · [Sonuçlar](../../traceability.md#bakim) · [Dizin](../../README.md)

Genel kabul PARTIAL. [PDD-081-B test raporu](../../../docs/reports/081-B-final.md)

## Kaynakta bulunan örnek senaryolar

- BakimServisiTest · `oturumKapsaminiKorur`, `birlesikFiltreleriKabulEder`, `detayBelgeVeGecmisiYetkisizOkutmaz`
- BakimPlanlamaServisiTest · `duzelticiBakimPlanlar`, `sirketKimligiGerekir`, `bitisikGorevleriAyirir`
- BakimGerceklestirmeTest · `atananTeknisyenBirKezBaslatir`, `rolAtamaVeSirketSiniriniKorur`, `tamamlanmisBakimdaKontrolVeKanitDegismez`
- BakimArizaE2E · `talimatliPlan`, `planDuzenle`, `personelCakismasi`
