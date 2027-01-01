# Arıza ve müdahale · Testler

[Kapsam](base.md) · [Gereksinimler](requirements.md) · [Yetki](authorization.md) · [İş kuralları](business-rules.md) · [Uygulama](implementation.md)

FR-08, AR-01–04 · [Uygulanan kural](business-rules.md)

[Pdd040ArizaTest](../../../backend/src/test/java/com/liftsafe/unit/service/Pdd040ArizaTest.java) · [Pdd042ArizaKaydiTest](../../../backend/src/test/java/com/liftsafe/unit/service/Pdd042ArizaKaydiTest.java) · [Pdd044MudahaleTest](../../../backend/src/test/java/com/liftsafe/unit/service/Pdd044MudahaleTest.java) · [ArizaDuzenlemeServisiTest](../../../backend/src/test/java/com/liftsafe/unit/service/ArizaDuzenlemeServisiTest.java)

[Ajan eşlemeleri](../../traceability.md#ariza) · 28 kayıt. Test dosyasının varlığı tek başına geçiş kanıtı sağlamaz.

[PDD-039](../../history/README.md#pdd-039) · [ArizaController](../../../backend/src/main/java/com/liftsafe/controller/ArizaController.java) · [Pdd040ArizaTest](../../../backend/src/test/java/com/liftsafe/unit/service/Pdd040ArizaTest.java) · [Sonuçlar](../../traceability.md#ariza) · [Dizin](../../README.md)

Genel kabul PARTIAL. [PDD-081-B test raporu](../../../docs/reports/081-B-final.md)

## Kaynakta bulunan örnek senaryolar

- Pdd040ArizaTest · `yetkisizIstekVeriyeErisemez`, `buyukSayfadaOfsetTasmaz`, `aktarimFiltreleriVeSirayiKorurSayfaSiniriniKaldirir`
- Pdd042ArizaKaydiTest · `zorunluAlanlarVePersonelsizBildirim`, `atamaMudahaleBaslatmazVeRiskBildirimiAsansoreYazilmaz`, `teknisyenKayitAcamazVeBildirimDosyasiOkuyamaz`
- Pdd044MudahaleTest · `oncekiMudahaleninAcikKritikBulgusuDaKapanisiEngeller`, `gerekceliBasarisizKontrolBileCozumuEngeller`, `kapananKritikBulguVeBasariliKontrolCozumeIzinVerir`
- ArizaDuzenlemeServisiTest · `bekleyenKayittaIslemVarsaAsansorDegistirilemez`, `kritikOnceligeGecisGerekceIster`, `yenidenAtamaIcinGenelGerekceYetmez`

## PDD-084

[Modül matrisi](../../traceability.md#ariza) · [Kararlar](../../084-inceleme.md) · İncelenen 96 satır içinde açık kalan kayıt sayısı 2.
