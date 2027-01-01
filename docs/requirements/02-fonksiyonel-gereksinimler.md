# Fonksiyonel gereksinimler

| Kimlik | Gereksinim | Kaynak | Durum |
|---|---|---|---|
| FR-16 | Yönetici aktif asansöre teknisyen, zaman, şablon ve referans belgeleriyle bakım planlayabilir. | [PDD-031](../prompts/031-yeni-bakim-planlama-modulu.md) | Geliştirildi |
| FR-18 | Şirket yöneticisi başlatılmamış planın bilgilerini, zamanını, teknisyenini, kapsamını ve referans belgelerini karşılaştırıp onayla günceller. | [PDD-037](../reports/037-bakim-duzenleme-modulu-raporu.md) · [Kabul](../reports/037-FGH-bakim-duzenleme-entegrasyonu-ve-kapanis-raporu.md) | Tamamlandı |
| FR-17 | Şirket yöneticisi kendi şirketindeki bakımın detayını, kayıtlı kontrol listesini, referans belgelerini ve filtrelenebilir işlem geçmişini salt okunur görüntüler. | [PDD-033](../reports/033-bakim-detay-modulu-raporu.md) | Geliştirildi |
| FR-01 | E-posta ve parola ile giriş, oturum bilgisi | PDD-006 · PDD-008 · PDD-009 · PDD-013 | Geliştirildi |
| FR-02 | Şirket paneli ve istatistikler | PDD-011 · PDD-015 | Kısmen geliştirildi |
| FR-03 | Asansör ekleme, filtreleme ve sayfalama | PDD-012 · PDD-014 · PDD-015 · PDD-016 | Geliştirildi |
| FR-04 | Detay ve filtreli işlem geçmişi | PDD-018 · PDD-021 | Geliştirildi |
| FR-05 | Asansör düzenleme ve teknisyen atama | PDD-020 · PDD-021 | Geliştirildi |
| FR-06 | Fotoğraf ve teknik belge yönetimi | PDD-015 · PDD-018 · PDD-020 · PDD-021 | Geliştirildi |
| FR-07 | Bakım yönetimi | PDD-011 · PDD-018 · PDD-029 | Kısmen geliştirildi. Listeleme hazır |
| FR-15 | Bakım listesi, filtreler, yaklaşan işler, sayaçlar ve altı aylık grafik | PDD-029 | Geliştirildi |
| FR-08 | Arıza yönetimi | PDD-011 | Planlandı |
| FR-09 | Güvenlik denetimleri | PDD-011 · PDD-018 | Planlandı |
| FR-10 | Uygunluk değerlendirmesi | PDD-012 · PDD-018 · PDD-092-B | Birim testleri geçti |
| FR-11 | Şirket yöneticisi gerekçe ile arşivler. Kod korunur ve operasyon sayaçları arşivi dışlar. | [PDD-027](../prompts/027-asansor-arsivleme-geri-yukleme-ve-silme.md) | Geliştirildi |
| FR-12 | Arşivde arama, filtre, sıralama, sayfalama ve salt okunur dosya ve geçmiş erişimi | [PDD-027](../prompts/027-asansor-arsivleme-geri-yukleme-ve-silme.md) | Geliştirildi |
| FR-13 | Aynı kimlikle önceki duruma dönüş, geçmiş kaydı ve güvenlik uyarısı | [PDD-027](../prompts/027-asansor-arsivleme-geri-yukleme-ve-silme.md) | Geliştirildi |
| FR-14 | Sabit saklama tarihi, kod, gerekçe, onay, ilişki ve saklama kontrolleri | [PDD-027](../prompts/027-asansor-arsivleme-geri-yukleme-ve-silme.md) | Kısmen geliştirildi. Fiziksel silme engelli |

Durumlar [matriste](05-izlenebilirlik-matrisi.md) açıklanır.

## PDD-039 · Arıza Yönetimi

AR-01 Şirket yöneticisi kendi arızalarını arar, filtreler, sıralar ve sayfalar. AR-02 Sayaçları, grafik ve süreleri inceler. AR-03 Filtrelenmiş tüm kayıtları sıralamayı koruyarak XLSX, CSV veya PDF olarak indirir. AR-04 Kritik açık kayıtları ve atanmamış personeli görür, hızlı filtreyi uygular.
