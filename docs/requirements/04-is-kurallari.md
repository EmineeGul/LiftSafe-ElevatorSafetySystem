# İş kuralları

| Kimlik | Gereksinim | Kaynak | Durum |
|---|---|---|---|
| BR-01 | Hesap ve bağlı şirket aktif olmalı, şirket yöneticisinin şirketi bulunmalı | PDD-005 · PDD-008 · PDD-013 | Geliştirildi |
| BR-02 | Kod aynı şirket içinde harf büyüklüğünden bağımsız benzersiz olmalı | PDD-015 · PDD-016 · PDD-020 · PDD-021 | Geliştirildi |
| BR-03 | Üretim yılı, tarih sırası, zorunlu ve sayısal alanlar doğrulanmalı | PDD-014 · PDD-015 · PDD-016 · PDD-020 · PDD-021 | Geliştirildi |
| BR-04 | Eski sürüm reddedilmeli, değişiklik yoksa geçmiş yazılmamalı | PDD-020 · PDD-021 | Geliştirildi |
| BR-05 | En çok 5 fotoğraf ve 25 belge, en fazla bir ana fotoğraf | PDD-015 · PDD-018 · PDD-021 | Geliştirildi |
| BR-07 | Geçmiş plan gününde başlamamış iş gecikir. Açık bakım arşivlemeyi engeller. | PDD-029 | Geliştirildi |
| BR-06 | Yeni asansör değerlendirilmemiş başlamalı | PDD-015 · PDD-016 | Geliştirildi |

Durumlar [matriste](05-izlenebilirlik-matrisi.md) açıklanır.

## [PDD-027](../prompts/027-asansor-arsivleme-geri-yukleme-ve-silme.md) · FR-11–14

Arşiv teknik uygunluktan bağımsızdır. Sadece oturum şirketinin yöneticisi işlem yapar. Diğer nedeni açıklama gerektirir. Arşiv anındaki süre sabit kalır. Sürenin dolması silme izni vermez. Geri yükleme yeni denetim oluşturmaz.

## BR-08 · [PDD-031](../prompts/031-yeni-bakim-planlama-modulu.md) · [Geliştirme raporu](../reports/031-yeni-bakim-planlama-modulu-raporu.md)

Yeni görev için aktif asansör, aktif TEKNISYEN, aynı şirket ve uyumlu ortak şablon gerekir. İstanbul saatinde geçmişe veya ertesi güne taşan plan kabul edilmez. Açık işin başlangıcı yeni bitişten erken ve bitişi yeni başlangıçtan geçse çakışır. V6 saatsiz açık görevinde gün kapalı sayılır. Periyodik yükümlülük ve açık görev tarihi ayrı gösterilir.

## FR-18 · [Bakım düzenleme](../reports/037-bakim-duzenleme-modulu-raporu.md)

Değişiklik yoksa işlem geçmişi ve sürüm değişmez. Tarih, saat, personel veya şablon farkında 1–500 karakterlik gerekçe gerekir. Şablon ayrıca onaylanır. Çakışma sorgusu düzenlenen kaydı dışlar. Teknik çalışma varsa şablon değişmez. Sürüm ve durum denetimi ile belge işlemleri aynı transaction içinde uygulanır.

## PDD-039 · Arıza Yönetimi

Açık kayıtlar müdahale bekleyen ve müdahale edilenlerden oluşur. Kritik öncelik kullanım yasağı doğurmaz. Atama müdahaleyi başlatmaz. Süreler gerçek olay zamanlarından hesaplanır. Bildirim ve çözüm kendi aylarında sayılır. Tanımsız hedef ve tekrar politikaları için değer üretilmez. Geçmiş değiştirilemez. İptal fiziksel silme değildir.
