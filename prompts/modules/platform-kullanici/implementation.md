# Platform kullanıcıları · Uygulama

[Kapsam](base.md) · [Gereksinimler](requirements.md) · [Yetki](authorization.md) · [İş kuralları](business-rules.md) · [Testler](testing.md)

Merkezi hesap arama, kayıt, detay ve düzenleme · [Uygulanan kural](business-rules.md)

Ekran · [PlatformKullaniciFormu](../../../frontend/src/components/PlatformKullaniciFormu.jsx) · [PlatformKullanicilari](../../../frontend/src/pages/PlatformKullanicilari.jsx)

HTTP · [PlatformKullaniciController](../../../backend/src/main/java/com/liftsafe/controller/PlatformKullaniciController.java)

Servis bağlantıları · [ArizaAktarimi](../../../backend/src/main/java/com/liftsafe/service/ArizaAktarimi.java) · [PlatformHesapServisi](../../../backend/src/main/java/com/liftsafe/service/PlatformHesapServisi.java) · [PlatformHesapYonetimi](../../../backend/src/main/java/com/liftsafe/service/PlatformHesapYonetimi.java) · [PlatformKullaniciDetayi](../../../backend/src/main/java/com/liftsafe/service/PlatformKullaniciDetayi.java) · [PlatformKullaniciServisi](../../../backend/src/main/java/com/liftsafe/service/PlatformKullaniciServisi.java)

[PDD-068](../../history/README.md#pdd-068) · [PlatformKullaniciController](../../../backend/src/main/java/com/liftsafe/controller/PlatformKullaniciController.java) · [PlatformE2E](../../../backend/src/e2e/java/com/liftsafe/e2e/PlatformE2E.java) · [Sonuçlar](../../traceability.md#platform-kullanici) · [Dizin](../../README.md)

Genel kabul PARTIAL. [PDD-081-B test raporu](../../../docs/reports/081-B-final.md)

## Controller düzeyindeki yollar

- PlatformKullaniciController · `/api/super-admin/kullanicilar`
