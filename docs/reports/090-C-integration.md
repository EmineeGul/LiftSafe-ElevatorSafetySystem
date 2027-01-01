# PDD-090-C · YDG entegrasyon testleri

2027-01-01 · [Ortak istek](../prompts/090-CD-testler.md) · [Selenium raporu](090-D-selenium.md)

**60/60 test geçti.** Önceki 128 çalıştırmadan 69’u çıkarıldı. Profil fotoğrafı silme için bir test eklendi. Üç sınıfın Surefire XML sonuçları güncel 60 metotla birebir eşleşti. Devre dışı bırakma veya sayı azaltmak için birleştirme yapılmadı.

| Ölçüm | Önce | Sonra | Fark |
|---|---:|---:|---:|
| Geçen | 128/128 | 60/60 | −68 |
| Hata, başarısız, atlanan | 0 | 0 | 0 |
| Satır | 3523/6281 (%56,09) | 2575/6281 (%41,00) | -948 (-15,09 puan) |
| Dal | 1786/4684 (%38,13) | 1170/4684 (%24,98) | -616 (-13,15 puan) |

**Betik sonucu** ilk koşuda 0, son koşuda 1 oldu. Maven testleri ve JaCoCo raporu iki koşuda da başarıyla tamamlandı. [integration.ps1](../../backend/integration.ps1#L97) son adımda 118 alt sınırı nedeniyle 60 sonucunu reddetti. CI’nın 128 şartı da karşılanmıyor. Eşikler aynı kaldı.

## Uygulama ve risk

- LiftSafeIT gerçek Spring bağlamı, MockMvc, servisler ve PostgreSQL kullanır. Her işlemli test için iki şirket ve ayrı kullanıcılar hazırlanır. Profil güncellemesinde önbellek temizlenip gerçek KullaniciRepository üzerinden ad okunur. Hatalı e-postada eski değer korunur. Silme örneğinde diğer şirketin profil fotoğrafı yerinde kalır.
- Kullanıcı oluşturma, mükerrer istek, listeleme, yabancı şirkette 404, pasifleştirme, bakım başlatma, müdahale taslağı ve denetim şablonu seçildi. JWT imzası, eski oturum, yetki yükseltme, yabancı belgeler, eşzamanlı ödeme ve geri alma kontrolleri korundu.
- FinansIT ve Pdd044MigrationIT içinde özel şema, Flyway ve eşzamanlı işlem düzeni kaldı. Bunlar ileri düzey örneklerdir. Yardımcıların bir kısmı aynı oturumla istek göndermek ve durum kodu denetlemek için gereklidir.
- Rapor biçimleri, zaman ve kota sınırları, sözleşme fiyatları, bazı dosya kontrolleri, izleme ve denetim ayrıntıları artık daha az sınanıyor. Örneğin temel asansör detayının olumlu HTTP testi çıktı. Tarayıcıda oluşturma sonrası detay açılışı kontrol ediliyor. Belge yükleme türlerinin tümü bu katmanda karşılanmıyor.

## Doğrulama

İki kez `backend/integration.ps1 -Coverage` çalıştırıldı. Her koşu yalnız o koşuya ait geçici PostgreSQL 17 kümesi ve pdd044_test veritabanını kullandı. Flyway yalnızca izole ortamda çalıştı. Spring MockMvc gerçek HTTP portu açmadı. Sunucu durdurma ve geçici dizin temizliği betiğin finally bölümünde çalıştı. Yerel kanıtlar backend/target altında 090c-before ve 090c-after önekli log ve XML dosyalarıdır. Yüzdeler yalnız entegrasyon oturumuna aittir. Birim ve Python testleri çalıştırılmadı.

## Senaryo kaydı

Eski metotlar solda, kalan testlerin kaynak bağlantıları sağda. Çıkarılan satırlar artık bağımsız doğrulama sağlamıyor. Yeni test ayrı gösterildi.

### FinansIT · 8 → 6

| Önceki metot | Adet | Güncel durum |
|---|---:|---|
| v34TahsilatiKorunurVeGecisTekrarlanabilir | 1 | Çıkarıldı |
| dekontYuklemeRetVeSirketSiniri | 1 | [dekontYuklemeRetVeSirketSiniri](../../backend/src/test/java/com/liftsafe/integration/FinansIT.java#L120) |
| kismiOdemeLimitVeAudit | 1 | [kismiOdemeLimitVeAudit](../../backend/src/test/java/com/liftsafe/integration/FinansIT.java#L142) |
| iadeOnayRetVeHariciTeyit | 1 | Çıkarıldı |
| kismiVeTamIadeMukkerrerReferans | 1 | [kismiVeTamIadeMukkerrerReferans](../../backend/src/test/java/com/liftsafe/integration/FinansIT.java#L158) |
| duzeltmeVeIptalGecmisiKorur | 1 | [duzeltmeVeIptalGecmisiKorur](../../backend/src/test/java/com/liftsafe/integration/FinansIT.java#L176) |
| auditTekrariTumYazimiGeriAlir | 1 | [auditTekrariTumYazimiGeriAlir](../../backend/src/test/java/com/liftsafe/integration/FinansIT.java#L191) |
| eszamanliTahsilattaBakiyeAsilamaz | 1 | [eszamanliTahsilattaBakiyeAsilamaz](../../backend/src/test/java/com/liftsafe/integration/FinansIT.java#L201) |

### LiftSafeIT · 118 → 52

| Önceki metot | Adet | Güncel durum |
|---|---:|---|
| belgeKotaVeAbonelikAyniSirketeBaglanir | 1 | [belgeKotaVeAbonelikAyniSirketeBaglanir](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L130) |
| yeniSirketRolVePaketSiniri | 1 | Çıkarıldı |
| donemFinansVeDogrulanmamisOdeme | 1 | Çıkarıldı |
| yeniSirketTekrarKodParolaVeDenetim | 1 | Çıkarıldı |
| gecersizBelgeGercekTransactionGeriAlir | 1 | [gecersizBelgeGercekTransactionGeriAlir](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L148) |
| izlemeRolVeGizlilik | 1 | [izlemeRolVeGizlilik](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L181) |
| izlemePostgresFlyway | 1 | Çıkarıldı |
| izlemeSaglikVeJvm | 1 | Çıkarıldı |
| ayarYetkisiVeZorunluKurallar | 1 | [ayarYetkisiVeZorunluKurallar](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L206) |
| v38V39KalicilikSurumVeVarsayilanlar | 1 | Çıkarıldı |
| acikOnayVeYenidenDogrulama | 1 | Çıkarıldı |
| auditCakismasiGercekKaydiGeriAlir | 1 | [auditCakismasiGercekKaydiGeriAlir](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L226) |
| ilkParolaVeJwtSuresi | 1 | [ilkParolaVeJwtSuresi](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L242) |
| hesapKilidiSuresiVeSirketIzolasyonu | 1 | [hesapKilidiSuresiVeSirketIzolasyonu](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L260) |
| fiyatDegisimiPolitikasi | 1 | Çıkarıldı |
| faturaPolitikasi | 1 | Çıkarıldı |
| denetimPlanlamaSiniri | 1 | Çıkarıldı |
| bildirimVeDosyaPolitikasi | 1 | Çıkarıldı |
| bakimModundaKritikKayitlarKorunur | 1 | Çıkarıldı |
| platformRolSiniri | 1 | [platformRolSiniri](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L277) |
| platformKotaVeAylikDagilim | 1 | Çıkarıldı |
| ikinciSayfaVeTamFiltreliCsv | 1 | Çıkarıldı |
| durumGecmisiVeOturumIzolasyonu | 1 | [durumGecmisiVeOturumIzolasyonu](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L295) |
| kotaEsikleriVeLimitsizSirket | 1 | Çıkarıldı |
| kritikArizaVeKendiSirketiEngeli | 1 | [kritikArizaVeKendiSirketiEngeli](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L318) |
| teknikSirketKorunur | 1 | Çıkarıldı |
| sirketYoneticisiPlatformKayitlariniOkuyamazVeYazamaz | 1 | [sirketYoneticisiPlatformKayitlariniOkuyamazVeYazamaz](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L364) |
| detaySirketKapsamiVeKritikSayaclar | 1 | Çıkarıldı |
| tamOnIkiAyVeIstanbulGunSiniri | 1 | Çıkarıldı |
| dahiliNotVeSurumCakismasi | 1 | Çıkarıldı |
| sonYoneticiVeYabanciHesapKorunur | 1 | [sonYoneticiVeYabanciHesapKorunur](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L372) |
| yoneticiEklePasiflestirVeEtkinlestir | 1 | Çıkarıldı |
| parolaSifirlamaOturumuGecersizKilar | 1 | [parolaSifirlamaOturumuGecersizKilar](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L381) |
| abonelikKotaVeOdemeAyrimi | 1 | Çıkarıldı |
| kismiTahsilatVadeSiniriVeFinansIzolasyonu | 1 | Çıkarıldı |
| belgeIndirmeIzolasyonVeIcerikKoruma | 1 | [belgeIndirmeIzolasyonVeIcerikKoruma](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L396) |
| xlsxYalnizSeciliSirketOzeti | 1 | Çıkarıldı |
| abonelikUclariSirketYoneticisineKapali | 1 | [abonelikUclariSirketYoneticisineKapali](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L459) |
| aylikYillikMatrahVeDenemeAyrimi | 1 | Çıkarıldı |
| kendiSirketiVeTeknikKayitKorunur | 1 | Çıkarıldı |
| katalogSurumuSozlesmeyiDegistirmez | 1 | Çıkarıldı |
| aylikDusurmeyiYillikFiyatTersineCeviremez | 1 | Çıkarıldı |
| yillikYukseltmeAylikFiyataBakmaz | 1 | Çıkarıldı |
| kullanimAltinaDusurmeKayitSilmez | 1 | [kullanimAltinaDusurmeKayitSilmez](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L467) |
| askiAcmaVeIptalSirketIleOdemeyiDegistirmez | 1 | Çıkarıldı |
| yenilemeVeUzatmaFiyatiKorur | 1 | Çıkarıldı |
| talepOnayiUygulamadanAyridir | 1 | Çıkarıldı |
| yabanciTalepVeReddedilenTalepUygulanamaz | 1 | [yabanciTalepVeReddedilenTalepUygulanamaz](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L484) |
| finansYetkiVeBelgeIzolasyonu | 1 | [finansYetkiVeBelgeIzolasyonu](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L503) |
| mrrFaturaVeTahsilatAyriKalir | 1 | Çıkarıldı |
| faturaMultipartVergiVePdf | 1 | Çıkarıldı |
| sekizRaporUcBicimdeOkunur | 1 | Çıkarıldı |
| merkeziYetki068 | 1 | [merkeziYonetimYetkiIster](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L529) |
| tekilSirketKaydi068 | 1 | Çıkarıldı |
| tekPlatformYoneticisi068 | 1 | Çıkarıldı |
| doluKota068 | 1 | Çıkarıldı |
| rolOturumVeMuhur068 | 1 | [rolDegisinceEskiOturumKapanir](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L543) |
| sonYonetici068 | 1 | Çıkarıldı |
| yetkiYukseltme068 | 1 | [yetkiYukseltmeEngellenir](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L558) |
| aktifGorev068 | 1 | Çıkarıldı |
| eskiSurum068 | 1 | [eskiSurumleKayitDegismez](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L565) |
| yenidenDogrulama068 | 1 | Çıkarıldı |
| migrations | 1 | Çıkarıldı |
| session | 1 | Çıkarıldı |
| wrongPassword | 1 | Çıkarıldı |
| firstLoginRequiresNewPassword | 1 | [ilkGiristeParolaDegismeli](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L575) |
| repeatedCreationReturnsSameUser | 1 | [tekrarGonderimdeTekKullaniciOlusur](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L588) |
| yetkisizKayit | 1 | [yetkisizKayit](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L608) |
| platformRoluAtanamaz | 1 | [platformRoluAtanamaz](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L614) |
| sirketVeAdresIstekteDegistirilemez | 1 | [sirketVeAdresIstekteDegistirilemez](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L620) |
| sahteFotografReddedilir | 1 | Çıkarıldı |
| belgeYoluTemizlenirVeTeknikPersonelleEslesir | 1 | Çıkarıldı |
| farkliAdlaAyniBelgeKaydiEngeller | 1 | Çıkarıldı |
| eszamanliKayitlar | 1 | [eszamanliKayitlar](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L648) |
| disabled | 1 | [pasifHesapGirisYapamaz](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L681) |
| anonymous | 1 | [oturumsuzProfilOkunamaz](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L686) |
| corruptSignature | 1 | [bozukImzaReddedilir](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L690) |
| technicianCannotManageUsers | 1 | [teknisyenKullaniciYonetemez](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L695) |
| companyUsers | 1 | [listeSadeceKendiSirketiniGosterir](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L699) |
| selfProtection | 1 | [yoneticiKendiniPasifYapamaz](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L711) |
| foreignAccount | 1 | [yabanciHesapBulunamaz](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L715) |
| activeTask | 1 | [aktifGorevPasiflestirmeyiEngeller](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L719) |
| disableIdleUser | 1 | [gorevsizHesapPasifYapilir](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L723) |
| profile | 1 | [profilAdiGuncellenir](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L727) |
| invalidEmail | 1 | [gecersizEpostaReddedilir](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L736) |
| pageSize | 1 | Çıkarıldı |
| mandatoryNotification | 1 | Çıkarıldı |
| lift | 1 | Çıkarıldı |
| Yeni | 0 | [profilFotografiSilinir](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L745) |
| foreignLift | 1 | [yabanciAsansorBulunamaz](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L757) |
| assignedWork | 1 | Çıkarıldı |
| startWork | 1 | [teknisyenBakimiBaslatir](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L762) |
| unassigned | 1 | [atanmayanTeknisyenBakimiBaslatamaz](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L767) |
| fault | 1 | Çıkarıldı |
| foreignFault | 1 | [yabanciArizaBulunamaz](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L772) |
| emptyAction | 1 | Çıkarıldı |
| staleAction | 1 | [eskiSurumleMudahaleYapilamaz](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L777) |
| draft | 1 | [mudahaleTaslakKaydedilir](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L781) |
| checklist | 1 | Çıkarıldı |
| inactiveChecklist | 1 | Çıkarıldı |
| snapshot | 1 | [denetimSablonuKopyalanir](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L798) |
| obsoleteVersion | 1 | Çıkarıldı |
| duplicateCategory | 1 | Çıkarıldı |
| detaySirketVeRolSiniri | 1 | [detaySirketVeRolSiniri](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L804) |
| notYazariVeGecmis | 1 | Çıkarıldı |
| belgeIcerigiVeSahipligi | 1 | [belgeIcerigiVeSahipligi](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L819) |
| istatistikKaynaklariTekilVeGecikmeAyrik | 1 | Çıkarıldı |
| zorunluDegisimVeSifirlama | 1 | Çıkarıldı |
| auditHttpYetki | 1 | [denetimKayitlariYetkiIster](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L842) |
| auditFiltreKpi | 1 | Çıkarıldı |
| auditDetayMaske | 1 | Çıkarıldı |
| auditSaltOkunur | 1 | [denetimKaydiDegistirilemez](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L851) |
| auditRollback | 1 | [geriAlmadaRetKaydiKorunur](../../backend/src/test/java/com/liftsafe/integration/LiftSafeIT.java#L869) |
| auditV40V42Muhru | 1 | Çıkarıldı |
| auditDegismisKayit | 1 | Çıkarıldı |
| auditRapor | 3 | Çıkarıldı |
| auditBinSiniri | 1 | Çıkarıldı |

### Pdd044MigrationIT · 2 → 2

| Önceki metot | Adet | Güncel durum |
|---|---:|---|
| eskiBulguZamaniVeSirketSiniriKorunur | 1 | [eskiBulguZamaniVeSirketSiniriKorunur](../../backend/src/test/java/com/liftsafe/integration/Pdd044MigrationIT.java#L11) |
| eskiSozlesmeKorunurVeAyniSurumuTekYazarDegistirir | 1 | [eskiSozlesmeKorunurVeAyniSurumuTekYazarDegistirir](../../backend/src/test/java/com/liftsafe/integration/Pdd044MigrationIT.java#L102) |

