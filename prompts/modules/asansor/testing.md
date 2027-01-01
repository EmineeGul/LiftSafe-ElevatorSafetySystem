# Asansör ve arşiv · Testler

[Kapsam](base.md) · [Gereksinimler](requirements.md) · [Yetki](authorization.md) · [İş kuralları](business-rules.md) · [Uygulama](implementation.md)

FR-03–06, FR-11–14, BR-02–06, DR-02–04 · [Uygulanan kural](business-rules.md)

[AsansorServisiTest](../../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java) · [AsansorArsivServisiTest](../../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivServisiTest.java) · [AsansorDosyaServisiTest](../../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java)

[Ajan eşlemeleri](../../traceability.md#asansor) · 118 kayıt. Test dosyasının varlığı tek başına geçiş kanıtı sağlamaz.

[PDD-012](../../history/README.md#pdd-012) · [AsansorController](../../../backend/src/main/java/com/liftsafe/controller/AsansorController.java) · [AsansorServisiTest](../../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java) · [Sonuçlar](../../traceability.md#asansor) · [Dizin](../../README.md)

Genel kabul PARTIAL. [PDD-081-B test raporu](../../../docs/reports/081-B-final.md)

## Kaynakta bulunan örnek senaryolar

- AsansorServisiTest · `gecerliBilgilerleAsansorOlusturulmali`, `ayniSirketteTekrarEdenKodReddedilmeli`, `farkliSirketlerdeAyniKodKullanilabilmeli`
- AsansorArsivServisiTest · `acikBakimArsiviEngeller`, `tekrarArsivlenemez`, `arsivdeDuzenlemeEngellenir`
- AsansorDosyaServisiTest · `fotografSiniriDahilOlmali`, `ayniAdEskiIcerigiDegistirmemeli`, `belgeTuruDogrulanmali`

## PDD-084

[Modül matrisi](../../traceability.md#asansor) · [Kararlar](../../084-inceleme.md) · İncelenen 96 satır içinde açık kalan kayıt sayısı 14.
