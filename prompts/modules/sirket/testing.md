# Şirket yönetimi · Testler

[Kapsam](base.md) · [Gereksinimler](requirements.md) · [Yetki](authorization.md) · [İş kuralları](business-rules.md) · [Uygulama](implementation.md)

Şirket oluşturma, detay, durum ve güvenlik · [Uygulanan kural](business-rules.md)

[PlatformSirketTest](../../../backend/src/test/java/com/liftsafe/unit/service/PlatformSirketTest.java) · [YeniSirketTest](../../../backend/src/test/java/com/liftsafe/unit/service/YeniSirketTest.java) · [PlatformE2E](../../../backend/src/e2e/java/com/liftsafe/e2e/PlatformE2E.java)

[Ajan eşlemeleri](../../traceability.md#sirket) · 23 kayıt. Test dosyasının varlığı tek başına geçiş kanıtı sağlamaz.

[PDD-059](../../history/README.md#pdd-059) · [PlatformSirketController](../../../backend/src/main/java/com/liftsafe/controller/PlatformSirketController.java) · [PlatformSirketTest](../../../backend/src/test/java/com/liftsafe/unit/service/PlatformSirketTest.java) · [Sonuçlar](../../traceability.md#sirket) · [Dizin](../../README.md)

Genel kabul PARTIAL. [PDD-081-B test raporu](../../../docs/reports/081-B-final.md)

## Kaynakta bulunan örnek senaryolar

- YeniSirketTest · `gecerliPdfBelgeOlabilirAmaLogoOlamaz`, `sirketYetkisiDosyaOkumayaYetmez`, `logoBoyutuIceriktenOnceSinirlanir`
- PlatformE2E · `genelBakis`, `sirketVeIlkYonetici`, `detayKotalari`
