# Şirket yönetimi · Uygulama

[Kapsam](base.md) · [Gereksinimler](requirements.md) · [Yetki](authorization.md) · [İş kuralları](business-rules.md) · [Testler](testing.md)

Şirket oluşturma, detay, durum ve güvenlik · [Uygulanan kural](business-rules.md)

Ekran · [SirketDetayi](../../../frontend/src/pages/SirketDetayi.jsx) · [SirketYonetimi](../../../frontend/src/pages/SirketYonetimi.jsx) · [YeniSirket](../../../frontend/src/pages/YeniSirket.jsx)

HTTP · [PlatformSirketController](../../../backend/src/main/java/com/liftsafe/controller/PlatformSirketController.java) · [SirketIslemController](../../../backend/src/main/java/com/liftsafe/controller/SirketIslemController.java) · [YeniSirketController](../../../backend/src/main/java/com/liftsafe/controller/YeniSirketController.java)

Servis bağlantıları · [ArizaAktarimi](../../../backend/src/main/java/com/liftsafe/service/ArizaAktarimi.java) · [PlatformSirketServisi](../../../backend/src/main/java/com/liftsafe/service/PlatformSirketServisi.java) · [SirketAyarServisi](../../../backend/src/main/java/com/liftsafe/service/SirketAyarServisi.java) · [SirketDurumServisi](../../../backend/src/main/java/com/liftsafe/service/SirketDurumServisi.java) · [SirketIslemServisi](../../../backend/src/main/java/com/liftsafe/service/SirketIslemServisi.java) · [SirketListeServisi](../../../backend/src/main/java/com/liftsafe/service/SirketListeServisi.java) · [YeniSirketServisi](../../../backend/src/main/java/com/liftsafe/service/YeniSirketServisi.java)

[PDD-059](../../history/README.md#pdd-059) · [PlatformSirketController](../../../backend/src/main/java/com/liftsafe/controller/PlatformSirketController.java) · [PlatformSirketTest](../../../backend/src/test/java/com/liftsafe/unit/service/PlatformSirketTest.java) · [Sonuçlar](../../traceability.md#sirket) · [Dizin](../../README.md)

Genel kabul PARTIAL. [PDD-081-B test raporu](../../../docs/reports/081-B-final.md)

## Controller düzeyindeki yollar

- PlatformSirketController · `/api/super-admin/sirketler`
- SirketIslemController · `/api/super-admin/sirketler/{id}`
- YeniSirketController · `/api/super-admin/sirketler/yeni`
