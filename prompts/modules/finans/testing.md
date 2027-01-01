# Finans · Testler

[Kapsam](base.md) · [Gereksinimler](requirements.md) · [Yetki](authorization.md) · [İş kuralları](business-rules.md) · [Uygulama](implementation.md)

Alacak, tahsilat, iade ve rapor · [Uygulanan kural](business-rules.md)

[FinansTest](../../../backend/src/test/java/com/liftsafe/service/FinansTest.java) · [FinansIT](../../../backend/src/test/java/com/liftsafe/integration/FinansIT.java)

[Ajan eşlemeleri](../../traceability.md#finans) · 13 kayıt. Test dosyasının varlığı tek başına geçiş kanıtı sağlamaz.

[PDD-063](../../history/README.md#pdd-063) · [FinansController](../../../backend/src/main/java/com/liftsafe/controller/FinansController.java) · [FinansTest](../../../backend/src/test/java/com/liftsafe/service/FinansTest.java) · [Sonuçlar](../../traceability.md#finans) · [Dizin](../../README.md)

Genel kabul PARTIAL. [PDD-081-B test raporu](../../../docs/reports/081-B-final.md)

## Kaynakta bulunan örnek senaryolar

- FinansTest · `yetkisizFinansErisimiDbOncesindeKesilir`, `yaslandirmaEsikleriVeKuruslar`, `yaklasanVadelerBugunuVeSonGunuIcerir`
- FinansIT · `v34TahsilatiKorunurVeGecisTekrarlanabilir`, `dekontYuklemeRetVeSirketSiniri`, `kismiOdemeLimitVeAudit`

## PDD-084

[Modül matrisi](../../traceability.md#finans) · [Kararlar](../../084-inceleme.md) · İncelenen 96 satır içinde açık kalan kayıt sayısı 0.
