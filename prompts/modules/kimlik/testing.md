# Kimlik ve oturum · Testler

[Kapsam](base.md) · [Gereksinimler](requirements.md) · [Yetki](authorization.md) · [İş kuralları](business-rules.md) · [Uygulama](implementation.md)

FR-01, NFR-01, BR-01 · [Uygulanan kural](business-rules.md)

[KimlikDogrulamaServisiTest](../../../backend/src/test/java/com/liftsafe/unit/service/KimlikDogrulamaServisiTest.java) · [GirisE2E](../../../backend/src/e2e/java/com/liftsafe/e2e/GirisE2E.java)

[Ajan eşlemeleri](../../traceability.md#kimlik) · 32 kayıt. Test dosyasının varlığı tek başına geçiş kanıtı sağlamaz.

[PDD-008](../../history/README.md#pdd-008) · [KimlikDogrulamaController](../../../backend/src/main/java/com/liftsafe/controller/KimlikDogrulamaController.java) · [KimlikDogrulamaServisiTest](../../../backend/src/test/java/com/liftsafe/unit/service/KimlikDogrulamaServisiTest.java) · [Sonuçlar](../../traceability.md#kimlik) · [Dizin](../../README.md)

Genel kabul PARTIAL. [PDD-081-B test raporu](../../../docs/reports/081-B-final.md)

## Kaynakta bulunan örnek senaryolar

- KimlikDogrulamaServisiTest · `zorunluDegisimEskiOturumuDaEngeller`, `geciciParolaYenidenKullanilamaz`, `yeniParolaBaytSiniriniAsamaz`
- GirisE2E · `oturumSuresiDolar`, `teknisyenAsansorYonetemez`, `pasifHesapReddedilir`

## PDD-084

[Modül matrisi](../../traceability.md#kimlik) · [Kararlar](../../084-inceleme.md) · İncelenen 96 satır içinde açık kalan kayıt sayısı 5.
