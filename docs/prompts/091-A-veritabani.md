# PDD-091-A — Veritabani Sadelestirme Analizi

LiftSafe public semasinda Flyway haric 59 tablo bulunuyor. Ders kriteri minimum 15 tablo. Amacimiz gereksiz karmasikligi azaltmak, ogrencinin aciklayabilecegi tutarli bir veritabani tasarimi olusturmak.

- 59 tablonun tamamini Flyway, Entity, Repository, Service, Controller, SQL, frontend ve test referanslariyla incele.
- Her tablo icin amac, kullanan modul, FK iliskileri, gercek kullanim ve gereklilik durumunu belirle.
- Kullanilmayan, eski modullerden kalan, mukerrer ve gereksiz ayrilmis tablolari tespit et.
- Audit, islem gecmisi, belge, finans, abonelik ve platform tablolarinda birlestirme olanaklarini incele.
- Bos tabloyu kullanilmayan tablo kabul etme. Yerel ve Docker veritabanlarini ayirt et.
- Tablolari KORU / BIRLESTIRILEBILIR / KALDIRILABILIR / BELIRSIZ olarak siniflandir.
- Onerilen yeni tablo sayisini, kaldirma gerekcelerini, veri kaybi risklerini ve etkilenen kodlari bildir.
- Sirket izolasyonu, yetkilendirme, veri butunlugu ve mevcut islevler korunmali.

Bu asamada yalnizca analiz yap. Kod, tablo, migration ve test degistirme. Git, Jenkins ve deploy islemi yapma.



docs/reports/091-A-veritabani.md, prompt arsivi ve README guncelle. Minimum token kullan.
