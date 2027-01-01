# Güvenlik denetimleri · Testler

[Kapsam](base.md) · [Gereksinimler](requirements.md) · [Yetki](authorization.md) · [İş kuralları](business-rules.md) · [Uygulama](implementation.md)

FR-09–10 · [Uygulanan kural](business-rules.md)

[DenetimServisiTest](../../../backend/src/test/java/com/liftsafe/unit/service/DenetimServisiTest.java) · [DenetimPlanlamaServisiTest](../../../backend/src/test/java/com/liftsafe/unit/service/DenetimPlanlamaServisiTest.java) · [DenetimKullaniciE2E](../../../backend/src/e2e/java/com/liftsafe/e2e/DenetimKullaniciE2E.java)

[Ajan eşlemeleri](../../traceability.md#denetim) · 10 kayıt. Test dosyasının varlığı tek başına geçiş kanıtı sağlamaz.

[PDD-046](../../history/README.md#pdd-046) · [DenetimController](../../../backend/src/main/java/com/liftsafe/controller/DenetimController.java) · [DenetimServisiTest](../../../backend/src/test/java/com/liftsafe/unit/service/DenetimServisiTest.java) · [Sonuçlar](../../traceability.md#denetim) · [Dizin](../../README.md)

Genel kabul PARTIAL. [PDD-081-B test raporu](../../../docs/reports/081-B-final.md)

## Kaynakta bulunan örnek senaryolar

- DenetimServisiTest · `yakinPlanlarBugunVeYedinciGunuIcerirIptalleriDislar`, `uyariSayisiTumunuKapsarIlkUcKritikSayisiVeTariheGoreSiralidir`, `tersTarihAraligiAktarimdaDaReddedilir`
- DenetimPlanlamaServisiTest · `teknisyenPlanlamaKilidiBileAlamaz`, `baskaSirketinAsansoruIcinBelgeOkunmaz`, `takvimPersoneliReddederseGorevleriSorgulanmaz`
- DenetimKullaniciE2E · `guvenlikPlani`, `denetciUygunlugu`, `bulguVeKontrolListesi`

## PDD-084

[Modül matrisi](../../traceability.md#denetim) · [Kararlar](../../084-inceleme.md) · İncelenen 96 satır içinde açık kalan kayıt sayısı 3.
