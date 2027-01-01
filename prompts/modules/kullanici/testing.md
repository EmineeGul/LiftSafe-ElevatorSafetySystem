# Şirket kullanıcıları · Testler

[Kapsam](base.md) · [Gereksinimler](requirements.md) · [Yetki](authorization.md) · [İş kuralları](business-rules.md) · [Uygulama](implementation.md)

Liste, yeni hesap, detay ve durum değişimi · [Uygulanan kural](business-rules.md)

[KullaniciYonetimiServisiTest](../../../backend/src/test/java/com/liftsafe/unit/service/KullaniciYonetimiServisiTest.java) · [KullaniciEklemeServisiTest](../../../backend/src/test/java/com/liftsafe/unit/service/KullaniciEklemeServisiTest.java)

[Ajan eşlemeleri](../../traceability.md#kullanici) · 28 kayıt. Test dosyasının varlığı tek başına geçiş kanıtı sağlamaz.

[PDD-051](../../history/README.md#pdd-051) · [KullaniciYonetimiController](../../../backend/src/main/java/com/liftsafe/controller/KullaniciYonetimiController.java) · [KullaniciYonetimiServisiTest](../../../backend/src/test/java/com/liftsafe/unit/service/KullaniciYonetimiServisiTest.java) · [Sonuçlar](../../traceability.md#kullanici) · [Dizin](../../README.md)

Genel kabul PARTIAL. [PDD-081-B test raporu](../../../docs/reports/081-B-final.md)

## Kaynakta bulunan örnek senaryolar

- KullaniciYonetimiServisiTest · `teknisyenListeyiOkuyamazVeHesapDegistiremez`, `listeVeAktarimAyniSirketFiltreVeOtuzGunEsiginiKullanir`, `kendiHesabiniDegistiremez`
- KullaniciEklemeServisiTest · `rolKaybiKaydiEngeller`, `parolaTekrariUyusmuyor`, `teknikAlanlarDenetciyeEklenemez`

## PDD-084

[Modül matrisi](../../traceability.md#kullanici) · [Kararlar](../../084-inceleme.md) · İncelenen 96 satır içinde açık kalan kayıt sayısı 4.
