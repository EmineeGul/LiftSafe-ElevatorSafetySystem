# PDD-081-B · Jenkins #75 gereksinim dökümü

[Sınıflandırma ve istisnalar](081-B-final.md) · requirements.json ve gaps.json arşivindeki sıra ve satır numaraları #75 sürümüne aittir. İlk kanıt örnek olarak gösterilir. Boş eşleme işlevin yokluğunu kanıtlamaz.

| Kimlik | Ajan | İnceleme | Kaynak | Kanıt sayısı | İlk kanıt |
|---|---|---|---|---:|---|
| AR-03 | partial | Kısmi kanıt | docs/testing/04-gereksinim-test-izlenebilirligi.md#L95 | 4 | com.liftsafe.unit.service.Pdd040ArizaTest#yetkisizIstekVeriyeErisemez(OturumBilgisi)[1] |
| BR-01 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L35 | 0 | — |
| DR-01 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L42 | 0 | — |
| DR-06 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L12 | 0 | — |
| FR-01 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L13 | 0 | — |
| FR-09 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L22 | 0 | — |
| FR-12 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L25 | 0 | — |
| FR-13 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L26 | 0 | — |
| FR-17 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L9 | 0 | — |
| NFR-01 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L28 | 0 | — |
| NFR-02 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L29 | 0 | — |
| NFR-07 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L33 | 0 | — |
| NFR-08 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L10 | 0 | — |
| PDD-055-E · İlk giriş, pasif hesap | partial | Kısmi kanıt | docs/testing/04-gereksinim-test-izlenebilirligi.md#L199 | 2 | com.liftsafe.integration.LiftSafeIT#disabled |
| PDD-060-E-İlk giriş ve izolasyon | missing | Kanıt yok | docs/testing/04-gereksinim-test-izlenebilirligi.md#L276 | 0 | — |
| PDD-061-H-Chrome, yetki, yönetim ve responsive | missing | Kanıt yok | docs/testing/04-gereksinim-test-izlenebilirligi.md#L291 | 0 | — |
| PDD-062-H-Servis yetkisi, V34 önkoşulu, tarih sınırı | partial | Kısmi kanıt | docs/testing/04-gereksinim-test-izlenebilirligi.md#L300 | 0 | — |
| V-Güvenlik denetimleri | partial | Kısmi kanıt | LiftSafe Vizyon ve Kapsam Belgesi.md#L23 | 0 | — |
| V-Kimlik ve erişim | partial | Kısmi kanıt | LiftSafe Vizyon ve Kapsam Belgesi.md#L19 | 0 | — |
| AR-01 | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L93 | 16 | com.liftsafe.unit.service.Pdd040ArizaTest#filtreSinirlari(int, int, long, long, int)[1] |
| AR-02 | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L94 | 7 | com.liftsafe.unit.service.Pdd040ArizaTest#acikSayisiSurelerVeEksikPolitikalar(long, long, long, long, long, long, BigDecimal, BigDecimal)[1] |
| PDD-041-K | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L102 | 2 | com.liftsafe.unit.service.BakimGuncellemeTest#kendiKaydiniHaricTutupSureyiHesaplar |
| PDD-044-I-migration | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L123 | 1 | com.liftsafe.integration.Pdd044MigrationIT#eskiBulguZamaniVeSirketSiniriKorunur |
| PDD-047-B-role | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L158 | 2 | com.liftsafe.unit.service.DenetimPlanlamaServisiTest#baskaSirketinAsansoruIcinBelgeOkunmaz |
| PDD-054-Arıza ve müdahale | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L188 | 5 | com.liftsafe.integration.LiftSafeIT#draft |
| PDD-054-Asansör ve bakım | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L187 | 5 | com.liftsafe.integration.LiftSafeIT#assignedWork |
| PDD-054-Denetim ve kontrol listesi | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L189 | 5 | com.liftsafe.integration.LiftSafeIT#checklist |
| PDD-054-JWT, giriş, rol | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L184 | 6 | com.liftsafe.integration.LiftSafeIT#anonymous |
| PDD-054-Profil ve ayarlar | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L186 | 4 | com.liftsafe.integration.LiftSafeIT#invalidEmail |
| PDD-054-Şirket ve kullanıcı yönetimi | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L185 | 5 | com.liftsafe.integration.LiftSafeIT#activeTask |
| PDD-055-B · Şirket, roller, BCrypt ve çakışmalar | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L197 | 5 | com.liftsafe.integration.LiftSafeIT#eszamanliKayitlar |
| PDD-056-B · Şirket izolasyonu ve istatistikler | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L207 | 2 | com.liftsafe.integration.LiftSafeIT#detaySirketVeRolSiniri |
| PDD-056-D/E · Belge erişimi, notlar ve hareketler | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L208 | 3 | com.liftsafe.integration.LiftSafeIT#belgeIcerigiVeSahipligi |
| PDD-056-F · Yönetici sınırları ve hesap güvenliği | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L209 | 7 | com.liftsafe.integration.LiftSafeIT#activeTask |
| PDD-057-A-Geçerli hesapla kullanıcı adını göster | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L218 | 1 | com.liftsafe.e2e.GirisE2E#basariliGiris |
| PDD-057-A-Oturumsuz arıza sayfasını engelle ve API için 401 döndür | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L221 | 1 | com.liftsafe.e2e.GirisE2E#yetkisizErisim |
| PDD-057-A-Yanlış parolayı reddet | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L219 | 1 | com.liftsafe.e2e.GirisE2E#hataliGiris |
| PDD-057-A-Çıkışta oturumu kapat | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L220 | 1 | com.liftsafe.e2e.GirisE2E#cikis |
| PDD-057-A-İlk parolayı değiştir, eskiyi reddet ve yeniyi kabul et | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L222 | 1 | com.liftsafe.e2e.GirisE2E#zorunluParola |
| PDD-057-B1-Asansörleri listele, koda göre filtrele ve filtreyi kaldır | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L249 | 1 | com.liftsafe.e2e.GirisE2E#asansorFiltreleme |
| PDD-057-B1-Rol ve geçici parola ile kullanıcı oluştur | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L252 | 1 | com.liftsafe.e2e.GirisE2E#kullaniciOlusturma |
| PDD-057-B1-Seçilen teknisyenin kimliğini detayda doğrula | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L253 | 1 | com.liftsafe.e2e.GirisE2E#kullaniciDetayi |
| PDD-057-C1-11. JWT süresi bitince 401 ve giriş ekranı | verified | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L230 | 1 | com.liftsafe.e2e.GirisE2E#oturumSuresiDolar |
| PDD-057-C1-12. Teknisyenin düzenleme bağlantısı | verified | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L231 | 1 | com.liftsafe.e2e.GirisE2E#teknisyenAsansorYonetemez |
| PDD-057-C1-13. Pasif hesap reddi | verified | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L232 | 1 | com.liftsafe.e2e.GirisE2E#pasifHesapReddedilir |
| PDD-057-C1-14. Başka şirkete ait detay için 404 | verified | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L233 | 1 | com.liftsafe.e2e.GirisE2E#yabanciSirketKaydiGizlenir |
| PDD-057-C1-15. Geçici parola tekrarının reddi ve değişim | verified | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L234 | 1 | com.liftsafe.e2e.GirisE2E#geciciParolaTekrarKullanilamaz |
| PDD-057-C1-16. Asansör oluşturma | verified | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L235 | 1 | com.liftsafe.e2e.GirisE2E#asansorOlusturulur |
| PDD-057-C1-17. Asansör güncelleme | verified | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L236 | 1 | com.liftsafe.e2e.GirisE2E#asansorGuncellenir |
| PDD-057-C1-18. Tekrarlanan kodun reddi | verified | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L237 | 1 | com.liftsafe.e2e.GirisE2E#mukerrerKodReddedilir |
| PDD-057-C1-19. Arşiv listesine taşıma | verified | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L238 | 1 | com.liftsafe.e2e.GirisE2E#asansorArsivlenir |
| PDD-057-C1-20. Teknik belge yükleme | verified | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L239 | 1 | com.liftsafe.e2e.GirisE2E#belgeYuklenir(Path) |
| PDD-059-F-Durum geçişleri, sürüm, oturum ve audit | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L265 | 1 | com.liftsafe.integration.LiftSafeIT#durumGecmisiVeOturumIzolasyonu |
| PDD-059-F-Rol ve şirket sınırı | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L262 | 3 | com.liftsafe.integration.LiftSafeIT#kritikArizaVeKendiSirketiEngeli |
| PDD-060-E-Yetki, paket ve finans | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L273 | 2 | com.liftsafe.integration.LiftSafeIT#donemFinansVeDogrulanmamisOdeme |
| PDD-060-E-Yönetici, tekrar ve audit | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L274 | 1 | com.liftsafe.integration.LiftSafeIT#yeniSirketTekrarKodParolaVeDenetim |
| PDD-061-H-Abonelik ve finans | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L289 | 2 | com.liftsafe.integration.LiftSafeIT#abonelikKotaVeOdemeAyrimi |
| PDD-061-H-Belge ve XLSX | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L290 | 2 | com.liftsafe.integration.LiftSafeIT#belgeIndirmeIzolasyonVeIcerikKoruma |
| PDD-061-H-Yetki, şirket ve KPI kapsamı | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L285 | 2 | com.liftsafe.integration.LiftSafeIT#detaySirketKapsamiVeKritikSayaclar |
| PDD-061-H-Yönetici, rol, oturum | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L288 | 3 | com.liftsafe.integration.LiftSafeIT#parolaSifirlamaOturumuGecersizKilar |
| PDD-062-H-HTTP yetkisi ve şirket kapsamı | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L301 | 2 | com.liftsafe.integration.LiftSafeIT#abonelikUclariSirketYoneticisineKapali |
| PDD-062-H-Talep, onay, uygulama, ret, izolasyon | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L308 | 2 | com.liftsafe.integration.LiftSafeIT#talepOnayiUygulamadanAyridir |
| PDD-063-H-Dekont, ret, onay, şirket sınırı | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L323 | 1 | com.liftsafe.integration.FinansIT#dekontYuklemeRetVeSirketSiniri |
| PDD-063-H-HTTP yetkisi, şirket ve belge izolasyonu | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L319 | 1 | com.liftsafe.integration.LiftSafeIT#finansYetkiVeBelgeIzolasyonu |
| PDD-063-H-Rol kontrolü | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L317 | 1 | com.liftsafe.service.FinansTest#yetkisizFinansErisimiDbOncesindeKesilir |
| PDD-064-H-SUPER_ADMIN erişimi, kapalı Actuator, filtreler | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L336 | 1 | com.liftsafe.integration.LiftSafeIT#izlemeRolVeGizlilik |
| PDD-064-H-Şirket ayrımı ve güvenlik olayları | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L340 | 2 | com.liftsafe.izleme.SistemIzlemeTest#guvenlikOlaylariVeMaskeleme |
| PDD-065-H-Bakım modu, kritik kayıtlar ve şirket sınırı | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L362 | 1 | com.liftsafe.integration.LiftSafeIT#bakimModundaKritikKayitlarKorunur |
| PDD-065-H-Parola, JWT, kilit ve izolasyon | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L359 | 2 | com.liftsafe.integration.LiftSafeIT#hesapKilidiSuresiVeSirketIzolasyonu |
| PDD-065-H-Parolanın çıktıdan çıkarılması | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L356 | 1 | com.liftsafe.unit.service.PlatformPolitikaTest#istekParolasiJsonVeMetindeYok |
| PDD-065-H-SUPER_ADMIN, zorunlu politikalar, onay ve tekrar doğrulama | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L357 | 2 | com.liftsafe.integration.LiftSafeIT#acikOnayVeYenidenDogrulama |
| PDD-066-H-HTTP yetkisi, şirket izolasyonu, filtre ve KPI | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L374 | 2 | com.liftsafe.integration.LiftSafeIT#auditFiltreKpi |
| PDD-066-H-Okuma ve rapor yetkisi | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L372 | 2 | com.liftsafe.unit.service.MerkeziDenetimTest#aktarimYetkisi |
| PDD-068-H-merkeziYetki068 | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L427 | 1 | com.liftsafe.integration.LiftSafeIT#merkeziYetki068 |
| PDD-068-H-rolOturumVeMuhur068 | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L430 | 1 | com.liftsafe.integration.LiftSafeIT#rolOturumVeMuhur068 |
| PDD-068-H-tekilSirketKaydi068 | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L428 | 1 | com.liftsafe.integration.LiftSafeIT#tekilSirketKaydi068 |
| PDD-068-H-yenidenDogrulama068 | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L436 | 1 | com.liftsafe.integration.LiftSafeIT#yenidenDogrulama068 |
| PDD-068-H-yetkiYukseltme068 | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L433 | 1 | com.liftsafe.integration.LiftSafeIT#yetkiYukseltme068 |
| U-AsansorArsivDosyaTest.eklerOkunabilir | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L149 | 2 | com.liftsafe.unit.service.AsansorArsivDosyaTest#eklerOkunabilir(boolean)[1] |
| U-AsansorArsivServisiTest.digerSirketKaydaErisemez | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L183 | 5 | com.liftsafe.unit.service.AsansorArsivServisiTest#digerSirketKaydaErisemez(Islem)[1] |
| U-AsansorArsivServisiTest.yetkisizIslemReddedilir | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L185 | 6 | com.liftsafe.unit.service.AsansorArsivServisiTest#yetkisizIslemReddedilir(Islem)[1] |
| U-AsansorArsivSorguTest.arsivKosullariVeSayfaAktarilir | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L193 | 2 | com.liftsafe.unit.service.AsansorArsivSorguTest#arsivKosullariVeSayfaAktarilir(boolean)[1] |
| U-AsansorArsivSorguTest.operasyonArsiviDislar | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L194 | 1 | com.liftsafe.unit.service.AsansorArsivSorguTest#operasyonArsiviDislar |
| U-AsansorDosyaServisiTest.baskaSirketinDosyalariDegistirilememeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L112 | 1 | com.liftsafe.unit.service.AsansorDosyaServisiTest#baskaSirketinDosyalariDegistirilememeli |
| U-AsansorDosyaServisiTest.yabanciIcerikOkunamamali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L113 | 2 | com.liftsafe.unit.service.AsansorDosyaServisiTest#yabanciIcerikOkunamamali(boolean)[1] |
| U-AsansorDosyaServisiTest.yetkisizRolReddedilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L115 | 1 | com.liftsafe.unit.service.AsansorDosyaServisiTest#yetkisizRolReddedilmeli |
| U-AsansorServisiTest.baskaSirketinAsansoruneErisilememeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L61 | 1 | com.liftsafe.unit.service.AsansorServisiTest#baskaSirketinAsansoruneErisilememeli |
| U-AsansorServisiTest.baskaSirkettekiKodKabulEdilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L73 | 1 | com.liftsafe.unit.service.AsansorServisiTest#baskaSirkettekiKodKabulEdilmeli |
| U-AsansorServisiTest.bulunmayanAsansorHataUretmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L66 | 1 | com.liftsafe.unit.service.AsansorServisiTest#bulunmayanAsansorHataUretmeli |
| U-AsansorServisiTest.kapsamDisiKayitGuncellenememeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L80 | 1 | com.liftsafe.unit.service.AsansorServisiTest#kapsamDisiKayitGuncellenememeli |
| U-AsansorServisiTest.normalizeKodSirketKapsamindaDenetlenmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L72 | 1 | com.liftsafe.unit.service.AsansorServisiTest#normalizeKodSirketKapsamindaDenetlenmeli |
| U-AsansorServisiTest.sirketeAitAsansorlerListelenmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L62 | 1 | com.liftsafe.unit.service.AsansorServisiTest#sirketeAitAsansorlerListelenmeli |
| U-AsansorServisiTest.teknisyenSecimiKimlikleYapilmali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L77 | 1 | com.liftsafe.unit.service.AsansorServisiTest#teknisyenSecimiKimlikleYapilmali |
| U-AsansorServisiTest.yabanciGecmisOkunamamali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L69 | 1 | com.liftsafe.unit.service.AsansorServisiTest#yabanciGecmisOkunamamali |
| U-AsansorServisiTest.yetkisizIslemlerDepoyaUlasmamali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L81 | 1 | com.liftsafe.unit.service.AsansorServisiTest#yetkisizIslemlerDepoyaUlasmamali |
| U-BakimGerceklestirmeTest.atananTeknisyenBirKezBaslatir | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L252 | 5 | com.liftsafe.unit.service.BakimGerceklestirmeTest#atananTeknisyenBirKezBaslatir |
| U-BakimGerceklestirmeTest.kontroluKaydederVeEskiSurumuReddeder | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L253 | 8 | com.liftsafe.unit.service.BakimGerceklestirmeTest#gecersizAciklamaVeyaIzniReddeder(String, boolean, String)[1] |
| U-BakimGuncellemeTest.yetkisizBelgeSilinemez | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L263 | 7 | com.liftsafe.unit.service.BakimGuncellemeTest#baskaSirketinBakiminaErisemez |
| U-BakimPlanlamaServisiTest.sirketKimligiGerekir | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L221 | 1 | com.liftsafe.unit.service.BakimPlanlamaServisiTest#sirketKimligiGerekir |
| U-BakimRepositoryTest.gecmisSecenekleriniAyirir | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L213 | 1 | com.liftsafe.unit.repository.BakimRepositoryTest#gecmisSecenekleriniAyirir |
| U-BakimServisiTest.birlesikFiltreleriKabulEder | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L205 | 1 | com.liftsafe.unit.service.BakimServisiTest#birlesikFiltreleriKabulEder |
| U-BakimServisiTest.bosGecmisiBulunamayanBakimdanAyirir | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L239 | 1 | com.liftsafe.unit.service.BakimServisiTest#bosGecmisiBulunamayanBakimdanAyirir |
| U-BakimServisiTest.detayBelgeVeGecmisiYetkisizOkutmaz | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L237 | 3 | com.liftsafe.unit.service.BakimServisiTest#detayBelgeVeGecmisiYetkisizOkutmaz(OturumBilgisi)[1] |
| U-BakimServisiTest.oturumKapsaminiKorur | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L204 | 1 | com.liftsafe.unit.service.BakimServisiTest#oturumKapsaminiKorur |
| U-BakimServisiTest.sirketKapsamindaBulunmayanDetayVeBelgeyiGizler | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L238 | 1 | com.liftsafe.unit.service.BakimServisiTest#sirketKapsamindaBulunmayanDetayVeBelgeyiGizler |
| U-BakimServisiTest.yetkisizErisimiReddeder | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L206 | 3 | com.liftsafe.unit.service.BakimServisiTest#yetkisizErisimiReddeder(OturumBilgisi)[1] |
| U-DosyaBicimiTest.guvenliEtiketOlusturulmali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L135 | 1 | com.liftsafe.service.DosyaBicimiTest#guvenliEtiketOlusturulmali |
| U-GuvenlikYapilandirmasiTest.bozukJwtReddedilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L12 | 1 | com.liftsafe.config.GuvenlikYapilandirmasiTest#bozukJwtReddedilmeli |
| U-GuvenlikYapilandirmasiTest.farkliAnahtarlaImzalanmisJwtReddedilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L13 | 1 | com.liftsafe.config.GuvenlikYapilandirmasiTest#farkliAnahtarlaImzalanmisJwtReddedilmeli |
| U-GuvenlikYapilandirmasiTest.farkliYayimcininJwtDegeriReddedilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L15 | 1 | com.liftsafe.config.GuvenlikYapilandirmasiTest#farkliYayimcininJwtDegeriReddedilmeli |
| U-GuvenlikYapilandirmasiTest.gecerliJwtKabulEdilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L11 | 1 | com.liftsafe.config.GuvenlikYapilandirmasiTest#gecerliJwtKabulEdilmeli |
| U-GuvenlikYapilandirmasiTest.kimlikAlaniOlmayanJwtReddedilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L17 | 1 | com.liftsafe.config.GuvenlikYapilandirmasiTest#kimlikAlaniOlmayanJwtReddedilmeli |
| U-GuvenlikYapilandirmasiTest.sonaErmeTarihiOlmayanJwtReddedilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L16 | 1 | com.liftsafe.config.GuvenlikYapilandirmasiTest#sonaErmeTarihiOlmayanJwtReddedilmeli |
| U-GuvenlikYapilandirmasiTest.suresiDolmusJwtReddedilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L14 | 1 | com.liftsafe.config.GuvenlikYapilandirmasiTest#suresiDolmusJwtReddedilmeli |
| U-KimlikDogrulamaServisiTest.desteklenenRoluOlmayanKullaniciReddedilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L30 | 1 | com.liftsafe.unit.service.KimlikDogrulamaServisiTest#desteklenenRoluOlmayanKullaniciReddedilmeli |
| U-KimlikDogrulamaServisiTest.dogruBilgilerleGirisOturumVeJwtDonmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L25 | 1 | com.liftsafe.unit.service.KimlikDogrulamaServisiTest#dogruBilgilerleGirisOturumVeJwtDonmeli |
| U-KimlikDogrulamaServisiTest.gecersizOturumKimligiSorgulanmamali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L32 | 1 | com.liftsafe.unit.service.KimlikDogrulamaServisiTest#gecersizOturumKimligiSorgulanmamali |
| U-KimlikDogrulamaServisiTest.kayitsizKullaniciGenelHataIleReddedilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L27 | 1 | com.liftsafe.unit.service.KimlikDogrulamaServisiTest#kayitsizKullaniciGenelHataIleReddedilmeli |
| U-KimlikDogrulamaServisiTest.oturumGuncelRollerdenOlusturulmali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L31 | 1 | com.liftsafe.unit.service.KimlikDogrulamaServisiTest#oturumGuncelRollerdenOlusturulmali |
| U-KimlikDogrulamaServisiTest.uygunOlmayanHesapGenelHataIleReddedilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L28 | 1 | com.liftsafe.unit.service.KimlikDogrulamaServisiTest#uygunOlmayanHesapGenelHataIleReddedilmeli |
| U-KimlikDogrulamaServisiTest.uzunParolaHesapSorgulanmadanReddedilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L29 | 1 | com.liftsafe.unit.service.KimlikDogrulamaServisiTest#uzunParolaHesapSorgulanmadanReddedilmeli |
| U-KimlikDogrulamaServisiTest.yanlisParolaIleGirisReddedilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L26 | 1 | com.liftsafe.unit.service.KimlikDogrulamaServisiTest#yanlisParolaIleGirisReddedilmeli |
| U-KullaniciServisiTest.aktifHesapAktifOlarakDonmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L42 | 1 | com.liftsafe.unit.service.KullaniciServisiTest#aktifHesapAktifOlarakDonmeli |
| U-KullaniciServisiTest.aktifSirketKullanicisiEpostaIleBulunmali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L40 | 1 | com.liftsafe.unit.service.KullaniciServisiTest#aktifSirketKullanicisiEpostaIleBulunmali |
| U-KullaniciServisiTest.atanmamisRolBulunmamali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L45 | 1 | com.liftsafe.unit.service.KullaniciServisiTest#atanmamisRolBulunmamali |
| U-KullaniciServisiTest.atanmisRolBulunmali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L44 | 1 | com.liftsafe.unit.service.KullaniciServisiTest#atanmisRolBulunmali |
| U-KullaniciServisiTest.dogruSirketUyeligindeOlumluDonmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L46 | 1 | com.liftsafe.unit.service.KullaniciServisiTest#dogruSirketUyeligindeOlumluDonmeli |
| U-KullaniciServisiTest.farkliSirketeUyelikReddedilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L47 | 1 | com.liftsafe.unit.service.KullaniciServisiTest#farkliSirketeUyelikReddedilmeli |
| U-KullaniciServisiTest.kayitsizEpostaBulunamamali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L41 | 1 | com.liftsafe.unit.service.KullaniciServisiTest#kayitsizEpostaBulunamamali |
| U-KullaniciServisiTest.pasifHesapGirisYapamamali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L43 | 1 | com.liftsafe.unit.service.KullaniciServisiTest#pasifHesapGirisYapamamali |
| U-KullaniciServisiTest.pasifSirketeBagliKullaniciGirisYapamamali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L48 | 1 | com.liftsafe.unit.service.KullaniciServisiTest#pasifSirketeBagliKullaniciGirisYapamamali |
| U-KullaniciServisiTest.sirketsizSirketAdminGirisYapamamali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L50 | 1 | com.liftsafe.unit.service.KullaniciServisiTest#sirketsizSirketAdminGirisYapamamali |
| U-KullaniciServisiTest.sirketsizSuperAdminGirisYapabilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L49 | 1 | com.liftsafe.unit.service.KullaniciServisiTest#sirketsizSuperAdminGirisYapabilmeli |
| U-Pdd042ArizaKaydiTest.arsivlenmisAsansorAktifKayitSorgusundanDonmezseYazilmaz | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L282 | 1 | com.liftsafe.unit.service.Pdd042ArizaKaydiTest#arsivlenmisAsansorAktifKayitSorgusundanDonmezseYazilmaz |
| U-Pdd042ArizaKaydiTest.bakimOturumSirketiVeSecilenAsansorlaEslesmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L283 | 1 | com.liftsafe.unit.service.Pdd042ArizaKaydiTest#bakimOturumSirketiVeSecilenAsansorlaEslesmeli |
| U-Pdd042ArizaKaydiTest.belgeIcerigiSirketArizaVeDosyaKapsamindaAranir | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L290 | 1 | com.liftsafe.unit.service.Pdd042ArizaKaydiTest#belgeIcerigiSirketArizaVeDosyaKapsamindaAranir |
| BR-07 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L40 | 0 | — |
| BR-08 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L11 | 0 | — |
| DR-05 | missing | Doğrudan eşleme açığı | docs/requirements/05-izlenebilirlik-matrisi.md#L45 | 0 | — |
| FR-07 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L19 | 0 | — |
| FR-08 | partial | Doğrudan eşleme açığı | docs/requirements/05-izlenebilirlik-matrisi.md#L21 | 0 | — |
| FR-15 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L20 | 0 | — |
| FR-16 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L7 | 0 | — |
| FR-18 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L8 | 0 | — |
| NFR-03 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L30 | 0 | — |
| V-Arıza yönetimi | partial | Kısmi kanıt | LiftSafe Vizyon ve Kapsam Belgesi.md#L22 | 0 | — |
| V-Bakım yönetimi | partial | Kısmi kanıt | LiftSafe Vizyon ve Kapsam Belgesi.md#L21 | 0 | — |
| AR-04 | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L96 | 4 | com.liftsafe.unit.service.Pdd040ArizaTest#acikSayisiSurelerVeEksikPolitikalar(long, long, long, long, long, long, BigDecimal, BigDecimal)[1] |
| PDD-045-G-edit | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L126 | 3 | com.liftsafe.unit.service.ArizaDuzenlemeServisiTest#kapaliArizaDegistirilemez(ArizaDurumu)[1] |
| PDD-057-B1-Arıza oluştur ve kaydı doğrula | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L251 | 1 | com.liftsafe.e2e.GirisE2E#arizaOlusturma |
| PDD-057-B1-Teknisyen ve şablon seçerek bakım planla | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L250 | 1 | com.liftsafe.e2e.GirisE2E#bakimPlanlama |
| PDD-066-H-CSV, Excel ve PDF içeriği, filtre, maskeleme, tekil kayıt ve 1.000 satır sınırı | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L378 | 4 | com.liftsafe.integration.LiftSafeIT#auditBinSiniri |
| PDD-066-H-Eski ve yeni değerler, maskeleme | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L375 | 1 | com.liftsafe.integration.LiftSafeIT#auditDetayMaske |
| PDD-066-H-Tarih, kaynak ve sıralama sınırı | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L373 | 2 | com.liftsafe.unit.service.MerkeziDenetimTest#gecersizKaynakVeSiralama |
| PDD-066-H-V40–V42 ve SHA-256 | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L377 | 2 | com.liftsafe.integration.LiftSafeIT#auditDegismisKayit |
| PDD-066-H-Yazma koruması, bağımsız hata kaydı | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L376 | 2 | com.liftsafe.integration.LiftSafeIT#auditRollback |
| U-AsansorArsivServisiTest.acikBakimArsiviEngeller | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L214 | 1 | com.liftsafe.unit.service.AsansorArsivServisiTest#acikBakimArsiviEngeller |
| U-BakimGerceklestirmeTest.eksigiBildirirVeTamamlamaz | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L257 | 9 | com.liftsafe.unit.service.BakimGerceklestirmeTest#acikBulguylaBirKezTamamlarVeIstanbulTarihiniKullanir |
| U-BakimGerceklestirmeTest.eksikBulguBilgileriniReddeder | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L254 | 6 | com.liftsafe.unit.service.BakimGerceklestirmeTest#eksikBulguBilgileriniReddeder(boolean, String, String, String)[1] |
| U-BakimGerceklestirmeTest.eksikTaslagiSaklarEskiSurumleEzmez | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L256 | 6 | com.liftsafe.unit.service.BakimGerceklestirmeTest#eksikTaslagiSaklarEskiSurumleEzmez |
| U-BakimGerceklestirmeTest.kanitiMaddeyeBaglar | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L255 | 4 | com.liftsafe.unit.service.BakimGerceklestirmeTest#hataliPdfYapisiVeBoyutAsimindaKanitYazmaz |
| U-BakimGuncellemeTest.baskaBakiminBelgesiniKaldiramaz | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L267 | 5 | com.liftsafe.unit.service.BakimGuncellemeTest#baskaBakiminBelgesiniKaldiramaz |
| U-BakimGuncellemeTest.eskiSurumVeyaBasarisizKosulluYazmadaBelgeyeDokunmaz | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L268 | 2 | com.liftsafe.unit.service.BakimGuncellemeTest#eskiSurumVeyaBasarisizKosulluYazmadaBelgeyeDokunmaz(long)[1] |
| U-BakimGuncellemeTest.gecersizYeniAraligiReddeder | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L265 | 8 | com.liftsafe.unit.service.BakimGuncellemeTest#digerGorevleCakismayiReddeder(long, Long, String)[1] |
| U-BakimGuncellemeTest.sablonKosullariniDenetler | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L266 | 7 | com.liftsafe.unit.service.BakimGuncellemeTest#gerekceZorunluluguVeSiniri(int, boolean)[1] |
| U-BakimGuncellemeTest.yalnizDegisenBilgileriYazar | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L264 | 3 | com.liftsafe.unit.service.BakimGuncellemeTest#normalizasyonSonrasiFarkYoksaYazmaz |
| U-BakimPlanlamaServisiTest.belgeSinirlariniUygular | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L230 | 4 | com.liftsafe.unit.service.BakimPlanlamaServisiTest#belgeSinirlariniUygular(int, int, long)[1] |
| U-BakimPlanlamaServisiTest.belgeyiBaglar | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L228 | 1 | com.liftsafe.unit.service.BakimPlanlamaServisiTest#belgeyiBaglar |
| U-BakimPlanlamaServisiTest.bitisikGorevleriAyirir | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L225 | 1 | com.liftsafe.unit.service.BakimPlanlamaServisiTest#bitisikGorevleriAyirir |
| U-BakimPlanlamaServisiTest.cakismayiReddeder | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L224 | 5 | com.liftsafe.unit.service.BakimPlanlamaServisiTest#cakismayiReddeder(long, Long, LocalTime, LocalTime, String)[1] |
| U-BakimPlanlamaServisiTest.duzelticiBakimPlanlar | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L220 | 1 | com.liftsafe.unit.service.BakimPlanlamaServisiTest#duzelticiBakimPlanlar(JdbcTemplate) |
| U-BakimPlanlamaServisiTest.erisilemeyenKaynagiReddeder | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L222 | 2 | com.liftsafe.unit.service.BakimPlanlamaServisiTest#erisilemeyenKaynagiReddeder(String)[1] |
| U-BakimPlanlamaServisiTest.gecersizBelgeyiReddeder | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L229 | 1 | com.liftsafe.unit.service.BakimPlanlamaServisiTest#gecersizBelgeyiReddeder |
| U-BakimPlanlamaServisiTest.ilkAcikGoreviSorgular | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L231 | 1 | com.liftsafe.unit.service.BakimPlanlamaServisiTest#ilkAcikGoreviSorgular(JdbcTemplate) |
| U-BakimPlanlamaServisiTest.sablonGerekir | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L227 | 1 | com.liftsafe.unit.service.BakimPlanlamaServisiTest#sablonGerekir |
| U-BakimPlanlamaServisiTest.tekrarYazmaz | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L226 | 1 | com.liftsafe.unit.service.BakimPlanlamaServisiTest#tekrarYazmaz |
| U-BakimPlanlamaServisiTest.zamaniDogrular | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L223 | 5 | com.liftsafe.unit.service.BakimPlanlamaServisiTest#zamaniDogrular(int, String, String, String)[1] |
| U-BakimRepositoryTest.bakimKapsamDisindaysaGecmisSecenekleriniBileOkumaz | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L243 | 1 | com.liftsafe.unit.repository.BakimRepositoryTest#bakimKapsamDisindaysaGecmisSecenekleriniBileOkumaz |
| U-BakimRepositoryTest.belgeyiYalnizAyniSirketVeBakimIleEsler | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L242 | 1 | com.liftsafe.unit.repository.BakimRepositoryTest#belgeyiYalnizAyniSirketVeBakimIleEsler |
| U-BakimRepositoryTest.bosListeyiOlusturur | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L209 | 1 | com.liftsafe.unit.repository.BakimRepositoryTest#bosListeyiOlusturur |
| U-BakimRepositoryTest.bosOzetiTamamlar | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L211 | 1 | com.liftsafe.unit.repository.BakimRepositoryTest#bosOzetiTamamlar |
| U-BakimRepositoryTest.detayPlanKopyasiniVeKayitliSurecVerileriniSecer | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L241 | 1 | com.liftsafe.unit.repository.BakimRepositoryTest#detayPlanKopyasiniVeKayitliSurecVerileriniSecer |
| U-BakimRepositoryTest.durumlariToplar | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L210 | 1 | com.liftsafe.unit.repository.BakimRepositoryTest#durumlariToplar |
| U-BakimRepositoryTest.filtreleriVeSayfalariHesaplar | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L208 | 1 | com.liftsafe.unit.repository.BakimRepositoryTest#filtreleriVeSayfalariHesaplar |
| U-BakimRepositoryTest.gecmisIstanbulGununuVeFiltreleriSayimlaBirlikteUygular | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L244 | 1 | com.liftsafe.unit.repository.BakimRepositoryTest#gecmisIstanbulGununuVeFiltreleriSayimlaBirlikteUygular |
| U-BakimRepositoryTest.yilGecisindeIlkAyiBulur | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L212 | 1 | com.liftsafe.unit.repository.BakimRepositoryTest#yilGecisindeIlkAyiBulur |
| U-BakimServisiTest.gecersizGecmisFiltresiniSorgudanOnceReddeder | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L240 | 6 | com.liftsafe.unit.service.BakimServisiTest#gecersizGecmisFiltresiniSorgudanOnceReddeder(GecmisSorgu)[1] |
| U-BakimServisiTest.hataliFiltreyiReddeder | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L207 | 6 | com.liftsafe.unit.service.BakimServisiTest#hataliFiltreyiReddeder(Sorgu)[1] |
| U-Pdd042ArizaKaydiTest.atamaMudahaleBaslatmazVeRiskBildirimiAsansoreYazilmaz | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L280 | 1 | com.liftsafe.unit.service.Pdd042ArizaKaydiTest#atamaMudahaleBaslatmazVeRiskBildirimiAsansoreYazilmaz |
| U-Pdd042ArizaKaydiTest.ayniIstekteKayitVeBelgelerTekrarYazilmaz | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L287 | 1 | com.liftsafe.unit.service.Pdd042ArizaKaydiTest#ayniIstekteKayitVeBelgelerTekrarYazilmaz |
| U-Pdd042ArizaKaydiTest.birDakikalikCakismaBileKaydiEngeller | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L286 | 2 | com.liftsafe.unit.service.Pdd042ArizaKaydiTest#birDakikalikCakismaBileKaydiEngeller(String, String, int, int)[1] |
| U-Pdd042ArizaKaydiTest.bosGerekceReddedilir | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L284 | 2 | com.liftsafe.unit.service.Pdd042ArizaKaydiTest#bosGerekceReddedilir(ArizaOnceligi)[1] |
| U-Pdd042ArizaKaydiTest.gelecektekiTespitVeGecmisPlanReddedilir | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L285 | 1 | com.liftsafe.unit.service.Pdd042ArizaKaydiTest#gelecektekiTespitVeGecmisPlanReddedilir |
| U-Pdd042ArizaKaydiTest.onMbUstuDosyaOkunmadanReddedilir | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L288 | 1 | com.liftsafe.unit.service.Pdd042ArizaKaydiTest#onMbUstuDosyaOkunmadanReddedilir(MultipartFile) |
| U-Pdd042ArizaKaydiTest.pngIcerigiFarkliMimeIleBildirilemez | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L289 | 1 | com.liftsafe.unit.service.Pdd042ArizaKaydiTest#pngIcerigiFarkliMimeIleBildirilemez |
| U-Pdd042ArizaKaydiTest.teknisyenKayitAcamazVeBildirimDosyasiOkuyamaz | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L281 | 1 | com.liftsafe.unit.service.Pdd042ArizaKaydiTest#teknisyenKayitAcamazVeBildirimDosyasiOkuyamaz |
| U-Pdd042ArizaKaydiTest.zorunluAlanlarVePersonelsizBildirim | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L279 | 1 | com.liftsafe.unit.service.Pdd042ArizaKaydiTest#zorunluAlanlarVePersonelsizBildirim |
| BR-02 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L36 | 0 | — |
| BR-03 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L37 | 0 | — |
| BR-04 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L38 | 0 | — |
| BR-05 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L39 | 0 | — |
| BR-06 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L41 | 0 | — |
| DR-02 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L43 | 0 | — |
| DR-03 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L44 | 0 | — |
| DR-04 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L46 | 0 | — |
| FR-02 | missing | İşlev sınırı | docs/requirements/05-izlenebilirlik-matrisi.md#L14 | 0 | — |
| FR-03 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L15 | 0 | — |
| FR-04 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L16 | 0 | — |
| FR-05 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L17 | 0 | — |
| FR-06 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L18 | 0 | — |
| FR-10 | missing | İşlev doğrulanmalı | docs/requirements/05-izlenebilirlik-matrisi.md#L23 | 0 | — |
| FR-11 | partial | Kısmi kanıt | docs/requirements/05-izlenebilirlik-matrisi.md#L24 | 0 | — |
| FR-14 | partial | İşlev sınırı | docs/requirements/05-izlenebilirlik-matrisi.md#L27 | 0 | — |
| NFR-04 | missing | Doğrudan eşleme açığı | docs/requirements/05-izlenebilirlik-matrisi.md#L31 | 0 | — |
| NFR-05 | missing | İşlev doğrulanmalı | docs/requirements/05-izlenebilirlik-matrisi.md#L32 | 0 | — |
| NFR-06 | missing | İşlev doğrulanmalı | docs/requirements/05-izlenebilirlik-matrisi.md#L34 | 0 | — |
| PDD-055-A ve C · Stitch, responsive form ve ön izleme | missing | Kanıt yok | docs/testing/04-gereksinim-test-izlenebilirligi.md#L196 | 0 | — |
| PDD-055-D · Yükleme güvenliği | partial | Kısmi kanıt | docs/testing/04-gereksinim-test-izlenebilirligi.md#L198 | 3 | com.liftsafe.integration.LiftSafeIT#belgeYoluTemizlenirVeTeknikPersonelleEslesir |
| PDD-055-F · Veri koruma ve şema | partial | Kısmi kanıt | docs/testing/04-gereksinim-test-izlenebilirligi.md#L200 | 1 | com.liftsafe.integration.LiftSafeIT#migrations |
| PDD-056-A/C · Stitch, sekmeler, filtreler, bağlantılar | missing | Kanıt yok | docs/testing/04-gereksinim-test-izlenebilirligi.md#L206 | 0 | — |
| PDD-056-G · V25 ve veri koruma | partial | Kısmi kanıt | docs/testing/04-gereksinim-test-izlenebilirligi.md#L210 | 1 | com.liftsafe.integration.LiftSafeIT#migrations |
| PDD-057-C2-21 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L483 | 0 | — |
| PDD-057-C2-22 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L484 | 0 | — |
| PDD-057-C2-23 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L485 | 0 | — |
| PDD-057-C2-24 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L486 | 0 | — |
| PDD-057-C2-25 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L487 | 0 | — |
| PDD-057-C2-26 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L488 | 0 | — |
| PDD-057-C2-27 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L489 | 0 | — |
| PDD-057-C2-28 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L490 | 0 | — |
| PDD-057-C2-29 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L491 | 0 | — |
| PDD-057-C2-30 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L492 | 0 | — |
| PDD-057-C2-No | missing | Tablo başlığı | docs/testing/04-gereksinim-test-izlenebilirligi.md#L481 | 0 | — |
| PDD-057-C3-31 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L500 | 0 | — |
| PDD-057-C3-32 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L501 | 0 | — |
| PDD-057-C3-33 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L502 | 0 | — |
| PDD-057-C3-34 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L503 | 0 | — |
| PDD-057-C3-35 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L504 | 0 | — |
| PDD-057-C3-36 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L505 | 0 | — |
| PDD-057-C3-37 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L506 | 0 | — |
| PDD-057-C3-38 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L507 | 0 | — |
| PDD-057-C3-39 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L508 | 0 | — |
| PDD-057-C3-40 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L509 | 0 | — |
| PDD-057-C3-No | missing | Tablo başlığı | docs/testing/04-gereksinim-test-izlenebilirligi.md#L498 | 0 | — |
| PDD-057-C4-41 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L517 | 0 | — |
| PDD-057-C4-42 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L518 | 0 | — |
| PDD-057-C4-43 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L519 | 0 | — |
| PDD-057-C4-44 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L520 | 0 | — |
| PDD-057-C4-45 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L521 | 0 | — |
| PDD-057-C4-46 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L522 | 0 | — |
| PDD-057-C4-47 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L523 | 0 | — |
| PDD-057-C4-48 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L524 | 0 | — |
| PDD-057-C4-49 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L525 | 0 | — |
| PDD-057-C4-50 | missing | E2E eşlemesi eksik | docs/testing/04-gereksinim-test-izlenebilirligi.md#L526 | 0 | — |
| PDD-057-C4-No | missing | Tablo başlığı | docs/testing/04-gereksinim-test-izlenebilirligi.md#L515 | 0 | — |
| PDD-059-F-Gerekçe ve sütun doğrulama | partial | Kısmi kanıt | docs/testing/04-gereksinim-test-izlenebilirligi.md#L261 | 0 | — |
| PDD-059-F-V26/V27 geçişi ve audit koruması | partial | Kısmi kanıt | docs/testing/04-gereksinim-test-izlenebilirligi.md#L266 | 1 | com.liftsafe.integration.LiftSafeIT#migrations |
| PDD-060-E-JSX ve mobil form | missing | Kanıt yok | docs/testing/04-gereksinim-test-izlenebilirligi.md#L272 | 0 | — |
| PDD-061-H-Stitch düzeni | missing | Kanıt yok | docs/testing/04-gereksinim-test-izlenebilirligi.md#L292 | 0 | — |
| PDD-061-H-V29 → V31, geçmiş koruması | partial | Kısmi kanıt | docs/testing/04-gereksinim-test-izlenebilirligi.md#L284 | 1 | com.liftsafe.integration.LiftSafeIT#migrations |
| V-Asansör yönetimi | partial | Kısmi kanıt | LiftSafe Vizyon ve Kapsam Belgesi.md#L20 | 0 | — |
| V-Belge ve çıktı yönetimi | partial | Kısmi kanıt | LiftSafe Vizyon ve Kapsam Belgesi.md#L25 | 0 | — |
| V-Platform yönetimi | partial | Kısmi kanıt | LiftSafe Vizyon ve Kapsam Belgesi.md#L24 | 0 | — |
| V-Yazılım doğrulama | missing | Doğrudan eşleme açığı | LiftSafe Vizyon ve Kapsam Belgesi.md#L26 | 0 | — |
| PDD-054-Flyway | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L190 | 1 | com.liftsafe.integration.LiftSafeIT#migrations |
| PDD-059-F-KPI girdileri, aylık büyüme ve kota eşikleri | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L263 | 2 | com.liftsafe.integration.LiftSafeIT#kotaEsikleriVeLimitsizSirket |
| PDD-059-F-Türkçe arama, durum filtresi, sıralama, ikinci sayfa ve CSV | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L264 | 1 | com.liftsafe.integration.LiftSafeIT#ikinciSayfaVeTamFiltreliCsv |
| PDD-060-E-Dosya, kota, abonelik ve rollback | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L275 | 3 | com.liftsafe.integration.LiftSafeIT#belgeKotaVeAbonelikAyniSirketeBaglanir |
| PDD-061-H-Geçmiş, boş değer, İstanbul tarih sınırı | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L286 | 4 | com.liftsafe.integration.LiftSafeIT#tamOnIkiAyVeIstanbulGunSiniri |
| PDD-061-H-Not gizliliği ve işlem sürümü | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L287 | 1 | com.liftsafe.integration.LiftSafeIT#dahiliNotVeSurumCakismasi |
| PDD-062-H-Durum, ödeme bağımsızlığı ve audit | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L306 | 1 | com.liftsafe.integration.LiftSafeIT#askiAcmaVeIptalSirketIleOdemeyiDegistirmez |
| PDD-062-H-Dönem eşlemesi, eksik fiyat | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L304 | 2 | com.liftsafe.integration.LiftSafeIT#aylikDusurmeyiYillikFiyatTersineCeviremez |
| PDD-062-H-Kota ve mevcut kayıtlar | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L305 | 1 | com.liftsafe.integration.LiftSafeIT#kullanimAltinaDusurmeKayitSilmez |
| PDD-062-H-MRR, ARR, ortalama ve ücretsiz deneme | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L302 | 1 | com.liftsafe.integration.LiftSafeIT#aylikYillikMatrahVeDenemeAyrimi |
| PDD-062-H-Paket sürümü, fiyat koruması | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L303 | 1 | com.liftsafe.integration.LiftSafeIT#katalogSurumuSozlesmeyiDegistirmez |
| PDD-062-H-Uzatma ve yenileme | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L307 | 1 | com.liftsafe.integration.LiftSafeIT#yenilemeVeUzatmaFiyatiKorur |
| PDD-062-H-V31 → V34, eşzamanlı fiyat yazımı, geçmiş koruması | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L309 | 2 | com.liftsafe.integration.LiftSafeIT#migrations |
| PDD-063-H-Boş şema ve V34 → V37 geçişi | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L322 | 2 | com.liftsafe.integration.FinansIT#v34TahsilatiKorunurVeGecisTekrarlanabilir |
| PDD-063-H-Eşzamanlı ödeme | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L325 | 1 | com.liftsafe.integration.FinansIT#eszamanliTahsilattaBakiyeAsilamaz |
| PDD-063-H-Fatura iptali, düzeltme ve geçmiş | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L327 | 1 | com.liftsafe.integration.FinansIT#duzeltmeVeIptalGecmisiKorur |
| PDD-063-H-Kuruş hassasiyeti, yaşlandırma, 7/15/30 gün | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L318 | 2 | com.liftsafe.service.FinansTest#yaklasanVadelerBugunuVeSonGunuIcerir |
| PDD-063-H-Kısmi, fazla ve mükerrer ödeme, denetim kaydı | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L324 | 2 | com.liftsafe.integration.FinansIT#auditTekrariTumYazimiGeriAlir |
| PDD-063-H-MRR/ARR, fatura, tahsilat, vadeler ve maskeleme | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L320 | 1 | com.liftsafe.integration.LiftSafeIT#mrrFaturaVeTahsilatAyriKalir |
| PDD-063-H-Vergi, PDF fatura ve sekiz raporun 24 çıktısı | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L321 | 2 | com.liftsafe.integration.LiftSafeIT#faturaMultipartVergiVePdf |
| PDD-063-H-İade aşamaları, harici teyit ve üst sınır | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L326 | 2 | com.liftsafe.integration.FinansIT#iadeOnayRetVeHariciTeyit |
| PDD-064-H-Eksik ölçüm, durum kodları, modül ve yüzdelikler | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L339 | 2 | com.liftsafe.izleme.SistemIzlemeTest#apiGozlemiModulVeYuzdelikleriBirlestirir |
| PDD-064-H-Harici bağlantılar, zaman aşımı, CI/CD durumları | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L344 | 3 | com.liftsafe.izleme.SistemIzlemeTest#baglantiHatasiVeZamanAsimiBasariSayilmaz |
| PDD-064-H-Log gizliliği, Audit ayrımı ve sayfalama | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L341 | 2 | com.liftsafe.izleme.SistemIzlemeTest#logMesajiVeAuditDisaridaKalir |
| PDD-064-H-PostgreSQL kapasitesi, Flyway sürümü ve doğrulaması | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L337 | 1 | com.liftsafe.integration.LiftSafeIT#izlemePostgresFlyway |
| PDD-064-H-Sağlık ve JVM | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L338 | 1 | com.liftsafe.integration.LiftSafeIT#izlemeSaglikVeJvm |
| PDD-064-H-Tekil uyarı, kesinti boşluğu ve yedekler | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L342 | 2 | com.liftsafe.izleme.SistemIzlemeTest#esikTekrariKesintiVeOlcumBosluklari |
| PDD-064-H-XML, mükerrer sonuçlar ve kapsam | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L343 | 1 | com.liftsafe.izleme.SistemIzlemeTest#xmlSonSinifRaporuVeKapsam(Path) |
| PDD-065-H-Abonelik kataloğu ve finans | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L360 | 2 | com.liftsafe.integration.LiftSafeIT#faturaPolitikasi |
| PDD-065-H-Bakım aralığı ve geçersiz plan | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L354 | 1 | com.liftsafe.unit.service.PlatformPolitikaTest#planliBakimYalnizAraliktaEtkin |
| PDD-065-H-Operasyon, bildirim ve yükleme | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L361 | 2 | com.liftsafe.integration.LiftSafeIT#bildirimVeDosyaPolitikasi |
| PDD-065-H-V38/V39, sürüm, kalıcılık, izleme, varsayılanlar ve atomik audit | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L358 | 2 | com.liftsafe.integration.LiftSafeIT#auditCakismasiGercekKaydiGeriAlir |
| PDD-065-H-İzleme ve iş kuralı sınırları | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L355 | 2 | com.liftsafe.unit.service.PlatformPolitikaTest#islemSinirlariVarsayilanlariBozmaz |
| PDD-068-H-aktifGorev068 | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L434 | 1 | com.liftsafe.integration.LiftSafeIT#aktifGorev068 |
| PDD-068-H-doluKota068 | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L429 | 1 | com.liftsafe.integration.LiftSafeIT#doluKota068 |
| PDD-068-H-eskiSurum068 | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L435 | 1 | com.liftsafe.integration.LiftSafeIT#eskiSurum068 |
| PDD-068-H-migrations | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L437 | 1 | com.liftsafe.integration.LiftSafeIT#migrations |
| PDD-068-H-sonYonetici068 | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L431 | 1 | com.liftsafe.integration.LiftSafeIT#sonYonetici068 |
| PDD-068-H-tekPlatformYoneticisi068 | verified | Doğrulanmış | docs/testing/04-gereksinim-test-izlenebilirligi.md#L432 | 1 | com.liftsafe.integration.LiftSafeIT#tekPlatformYoneticisi068 |
| U-AsansorArsivDosyaTest.arsivdeYazmaEngellenir | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L148 | 5 | com.liftsafe.unit.service.AsansorArsivDosyaTest#arsivdeYazmaEngellenir(Islem)[1] |
| U-AsansorArsivIstegiTest.aciklamaSiniri | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L155 | 3 | com.liftsafe.unit.service.AsansorArsivIstegiTest#aciklamaSiniri(int)[1] |
| U-AsansorArsivIstegiTest.alanHatasi | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L157 | 16 | com.liftsafe.unit.service.AsansorArsivIstegiTest#alanHatasi(Object, String)[10] |
| U-AsansorArsivIstegiTest.bilinmeyenNedenReddedilir | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L156 | 1 | com.liftsafe.unit.service.AsansorArsivIstegiTest#bilinmeyenNedenReddedilir |
| U-AsansorArsivIstegiTest.silmeSinirlariGecerli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L158 | 1 | com.liftsafe.unit.service.AsansorArsivIstegiTest#silmeSinirlariGecerli |
| U-AsansorArsivPolitikasiTest.arsivDisiSilinemez | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L167 | 2 | com.liftsafe.unit.service.AsansorArsivPolitikasiTest#arsivDisiSilinemez(KayitDurumu)[1] |
| U-AsansorArsivPolitikasiTest.gecersizSureReddedilir | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L164 | 2 | com.liftsafe.unit.service.AsansorArsivPolitikasiTest#gecersizSureReddedilir(int)[1] |
| U-AsansorArsivPolitikasiTest.saklananTarihYeniAyaraUstundur | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L166 | 3 | com.liftsafe.unit.service.AsansorArsivPolitikasiTest#saklananTarihYeniAyaraUstundur(long, boolean)[1] |
| U-AsansorArsivPolitikasiTest.silmeDogrulamasi | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L170 | 3 | com.liftsafe.unit.service.AsansorArsivPolitikasiTest#silmeDogrulamasi(String, String, boolean)[1] |
| U-AsansorArsivPolitikasiTest.sureDolmadanSilinemez | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L168 | 1 | com.liftsafe.unit.service.AsansorArsivPolitikasiTest#sureDolmadanSilinemez |
| U-AsansorArsivPolitikasiTest.sureSonundaSilinemez | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L169 | 2 | com.liftsafe.unit.service.AsansorArsivPolitikasiTest#sureSonundaSilinemez(boolean)[1] |
| U-AsansorArsivPolitikasiTest.yapilandirilanGunEklenir | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L165 | 3 | com.liftsafe.unit.service.AsansorArsivPolitikasiTest#yapilandirilanGunEklenir(int, LocalDate)[1] |
| U-AsansorArsivServisiTest.arsivDisindanDonulemez | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L180 | 2 | com.liftsafe.unit.service.AsansorArsivServisiTest#arsivDisindanDonulemez(KayitDurumu)[1] |
| U-AsansorArsivServisiTest.arsivdeDuzenlemeEngellenir | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L181 | 1 | com.liftsafe.unit.service.AsansorArsivServisiTest#arsivdeDuzenlemeEngellenir |
| U-AsansorArsivServisiTest.arsivlemeBilgileriKorur | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L176 | 2 | com.liftsafe.unit.service.AsansorArsivServisiTest#arsivlemeBilgileriKorur(KayitDurumu)[1] |
| U-AsansorArsivServisiTest.depoHatasiIletilir | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L186 | 1 | com.liftsafe.unit.service.AsansorArsivServisiTest#depoHatasiIletilir |
| U-AsansorArsivServisiTest.digerAciklamaGerektirir | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L178 | 3 | com.liftsafe.unit.service.AsansorArsivServisiTest#digerAciklamaGerektirir(String)[1] |
| U-AsansorArsivServisiTest.eskiSurumReddedilir | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L182 | 3 | com.liftsafe.unit.service.AsansorArsivServisiTest#eskiSurumReddedilir(Islem)[1] |
| U-AsansorArsivServisiTest.geriYuklemeKimligiVeDurumuKorur | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L177 | 4 | com.liftsafe.unit.service.AsansorArsivServisiTest#geriYuklemeKimligiVeDurumuKorur(KayitDurumu, int)[1] |
| U-AsansorArsivServisiTest.kodSirketBazindaKorunur | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L187 | 2 | com.liftsafe.unit.service.AsansorArsivServisiTest#kodSirketBazindaKorunur(long)[1] |
| U-AsansorArsivServisiTest.olmayanKayitReddedilir | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L184 | 3 | com.liftsafe.unit.service.AsansorArsivServisiTest#olmayanKayitReddedilir(Islem)[1] |
| U-AsansorArsivServisiTest.tekrarArsivlenemez | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L179 | 1 | com.liftsafe.unit.service.AsansorArsivServisiTest#tekrarArsivlenemez |
| U-AsansorArsivSorguTest.arsivGecmisiOkunur | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L197 | 1 | com.liftsafe.unit.service.AsansorArsivSorguTest#arsivGecmisiOkunur |
| U-AsansorArsivSorguTest.bosArsivVarsayilanlari | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L195 | 1 | com.liftsafe.unit.service.AsansorArsivSorguTest#bosArsivVarsayilanlari |
| U-AsansorArsivSorguTest.gecersizYilReddedilir | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L196 | 2 | com.liftsafe.unit.service.AsansorArsivSorguTest#gecersizYilReddedilir(int)[1] |
| U-AsansorArsivSorguTest.panelSayaclariAyriKalir | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L198 | 2 | com.liftsafe.unit.service.AsansorArsivSorguTest#panelSayaclariAyriKalir(boolean)[1] |
| U-AsansorDosyaServisiTest.adetSiniriAsilmamali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L98 | 2 | com.liftsafe.unit.service.AsansorDosyaServisiTest#adetSiniriAsilmamali(boolean)[1] |
| U-AsansorDosyaServisiTest.anaFotografDegistirilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L104 | 1 | com.liftsafe.unit.service.AsansorDosyaServisiTest#anaFotografDegistirilmeli |
| U-AsansorDosyaServisiTest.anaSecimiTekrarlanabilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L105 | 1 | com.liftsafe.unit.service.AsansorDosyaServisiTest#anaSecimiTekrarlanabilmeli |
| U-AsansorDosyaServisiTest.ayniAdEskiIcerigiDegistirmemeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L96 | 1 | com.liftsafe.unit.service.AsansorDosyaServisiTest#ayniAdEskiIcerigiDegistirmemeli |
| U-AsansorDosyaServisiTest.belgeSilinmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L108 | 1 | com.liftsafe.unit.service.AsansorDosyaServisiTest#belgeSilinmeli |
| U-AsansorDosyaServisiTest.belgeTuruDogrulanmali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L99 | 1 | com.liftsafe.unit.service.AsansorDosyaServisiTest#belgeTuruDogrulanmali |
| U-AsansorDosyaServisiTest.belgeYuklenmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L95 | 4 | com.liftsafe.unit.service.AsansorDosyaServisiTest#belgeYuklenmeli(String, String)[1] |
| U-AsansorDosyaServisiTest.bosVeyaSahteIcerikReddedilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L100 | 2 | com.liftsafe.unit.service.AsansorDosyaServisiTest#bosVeyaSahteIcerikReddedilmeli(boolean)[1] |
| U-AsansorDosyaServisiTest.boyutAsimindaIcerikOkunmamali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L101 | 2 | com.liftsafe.unit.service.AsansorDosyaServisiTest#boyutAsimindaIcerikOkunmamali(boolean, int)[1] |
| U-AsansorDosyaServisiTest.dosyaListeleriKapsamliOlmali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L110 | 1 | com.liftsafe.unit.service.AsansorDosyaServisiTest#dosyaListeleriKapsamliOlmali |
| U-AsansorDosyaServisiTest.eslesmeyenDosyaDegistirilememeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L114 | 1 | com.liftsafe.unit.service.AsansorDosyaServisiTest#eslesmeyenDosyaDegistirilememeli |
| U-AsansorDosyaServisiTest.fotografSiniriDahilOlmali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L94 | 1 | com.liftsafe.unit.service.AsansorDosyaServisiTest#fotografSiniriDahilOlmali |
| U-AsansorDosyaServisiTest.fotografYuklemeKurali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L93 | 3 | com.liftsafe.unit.service.AsansorDosyaServisiTest#fotografYuklemeKurali(long, boolean, boolean)[1] |
| U-AsansorDosyaServisiTest.iceriklerEksiksizDonmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L111 | 1 | com.liftsafe.unit.service.AsansorDosyaServisiTest#iceriklerEksiksizDonmeli |
| U-AsansorDosyaServisiTest.kayitHatasindaGecmisOlusmamali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L103 | 1 | com.liftsafe.unit.service.AsansorDosyaServisiTest#kayitHatasindaGecmisOlusmamali |
| U-AsansorDosyaServisiTest.okumaHatasiYonetilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L102 | 1 | com.liftsafe.unit.service.AsansorDosyaServisiTest#okumaHatasiYonetilmeli |
| U-AsansorDosyaServisiTest.silinenAnaFotografinYerineIlkKalanSecilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L106 | 1 | com.liftsafe.unit.service.AsansorDosyaServisiTest#silinenAnaFotografinYerineIlkKalanSecilmeli |
| U-AsansorDosyaServisiTest.silmeHatasindaGecmisYazilmamali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L109 | 2 | com.liftsafe.unit.service.AsansorDosyaServisiTest#silmeHatasindaGecmisYazilmamali(boolean)[1] |
| U-AsansorDosyaServisiTest.tekrarYuklemedeMevcutKayitDonmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L97 | 2 | com.liftsafe.unit.service.AsansorDosyaServisiTest#tekrarYuklemedeMevcutKayitDonmeli(boolean)[1] |
| U-AsansorDosyaServisiTest.yeniAnaGerekmeyenSilme | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L107 | 2 | com.liftsafe.unit.service.AsansorDosyaServisiTest#yeniAnaGerekmeyenSilme(boolean)[1] |
| U-AsansorGuncellemeIstegiTest.ondalikSiniriKorunmali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L125 | 2 | com.liftsafe.unit.service.AsansorGuncellemeIstegiTest#ondalikSiniriKorunmali(String)[1] |
| U-AsansorGuncellemeIstegiTest.pozitifTamSayiGerekli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L124 | 4 | com.liftsafe.unit.service.AsansorGuncellemeIstegiTest#pozitifTamSayiGerekli(String)[1] |
| U-AsansorGuncellemeIstegiTest.surumEksikVeyaNegatifOlamaz | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L127 | 1 | com.liftsafe.unit.service.AsansorGuncellemeIstegiTest#surumEksikVeyaNegatifOlamaz |
| U-AsansorGuncellemeIstegiTest.teknikNotSiniriKorunmali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L126 | 1 | com.liftsafe.unit.service.AsansorGuncellemeIstegiTest#teknikNotSiniriKorunmali |
| U-AsansorGuncellemeIstegiTest.zorunluAlanDoluOlmali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L123 | 6 | com.liftsafe.unit.service.AsansorGuncellemeIstegiTest#zorunluAlanDoluOlmali(String)[1] |
| U-AsansorServisiTest.ayniAdliTeknisyenDegisikligiKaydedilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L85 | 1 | com.liftsafe.unit.service.AsansorServisiTest#ayniAdliTeknisyenDegisikligiKaydedilmeli |
| U-AsansorServisiTest.ayniSirketteTekrarEdenKodReddedilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L59 | 1 | com.liftsafe.unit.service.AsansorServisiTest#ayniSirketteTekrarEdenKodReddedilmeli |
| U-AsansorServisiTest.degisiklikYoksaIslemYazilmamali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L74 | 1 | com.liftsafe.unit.service.AsansorServisiTest#degisiklikYoksaIslemYazilmamali |
| U-AsansorServisiTest.detayKayitBilgileriniKorumali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L67 | 1 | com.liftsafe.unit.service.AsansorServisiTest#detayKayitBilgileriniKorumali |
| U-AsansorServisiTest.eskiPersonelAdiKorunmali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L76 | 1 | com.liftsafe.unit.service.AsansorServisiTest#eskiPersonelAdiKorunmali |
| U-AsansorServisiTest.eskiSurumReddedilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L82 | 1 | com.liftsafe.unit.service.AsansorServisiTest#eskiSurumReddedilmeli |
| U-AsansorServisiTest.farkliSirketlerdeAyniKodKullanilabilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L60 | 1 | com.liftsafe.unit.service.AsansorServisiTest#farkliSirketlerdeAyniKodKullanilabilmeli |
| U-AsansorServisiTest.gecerliBilgilerleAsansorOlusturulmali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L58 | 1 | com.liftsafe.unit.service.AsansorServisiTest#gecerliBilgilerleAsansorOlusturulmali |
| U-AsansorServisiTest.gecersizGecmisFiltresiReddedilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L70 | 3 | com.liftsafe.unit.service.AsansorServisiTest#gecersizGecmisFiltresiReddedilmeli(int, int)[1] |
| U-AsansorServisiTest.gecersizTarihIliskileriReddedilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L64 | 1 | com.liftsafe.unit.service.AsansorServisiTest#gecersizTarihIliskileriReddedilmeli |
| U-AsansorServisiTest.gecmisFiltreleriVeSayfalamaAktarilmali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L68 | 1 | com.liftsafe.unit.service.AsansorServisiTest#gecmisFiltreleriVeSayfalamaAktarilmali |
| U-AsansorServisiTest.gelecektekiUretimYiliReddedilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L63 | 1 | com.liftsafe.unit.service.AsansorServisiTest#gelecektekiUretimYiliReddedilmeli |
| U-AsansorServisiTest.guncellemeKayitButunlugunuKorumali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L71 | 1 | com.liftsafe.unit.service.AsansorServisiTest#guncellemeKayitButunlugunuKorumali |
| U-AsansorServisiTest.guncellemedeGerceklesmisTarihlerEsasAlinmali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L79 | 1 | com.liftsafe.unit.service.AsansorServisiTest#guncellemedeGerceklesmisTarihlerEsasAlinmali |
| U-AsansorServisiTest.opsiyonelBilgilerTemizlenebilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L75 | 1 | com.liftsafe.unit.service.AsansorServisiTest#opsiyonelBilgilerTemizlenebilmeli |
| U-AsansorServisiTest.uygunOlmayanPersonelReddedilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L78 | 1 | com.liftsafe.unit.service.AsansorServisiTest#uygunOlmayanPersonelReddedilmeli |
| U-AsansorServisiTest.yazmaCakismasindaGecmisYazilmamali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L83 | 1 | com.liftsafe.unit.service.AsansorServisiTest#yazmaCakismasindaGecmisYazilmamali |
| U-AsansorServisiTest.yazmaSonrasiBilgilerDonmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L84 | 1 | com.liftsafe.unit.service.AsansorServisiTest#yazmaSonrasiBilgilerDonmeli |
| U-AsansorServisiTest.yeniAsansorunUygunluguDegerlendirilmediOlmali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L65 | 1 | com.liftsafe.unit.service.AsansorServisiTest#yeniAsansorunUygunluguDegerlendirilmediOlmali |
| U-DosyaBicimiTest.kesilmisDosyalarReddedilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L138 | 1 | com.liftsafe.service.DosyaBicimiTest#kesilmisDosyalarReddedilmeli |
| U-DosyaBicimiTest.uyumsuzUzantiReddedilmeli | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L136 | 5 | com.liftsafe.service.DosyaBicimiTest#uyumsuzUzantiReddedilmeli(String)[1] |
| U-DosyaBicimiTest.webpBoyutuVeKapsamiDogrulanmali | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L137 | 1 | com.liftsafe.service.DosyaBicimiTest#webpBoyutuVeKapsamiDogrulanmali |
| U-ReviewTest.mockitoBoundary | verified | Doğrulanmış | docs/testing/02-unit-test-envanteri.md#L298 | 1 | com.liftsafe.service.ReviewTest#mockitoBoundary |
