# Geçmiş yerel test sonuçları

Kaynak — [PDD-022](../prompts/022-gelistirme-raporlari-ve-izlenebilirlik.md) içinde kullanıcının sağladığı geçmiş Codex raporu. Bu görevde test çalıştırılmadı.

1. PDD-013 · Kimlik doğrulama 26/26 başarılı.
2. PDD-016 · 9 yeni testle 35/35 başarılı.
3. PDD-021 · 78 yeni testle 113/113 başarılı.

| Sınıf | Mevcut metot | Geçmiş çalıştırma |
|---|---|---|
| GuvenlikYapilandirmasiTest | 7 | 7 |
| KimlikDogrulamaServisiTest | 8 | 8 |
| KullaniciServisiTest | 11 | 11 |
| AsansorServisiTest | 28 | 30 |
| AsansorDosyaServisiTest | 23 | 35 |
| AsansorGuncellemeIstegiTest | 5 | 14 |
| DosyaBicimiTest | 4 | 8 |

Toplam 86 metot. Son Maven kaydı `Tests run: 113, Failures: 0, Errors: 0, Skipped: 0` · BUILD SUCCESS. %100 test başarısı %100 kod kapsamı anlamına gelmez. JaCoCo yüzdesi ve Jenkins sonucu doğrulanmadı.
