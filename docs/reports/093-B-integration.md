# PDD-093-B · İzole PostgreSQL entegrasyon testleri

2027-01-02 · [Özgün istek](../prompts/093-BC-integration-docker.md) · [Panel ve CI](093-C-docker.md)

Git yasağı nedeniyle geçmiş kaynak kodu okunmadı. [090-C senaryo kaydı](090-C-integration.md) üzerinden yanlış parola, eski ve pasif şablon, çift kategori, abonelik durumları, vade ve iade teyidi güncel API ile yeniden sınandı. 60 mevcut test korundu.

| Ölçüm | Önce | Sonra |
|---|---:|---:|
| Surefire | 60/60 | 103/103 |
| JaCoCo satır | 2565/6385 (%40,17) | 2713/6385 (%42,49) |
| Dal | 1169/4712 (%24,81) | 1245/4712 (%26,42) |
| Komut | 19367/51608 (%37,53) | 20464/51608 (%39,65) |

`backend/integration.ps1 -Coverage` geçici PostgreSQL 17.9 kümesinde çalıştı. İlk genişletilmiş koşuda altı beklenti ve bir veri hazırlığı hatası çıktı. HTTP durumları, veritabanı kısıtları ve aynı işlemde değişmeyen xmin dikkate alındı. Değişmez fatura geçmişi için vadesi bugün olan ayrı bir fatura oluşturuldu. Son koşuda hata, başarısızlık ve atlama yok.

## Ek testlerin izlenebilirliği

| Sınıf ve gereksinim | İlk ve son metot | Adet |
|---|---|---:|
| [LiftSafeIT](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java) giriş ve profil | yanlisParolaOturumAcmaz – sahteResimSaklanmaz | 7 |
| Hesap ve kullanıcı | pasifHesabinEskiOturumunaProfilDonmez – yeniParolaOzetlenerekSaklanir | 7 |
| Asansör ve bakım | ayniSirketinAsansorKoduTekrarlanamaz – baskaSirketBakimiBaslatamaz | 8 |
| Denetim ve arıza | denetimdeEskiSablonReddedilir – gelecektekiMudahaleKaydedilmez | 8 |
| Paket ve abonelik | olmayanPaketBulunamaz – eskiAbonelikSurumuyleIptalEdilemez | 7 |
| [FinansIT](../../backend/src/test/java/com/liftsafe/integration/FinansIT.java) tahsilat, vade ve iade | sifirTutarliOdemeAlinmaz – onayliOdemeIkinciKezDogrulanmaz | 6 |

Pasifleştirilen hesabın önceki oturumuyla profil sorgusu 404 döndü. Bu kontrol tüm oturumların iptal edildiğini kanıtlamaz. Sıfır ve 0,001 tutarlı ödemeleri PostgreSQL kısıtı reddetti.
