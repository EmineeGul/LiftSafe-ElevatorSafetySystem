# Unit Test envanteri

[PDD-094-B](../reports/094-B-agent.md) · DosyaBicimiTest.uzunDosyaAdindaAltiHarfliUzantiKorunmaz · NFR-03 · 151 birim metodu, 311 çalıştırma.

[PDD-094-A · Güncel envanter](../testing/094-A.csv) · [FR-10 ve NFR-03 kanıtları](../reports/094-A-agent.md). Aşağıdaki geçmiş PDD kayıtları dönemlerine aittir.

[PDD-093-A ek envanteri](../reports/093-A-unit.md) 180 yeni çalıştırmanın sınıflara dağılımını gösterir.

AsansorServisiTest için iki PDD sınıf düzeyinde gösterilir. İlk dokuz testin tarihsel metot eşlemesi doğrulanmadı. Her satır bir Java test metodudur. Parametreli metotların her girdisi ayrı çalışabilir. Beklentiler kaynak koddan alınmıştır. [Raporlanan çalıştırmalar](03-test-sonuclari.md) ayrı gösterilir.

## [GuvenlikYapilandirmasiTest](../../backend/src/test/java/com/liftsafe/config/GuvenlikYapilandirmasiTest.java)

Hedef sınıf [GuvenlikYapilandirmasi](../../backend/src/main/java/com/liftsafe/config/GuvenlikYapilandirmasi.java) · JWT imza ve talep denetimi

| Metot | Tür | Amaç | Beklenen davranış | Gereksinim | PDD |
|---|---|---|---|---|---|
| `gecerliJwtKabulEdilmeli` | Tek | BCrypt ve süreli, imzalı JWT doğrulaması | Geçerli HS256 tokenı kabul edilmeli ve kullanıcı kimliği korunmalıdır | NFR-01 | PDD-013 |
| `bozukJwtReddedilmeli` | Tek | BCrypt ve süreli, imzalı JWT doğrulaması | Bozuk JWT reddedilmelidir | NFR-01 | PDD-013 |
| `farkliAnahtarlaImzalanmisJwtReddedilmeli` | Tek | BCrypt ve süreli, imzalı JWT doğrulaması | Farklı anahtarla imzalanmış JWT reddedilmelidir | NFR-01 | PDD-013 |
| `suresiDolmusJwtReddedilmeli` | Tek | BCrypt ve süreli, imzalı JWT doğrulaması | Süresi geçmiş imzalı JWT reddedilmelidir | NFR-01 | PDD-013 |
| `farkliYayimcininJwtDegeriReddedilmeli` | Tek | BCrypt ve süreli, imzalı JWT doğrulaması | Farklı yayımlayıcıya ait imzalı JWT reddedilmelidir | NFR-01 | PDD-013 |
| `sonaErmeTarihiOlmayanJwtReddedilmeli` | Tek | BCrypt ve süreli, imzalı JWT doğrulaması | Sona erme tarihi olmayan imzalı JWT reddedilmelidir | NFR-01 | PDD-013 |
| `kimlikAlaniOlmayanJwtReddedilmeli` | Tek | BCrypt ve süreli, imzalı JWT doğrulaması | Kullanıcı kimliği olmayan imzalı JWT reddedilmelidir | NFR-01 | PDD-013 |

## [KimlikDogrulamaServisiTest](../../backend/src/test/java/com/liftsafe/unit/service/KimlikDogrulamaServisiTest.java)

Hedef sınıf [KimlikDogrulamaServisi](../../backend/src/main/java/com/liftsafe/service/KimlikDogrulamaServisi.java) · Giriş ve oturum doğrulama

| Metot | Tür | Amaç | Beklenen davranış | Gereksinim | PDD |
|---|---|---|---|---|---|
| `dogruBilgilerleGirisOturumVeJwtDonmeli` | Tek | E-posta ve parola ile giriş, oturum bilgisi | Doğru bilgilerle giriş kullanıcı, şirket ve rolleri döndürmeli ve JWT üretmelidir | FR-01 | PDD-013 |
| `yanlisParolaIleGirisReddedilmeli` | Tek | E-posta ve parola ile giriş, oturum bilgisi | Yanlış parola ile giriş reddedilmeli ve JWT üretilmemelidir | FR-01 | PDD-013 |
| `kayitsizKullaniciGenelHataIleReddedilmeli` | Tek | E-posta ve parola ile giriş, oturum bilgisi | Kayıtsız hesap genel giriş hatasıyla reddedilmeli ve yapay özetle karşılaştırılmalıdır | FR-01 | PDD-013 |
| `uygunOlmayanHesapGenelHataIleReddedilmeli` | Tek | Hesap ve bağlı şirket aktif olmalı, şirket yöneticisinin şirketi bulunmalı | Girişe uygun olmayan hesap genel giriş hatasıyla reddedilmelidir | BR-01 | PDD-013 |
| `uzunParolaHesapSorgulanmadanReddedilmeli` | Tek | E-posta ve parola ile giriş, oturum bilgisi | UTF-8 olarak 72 baytı aşan parola hesap aramasından önce reddedilmelidir | FR-01 | PDD-013 |
| `desteklenenRoluOlmayanKullaniciReddedilmeli` | Tek | Rol ve şirket kapsamı dışındaki erişimi engelleme | Desteklenen rolü olmayan kullanıcı için JWT üretilmemelidir | NFR-02 | PDD-013 |
| `oturumGuncelRollerdenOlusturulmali` | Tek | E-posta ve parola ile giriş, oturum bilgisi | Oturum doğrulanırken güncel kullanıcı rolleri kimlikle yüklenmelidir | FR-01 | PDD-013 |
| `gecersizOturumKimligiSorgulanmamali` | Tek | E-posta ve parola ile giriş, oturum bilgisi | Sayısal olmayan JWT konusu kullanıcı sorgusu yapılmadan reddedilmelidir | FR-01 | PDD-013 |

## [KullaniciServisiTest](../../backend/src/test/java/com/liftsafe/unit/service/KullaniciServisiTest.java)

Hedef sınıf [KullaniciServisi](../../backend/src/main/java/com/liftsafe/service/KullaniciServisi.java) · Hesap uygunluğu ve üyelik

| Metot | Tür | Amaç | Beklenen davranış | Gereksinim | PDD |
|---|---|---|---|---|---|
| `aktifSirketKullanicisiEpostaIleBulunmali` | Tek | E-posta ve parola ile giriş, oturum bilgisi | Aktif şirkete bağlı aktif kullanıcı giriş için bulunabilmelidir | FR-01 | PDD-013 |
| `kayitsizEpostaBulunamamali` | Tek | E-posta ve parola ile giriş, oturum bilgisi | Kayıtlı olmayan e-posta için kayıt bulunamamalıdır | FR-01 | PDD-013 |
| `aktifHesapAktifOlarakDonmeli` | Tek | Hesap ve bağlı şirket aktif olmalı, şirket yöneticisinin şirketi bulunmalı | Aktif hesap aktif olarak dönmelidir | BR-01 | PDD-013 |
| `pasifHesapGirisYapamamali` | Tek | Hesap ve bağlı şirket aktif olmalı, şirket yöneticisinin şirketi bulunmalı | Pasif kullanıcı korumalı istek için yeniden doğrulanamamalıdır | BR-01 | PDD-013 |
| `atanmisRolBulunmali` | Tek | Rol ve şirket kapsamı dışındaki erişimi engelleme | Atanmış rol tam adıyla bulunmalıdır | NFR-02 | PDD-013 |
| `atanmamisRolBulunmamali` | Tek | Rol ve şirket kapsamı dışındaki erişimi engelleme | Atanmamış rol kabul edilmemelidir | NFR-02 | PDD-013 |
| `dogruSirketUyeligindeOlumluDonmeli` | Tek | Rol ve şirket kapsamı dışındaki erişimi engelleme | Kullanıcının kendi şirketine üyeliği doğrulanmalıdır | NFR-02 | PDD-013 |
| `farkliSirketeUyelikReddedilmeli` | Tek | Rol ve şirket kapsamı dışındaki erişimi engelleme | Farklı şirkete üyelik kabul edilmemelidir | NFR-02 | PDD-013 |
| `pasifSirketeBagliKullaniciGirisYapamamali` | Tek | Hesap ve bağlı şirket aktif olmalı, şirket yöneticisinin şirketi bulunmalı | Pasif şirkete bağlı kullanıcı giriş yapamamalıdır | BR-01 | PDD-013 |
| `sirketsizSuperAdminGirisYapabilmeli` | Tek | Hesap ve bağlı şirket aktif olmalı, şirket yöneticisinin şirketi bulunmalı | Şirketsiz SUPER_ADMIN girişe uygun olmalıdır | BR-01 | PDD-013 |
| `sirketsizSirketAdminGirisYapamamali` | Tek | Hesap ve bağlı şirket aktif olmalı, şirket yöneticisinin şirketi bulunmalı | Şirketi olmayan şirket yöneticisi giriş yapamamalıdır | BR-01 | PDD-013 |

## [AsansorServisiTest](../../backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java)

Hedef sınıf [AsansorServisi](../../backend/src/main/java/com/liftsafe/service/AsansorServisi.java) · Kayıt ve düzenleme

| Metot | Tür | Amaç | Beklenen davranış | Gereksinim | PDD |
|---|---|---|---|---|---|
| `gecerliBilgilerleAsansorOlusturulmali` | Tek | Asansör ekleme, filtreleme ve sayfalama | Geçerli bilgilerle asansör kaydedilir ve kod normalize edilir | FR-03 | PDD-016 / PDD-021 |
| `ayniSirketteTekrarEdenKodReddedilmeli` | Tek | Kod aynı şirket içinde harf büyüklüğünden bağımsız benzersiz olmalı | Aynı şirket içinde aynı asansör kodu tekrar kullanılamaz | BR-02 | PDD-016 / PDD-021 |
| `farkliSirketlerdeAyniKodKullanilabilmeli` | Tek | Kod aynı şirket içinde harf büyüklüğünden bağımsız benzersiz olmalı | Farklı şirketler aynı asansör kodunu kullanabilir | BR-02 | PDD-016 / PDD-021 |
| `baskaSirketinAsansoruneErisilememeli` | Tek | Rol ve şirket kapsamı dışındaki erişimi engelleme | Başka şirkete ait asansörün detayına erişilemez | NFR-02 | PDD-016 / PDD-021 |
| `sirketeAitAsansorlerListelenmeli` | Tek | Asansör ekleme, filtreleme ve sayfalama | Asansör listesi oturumdaki şirkete göre filtrelenir ve sayfalanır | FR-03 | PDD-016 / PDD-021 |
| `gelecektekiUretimYiliReddedilmeli` | Tek | Üretim yılı, tarih sırası, zorunlu ve sayısal alanlar doğrulanmalı | Gelecekteki üretim yılı servis tarafından reddedilir | BR-03 | PDD-016 / PDD-021 |
| `gecersizTarihIliskileriReddedilmeli` | Tek | Üretim yılı, tarih sırası, zorunlu ve sayısal alanlar doğrulanmalı | Geçersiz montaj, bakım ve denetim sıraları birlikte bildirilir | BR-03 | PDD-016 / PDD-021 |
| `yeniAsansorunUygunluguDegerlendirilmediOlmali` | Tek | Yeni asansör değerlendirilmemiş başlamalı | Yeni asansörün uygunluk durumu değerlendirilmedi olarak kaydedilir | BR-06 | PDD-016 / PDD-021 |
| `bulunmayanAsansorHataUretmeli` | Tek | Detay ve filtreli işlem geçmişi | Bulunmayan asansör için 404 hatası üretilir | FR-04 | PDD-016 / PDD-021 |
| `detayKayitBilgileriniKorumali` | Tek | Detay ve filtreli işlem geçmişi | Detay, ekler ve isteğe bağlı bilgiler olmadan da genel, konum ve teknik bilgileri döndürür | FR-04 | PDD-016 / PDD-021 |
| `gecmisFiltreleriVeSayfalamaAktarilmali` | Tek | Detay ve filtreli işlem geçmişi | Geçmiş filtresi İstanbul saatinde bitiş gününü içerir ve ikinci sayfayı aktarır | FR-04 | PDD-016 / PDD-021 |
| `yabanciGecmisOkunamamali` | Tek | Rol ve şirket kapsamı dışındaki erişimi engelleme | Şirket kapsamı doğrulanamazsa işlem geçmişine ulaşılmaz | NFR-02 | PDD-016 / PDD-021 |
| `gecersizGecmisFiltresiReddedilmeli` | Parametreli | Detay ve filtreli işlem geçmişi | Ters tarih aralığı ve geçersiz sayfa geçmiş sorgusundan önce reddedilir | FR-04 | PDD-016 / PDD-021 |
| `guncellemeKayitButunlugunuKorumali` | Tek | Asansör düzenleme ve teknisyen atama | Kendi koduyla güncelleme aynı kaydı değiştirir ve yalnızca düzenlenebilir alanları aktarır | FR-05 | PDD-016 / PDD-021 |
| `normalizeKodSirketKapsamindaDenetlenmeli` | Tek | Kod aynı şirket içinde harf büyüklüğünden bağımsız benzersiz olmalı | Kod karşılaştırması mevcut kimliği dışlar ve yalnızca oturum şirketindeki çakışmayı reddeder | BR-02 | PDD-016 / PDD-021 |
| `baskaSirkettekiKodKabulEdilmeli` | Tek | Kod aynı şirket içinde harf büyüklüğünden bağımsız benzersiz olmalı | Başka şirkette kullanılan kod oturum şirketinde boşsa normalize edilerek kaydedilir | BR-02 | PDD-016 / PDD-021 |
| `degisiklikYoksaIslemYazilmamali` | Tek | Eski sürüm reddedilmeli, değişiklik yoksa geçmiş yazılmamalı | Değişmeyen normalize değerler son güncelleyeni ve geçmişi değiştirmez | BR-04 | PDD-016 / PDD-021 |
| `opsiyonelBilgilerTemizlenebilmeli` | Tek | Asansör düzenleme ve teknisyen atama | Boşluk ve null ile isteğe bağlı alanlar ve açık istekle teknisyen ataması temizlenir | FR-05 | PDD-016 / PDD-021 |
| `eskiPersonelAdiKorunmali` | Tek | Asansör düzenleme ve teknisyen atama | Yeni seçim yoksa eski serbest metin personel adı korunur | FR-05 | PDD-016 / PDD-021 |
| `teknisyenSecimiKimlikleYapilmali` | Tek | Asansör düzenleme ve teknisyen atama | Teknisyen adı oturum şirketinin uygun personel listesinden alınır | FR-05 | PDD-016 / PDD-021 |
| `uygunOlmayanPersonelReddedilmeli` | Tek | Asansör düzenleme ve teknisyen atama | Şirketin aktif teknisyen listesinde bulunmayan kimlik atanamaz | FR-05 | PDD-016 / PDD-021 |
| `guncellemedeGerceklesmisTarihlerEsasAlinmali` | Tek | Üretim yılı, tarih sırası, zorunlu ve sayısal alanlar doğrulanmalı | Planlar veritabanındaki gerçekleşmiş tarihlerle karşılaştırılır ve alan hataları birlikte döner | BR-03 | PDD-016 / PDD-021 |
| `kapsamDisiKayitGuncellenememeli` | Tek | Rol ve şirket kapsamı dışındaki erişimi engelleme | Bulunmayan ve şirket dışında kalan asansörler güncellemede aynı 404 yanıtını üretir | NFR-02 | PDD-016 / PDD-021 |
| `yetkisizIslemlerDepoyaUlasmamali` | Tek | Rol ve şirket kapsamı dışındaki erişimi engelleme | Yönetici olmayan kullanıcı güncelleme, geçmiş ve teknisyen sorgusu yapamaz | NFR-02 | PDD-016 / PDD-021 |
| `eskiSurumReddedilmeli` | Tek | Eski sürüm reddedilmeli, değişiklik yoksa geçmiş yazılmamalı | Form sürümü eski ise veri değişmeden 409 döner | BR-04 | PDD-016 / PDD-021 |
| `yazmaCakismasindaGecmisYazilmamali` | Tek | Eski sürüm reddedilmeli, değişiklik yoksa geçmiş yazılmamalı | Yazma sırasında sürüm çakışması olursa başarılı güncelleme geçmişi oluşturulmaz | BR-04 | PDD-016 / PDD-021 |
| `yazmaSonrasiBilgilerDonmeli` | Tek | İşlem aktörü, zamanı ve kayıt sürümünü saklama | Yanıt, yazma sonrası kayıt zamanını ve yeni sürümü içerir | DR-04 | PDD-016 / PDD-021 |
| `ayniAdliTeknisyenDegisikligiKaydedilmeli` | Tek | İşlem aktörü, zamanı ve kayıt sürümünü saklama | Aynı isimli farklı teknisyene geçiş de kişisel kimlik yazmadan geçmişe girer | DR-04 | PDD-016 / PDD-021 |

## [AsansorDosyaServisiTest](../../backend/src/test/java/com/liftsafe/unit/service/AsansorDosyaServisiTest.java)

Hedef sınıf [AsansorDosyaServisi](../../backend/src/main/java/com/liftsafe/service/AsansorDosyaServisi.java) · Eklerin yaşam döngüsü

| Metot | Tür | Amaç | Beklenen davranış | Gereksinim | PDD |
|---|---|---|---|---|---|
| `fotografYuklemeKurali` | Parametreli | En çok 5 fotoğraf ve 25 belge, en fazla bir ana fotoğraf | İlk fotoğraf ana olur, sonraki yüklemede yalnızca açık seçim ana fotoğrafı değiştirir | BR-05 | PDD-021 |
| `fotografSiniriDahilOlmali` | Tek | En çok 5 fotoğraf ve 25 belge, en fazla bir ana fotoğraf | Beşinci fotoğraf tam 5 MiB olduğunda kabul edilir | BR-05 | PDD-021 |
| `belgeYuklenmeli` | Parametreli | Dosya içeriği ve uzunluğunu birlikte saklama | Teknik belge içeriği, türü ve dosya bilgileri korunur | DR-03 | PDD-021 |
| `ayniAdEskiIcerigiDegistirmemeli` | Tek | Fotoğraf ve teknik belge yönetimi | Aynı adlı belgeler ayrı yükleme kimlikleriyle ayrı nesneler olarak kaydedilir | FR-06 | PDD-021 |
| `tekrarYuklemedeMevcutKayitDonmeli` | Parametreli | Asansör ve ekleri istek veya yükleme kimliğiyle tekilleştirme | Aynı yükleme kimliğinin tekrarı dosyayı ve geçmişi çoğaltmaz | DR-02 | PDD-021 |
| `adetSiniriAsilmamali` | Parametreli | En çok 5 fotoğraf ve 25 belge, en fazla bir ana fotoğraf | Adet sınırı dolduğunda dosya okunmadan yükleme reddedilir | BR-05 | PDD-021 |
| `belgeTuruDogrulanmali` | Tek | Dosya adı, içerik ve boyut denetimi | Tanımsız belge türü kaydedilmez | NFR-03 | PDD-021 |
| `bosVeyaSahteIcerikReddedilmeli` | Parametreli | Dosya adı, içerik ve boyut denetimi | Boş dosya ve geçersiz içeriğe sahip güvenilir görünen MIME reddedilir | NFR-03 | PDD-021 |
| `boyutAsimindaIcerikOkunmamali` | Parametreli | Dosya adı, içerik ve boyut denetimi | Boyut sınırını bir bayt aşan dosyanın içeriği belleğe alınmaz | NFR-03 | PDD-021 |
| `okumaHatasiYonetilmeli` | Tek | Dosya adı, içerik ve boyut denetimi | Multipart okuma hatası 400 döndürür ve mevcut ana fotoğrafı değiştirmez | NFR-03 | PDD-021 |
| `kayitHatasindaGecmisOlusmamali` | Tek | Fotoğraf ve teknik belge yönetimi | Depolama hatası çağırana iletilir ve yükleme geçmişi yazılmaz | FR-06 | PDD-021 |
| `anaFotografDegistirilmeli` | Tek | En çok 5 fotoğraf ve 25 belge, en fazla bir ana fotoğraf | Ana seçiminde önce aynı şirket ve asansördeki eski seçim temizlenir | BR-05 | PDD-021 |
| `anaSecimiTekrarlanabilmeli` | Tek | En çok 5 fotoğraf ve 25 belge, en fazla bir ana fotoğraf | Zaten ana olan fotoğrafı tekrar seçmek geçmiş oluşturmaz | BR-05 | PDD-021 |
| `silinenAnaFotografinYerineIlkKalanSecilmeli` | Tek | En çok 5 fotoğraf ve 25 belge, en fazla bir ana fotoğraf | Ana fotoğraf silinince silme uygulanır ve en eski kalan fotoğraf ana yapılır | BR-05 | PDD-021 |
| `yeniAnaGerekmeyenSilme` | Parametreli | En çok 5 fotoğraf ve 25 belge, en fazla bir ana fotoğraf | Son fotoğraf veya ikincil fotoğraf silinince yeni ana seçim kaydı yazılmaz | BR-05 | PDD-021 |
| `belgeSilinmeli` | Tek | Fotoğraf ve teknik belge yönetimi | Belge silme yalnızca bulunan belgeyi ve ilgili geçmişi etkiler | FR-06 | PDD-021 |
| `silmeHatasindaGecmisYazilmamali` | Parametreli | Fotoğraf ve teknik belge yönetimi | Repository silme hatası verirse başarılı işlem kaydı yazılmaz | FR-06 | PDD-021 |
| `dosyaListeleriKapsamliOlmali` | Tek | Fotoğraf ve teknik belge yönetimi | Dosya listeleri şirket kontrolünden sonra metadata döndürür ve boş olabilir | FR-06 | PDD-021 |
| `iceriklerEksiksizDonmeli` | Tek | Dosya içeriği ve uzunluğunu birlikte saklama | Fotoğraf ve belge içerikleri kendi dosya adları ve MIME bilgileriyle döner | DR-03 | PDD-021 |
| `baskaSirketinDosyalariDegistirilememeli` | Tek | Rol ve şirket kapsamı dışındaki erişimi engelleme | Şirket kapsamındaki asansör bulunamazsa metadata ve yazma işlemleri dosya deposuna ulaşmaz | NFR-02 | PDD-021 |
| `yabanciIcerikOkunamamali` | Parametreli | Rol ve şirket kapsamı dışındaki erişimi engelleme | İçerik okurken dosya, asansör ve oturum şirketi birlikte eşleşmelidir | NFR-02 | PDD-021 |
| `eslesmeyenDosyaDegistirilememeli` | Tek | Rol ve şirket kapsamı dışındaki erişimi engelleme | Asansör erişilebilir olsa da başka asansörün veya eksik dosyanın kimliğiyle işlem yapılamaz | NFR-02 | PDD-021 |
| `yetkisizRolReddedilmeli` | Tek | Rol ve şirket kapsamı dışındaki erişimi engelleme | Şirket yöneticisi olmayan kullanıcı dosya sorgularına erişemez | NFR-02 | PDD-021 |

## [AsansorGuncellemeIstegiTest](../../backend/src/test/java/com/liftsafe/unit/service/AsansorGuncellemeIstegiTest.java)

Hedef sınıf [AsansorGuncellemeIstegi](../../backend/src/main/java/com/liftsafe/dto/AsansorGuncellemeIstegi.java) · Düzenleme girdisi

| Metot | Tür | Amaç | Beklenen davranış | Gereksinim | PDD |
|---|---|---|---|---|---|
| `zorunluAlanDoluOlmali` | Parametreli | Üretim yılı, tarih sırası, zorunlu ve sayısal alanlar doğrulanmalı | Zorunlu alan null, boş veya yalnızca boşluk olamaz | BR-03 | PDD-021 |
| `pozitifTamSayiGerekli` | Parametreli | Üretim yılı, tarih sırası, zorunlu ve sayısal alanlar doğrulanmalı | Tam sayılı değerler pozitif olmalı ve Integer sınırını aşmamalı | BR-03 | PDD-021 |
| `ondalikSiniriKorunmali` | Parametreli | Üretim yılı, tarih sırası, zorunlu ve sayısal alanlar doğrulanmalı | Ondalık teknik alanlarda sıfır geçerli, negatif ve aşırı hassas değerler geçersizdir | BR-03 | PDD-021 |
| `teknikNotSiniriKorunmali` | Tek | Üretim yılı, tarih sırası, zorunlu ve sayısal alanlar doğrulanmalı | Teknik notlar en fazla 1000 karakter olabilir | BR-03 | PDD-021 |
| `surumEksikVeyaNegatifOlamaz` | Tek | Eski sürüm reddedilmeli, değişiklik yoksa geçmiş yazılmamalı | Sürüm zorunludur ve ilk sürüm sıfır olabilir | BR-04 | PDD-021 |

## [DosyaBicimiTest](../../backend/src/test/java/com/liftsafe/service/DosyaBicimiTest.java)

Hedef sınıf [DosyaBicimi](../../backend/src/main/java/com/liftsafe/service/DosyaBicimi.java) · Dosya biçimi

| Metot | Tür | Amaç | Beklenen davranış | Gereksinim | PDD |
|---|---|---|---|---|---|
| `guvenliEtiketOlusturulmali` | Tek | Dosya adı, içerik ve boyut denetimi | Dizinler, kontrol karakterleri ve alternatif akış ayırıcıları dosya adından temizlenir | NFR-03 | PDD-021 |
| `uyumsuzUzantiReddedilmeli` | Parametreli | Dosya adı, içerik ve boyut denetimi | JPEG imzası tek başına farklı veya yasak bir uzantıya izin vermez | NFR-03 | PDD-021 |
| `webpBoyutuVeKapsamiDogrulanmali` | Tek | Dosya adı, içerik ve boyut denetimi | WebP sadece fotoğraf olarak ve doğru RIFF uzunluğu ile kabul edilir | NFR-03 | PDD-021 |
| `kesilmisDosyalarReddedilmeli` | Tek | Dosya adı, içerik ve boyut denetimi | Başlığı doğru görünen ancak son imzası eksik dosyalar reddedilir | NFR-03 | PDD-021 |

## [PDD-028](../prompts/028-asansor-arsiv-yonetimi-unit-testleri.md) · Arşiv yönetimi

31 metot, 22 parametreli metot, 86 çalıştırma. [Test raporu](../reports/028-asansor-arsiv-yonetimi-unit-testleri-raporu.md).

### [AsansorArsivDosyaTest](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivDosyaTest.java)

| Metot | Tür | Beklenen davranış | Gereksinim |
|---|---|---|---|
| `arsivdeYazmaEngellenir` | Parametreli | Arşivde ekler değiştirilemez ve dosya depolarına yazılmaz | FR-12 |
| `eklerOkunabilir` | Parametreli | Arşivdeki fotoğraf ve belgenin bilgileri ve içeriği şirket kapsamında okunur | FR-12 |

### [AsansorArsivIstegiTest](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivIstegiTest.java)

| Metot | Tür | Beklenen davranış | Gereksinim |
|---|---|---|---|
| `aciklamaSiniri` | Parametreli | Arşiv açıklaması en çok bin karakter olabilir | FR-11 |
| `bilinmeyenNedenReddedilir` | Tek | Tanınmayan arşiv nedeni JSON dönüşümünde reddedilir | FR-11 |
| `alanHatasi` | Parametreli | Zorunlu alan ve filtre ihlalleri doğru alanda bildirilir | FR-11, FR-12, FR-13, FR-14 |
| `silmeSinirlariGecerli` | Tek | Silme alanlarının üst sınırları geçerli bir istek oluşturur | FR-14 |

### [AsansorArsivPolitikasiTest](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivPolitikasiTest.java)

| Metot | Tür | Beklenen davranış | Gereksinim |
|---|---|---|---|
| `gecersizSureReddedilir` | Parametreli | Yapılandırma alt ve üst sınırı dışında servis kurulamaz | FR-14 |
| `yapilandirilanGunEklenir` | Parametreli | Arşiv süresi İstanbul saatini koruyarak yıl sınırından geçer | FR-14 |
| `saklananTarihYeniAyaraUstundur` | Parametreli | Sınırın bir nanosaniye öncesi, tam anı ve sonrası saklanan tarihe göre değerlendirilir | FR-14 |
| `arsivDisiSilinemez` | Parametreli | Aktif ve pasif asansör doğrudan silinemez | FR-14 |
| `sureDolmadanSilinemez` | Tek | Süre dolmadan ilişkili kayıtlara bakılmadan silme engellenir | FR-14 |
| `sureSonundaSilinemez` | Parametreli | Süre dolsa bile yükümlülük doğrulanamaz, ilişkili kayıt varsa ayrıca bildirilir | FR-14 |
| `silmeDogrulamasi` | Parametreli | Kod, neden ve açık onay ayrı ayrı zorunludur | FR-14 |

### [AsansorArsivServisiTest](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivServisiTest.java)

| Metot | Tür | Beklenen davranış | Gereksinim |
|---|---|---|---|
| `arsivlemeBilgileriKorur` | Parametreli | Yönetici kaydı önceki durum, gerekçe, ekler ve teknik bilgiler korunarak arşivler | FR-11 |
| `geriYuklemeKimligiVeDurumuKorur` | Parametreli | Süre öncesi ve sonrası dönüş eski durumu getirir ve arşiv alanlarını temizler | FR-13 |
| `digerAciklamaGerektirir` | Parametreli | Diğer nedeni anlamlı açıklama olmadan kaydedilemez | FR-11 |
| `tekrarArsivlenemez` | Tek | İkinci arşivleme mevcut tarihi ve açıklamayı değiştiremez | FR-11 |
| `arsivDisindanDonulemez` | Parametreli | Arşiv dışındaki kayıt geri yüklenemez | FR-13 |
| `arsivdeDuzenlemeEngellenir` | Tek | Arşiv kaydında güncelleme kontrolü form işlenmeden önce devreye girer | FR-12 |
| `eskiSurumReddedilir` | Parametreli | Sürüm çakışması değişiklik ve geçmiş yazımını engeller | FR-11, FR-12, FR-13, FR-14 |
| `digerSirketKaydaErisemez` | Parametreli | Başka şirketin oturumunda kapsam dışı kayıt bulunamadı olarak döner | FR-11, FR-12, FR-13, FR-14 |
| `olmayanKayitReddedilir` | Parametreli | Bulunmayan asansörde değişiklik yapılmaz | FR-11, FR-12, FR-13, FR-14 |
| `yetkisizIslemReddedilir` | Parametreli | Teknisyen ve şirketi olmayan yönetici veri katmanına ulaşamaz | FR-11, FR-12, FR-13, FR-14 |
| `depoHatasiIletilir` | Tek | Kilit sorgusunun hatası yutulmaz ve başarılı işlem kaydı yazılmaz | FR-11, FR-12, FR-13, FR-14 |
| `kodSirketBazindaKorunur` | Parametreli | Arşiv kodu normalize edilerek kendi şirketinde korunur, diğer şirkette kullanılabilir | FR-11, FR-13 |

### [AsansorArsivSorguTest](../../backend/src/test/java/com/liftsafe/unit/service/AsansorArsivSorguTest.java)

| Metot | Tür | Beklenen davranış | Gereksinim |
|---|---|---|---|
| `arsivKosullariVeSayfaAktarilir` | Parametreli | Arşiv filtresi oturum şirketi, gün, neden, kaçışlı arama ve süreyi birleştirir | FR-11, FR-12, FR-14 |
| `operasyonArsiviDislar` | Tek | Normal liste oturum şirketinde yalnızca arşiv tarihi boş kayıtları ister | FR-11, FR-12, FR-14 |
| `bosArsivVarsayilanlari` | Tek | Boş arşiv varsayılan tarih sırası ve sıfır sayaçlarla döner | FR-12 |
| `gecersizYilReddedilir` | Parametreli | Desteklenmeyen arşiv yılı sorgu çalıştırmadan reddedilir | FR-11, FR-12, FR-14 |
| `arsivGecmisiOkunur` | Tek | Arşivlenmiş asansörün geçmişi aynı şirket ve İstanbul gün sınırlarıyla okunur | FR-12 |
| `panelSayaclariAyriKalir` | Parametreli | Panel şirketin operasyon ve bakım sayaçlarını arşiv sayısından ayrı aktarır | FR-11 |

## Bakım yönetimi · [PDD-030](../prompts/030-bakim-yonetimi-ve-listeleme-unit-testleri.md) · [Test raporu](../reports/030-bakim-yonetimi-ve-listeleme-unit-testleri-raporu.md)

| Sınıf | Metot | Çalıştırma | Gereksinim ve doğrulanan davranış |
|---|---|---:|---|
| BakimServisiTest | oturumKapsaminiKorur | 1 | NFR-07, BR-07 · Beş çağrıda oturum şirketi ve İstanbul gece yarısı, varsayılan sayfa 1 ve boyut 10 |
| BakimServisiTest | birlesikFiltreleriKabulEder | 1 | FR-15, NFR-07 · Başka oturumda filtre kimliklerinden bağımsız kapsam, eşit tarihler, 200 karakter, boyut 50 |
| BakimServisiTest | yetkisizErisimiReddeder | 3 | NFR-07 · Oturum, şirket veya rol yoksa 403 ve sıfır sorgu |
| BakimServisiTest | hataliFiltreyiReddeder | 6 | FR-15, NFR-07 · Ters aralık, 201 karakter, iki sıfır kimlik, sıfır sayfa veya boyut 20 için sorgusuz 400 |
| BakimRepositoryTest | filtreleriVeSayfalariHesaplar | 1 | FR-15, NFR-07 · Arama kırpma, bağlı filtreler, tarih sırası, ortak sayım koşulu, 51 kayıtta 25’lik üçüncü sayfa |
| BakimRepositoryTest | bosListeyiOlusturur | 1 | FR-15 · Boş arama, varsayılan sıra, ilk ofset ve sıfır sayfa |
| BakimRepositoryTest | durumlariToplar | 1 | FR-15 · Beş grubun toplamı, beş gecikme ve üç farklı asansör ayrımı |
| BakimRepositoryTest | bosOzetiTamamlar | 1 | FR-15 · Grup yokken tüm sayaçların sıfırlanması |
| BakimRepositoryTest | yilGecisindeIlkAyiBulur | 1 | FR-15 · 17 Ocak 2026 için başlangıç 1 Ağustos 2025 |
| BakimRepositoryTest | gecmisSecenekleriniAyirir | 1 | FR-15, NFR-07 · İki şirket kapsamlı sorgudan gelen etiketli seçeneklerin ayrı listelerde korunması |
| AsansorArsivServisiTest | acikBakimArsiviEngeller | 1 | BR-07 · Şirket ve asansör bazında açık bakım varsa 409, değişmeyen durum ve tarihler, geçmiş yazımı yok |

## [PDD-032](../reports/032-yeni-bakim-planlama-unit-testleri-raporu.md) · [BakimPlanlamaServisiTest](../../backend/src/test/java/com/liftsafe/unit/service/BakimPlanlamaServisiTest.java)

| Sınıf | Metot | Çalıştırma | Gereksinim ve doğrulanan davranış |
|---|---|---:|---|
| BakimPlanlamaServisiTest | duzelticiBakimPlanlar | 1 | FR-16,DR-06 · Numara, ilişkiler, 75 dakika, plan durumu, şablon ve geçmiş |
| BakimPlanlamaServisiTest | sirketKimligiGerekir | 1 | NFR-08 · Null kimlikle 403 |
| BakimPlanlamaServisiTest | erisilemeyenKaynagiReddeder | 2 | NFR-08 · Asansör veya teknisyen yok |
| BakimPlanlamaServisiTest | zamaniDogrular | 5 | BR-08 · Geçmiş ve geçersiz aralık |
| BakimPlanlamaServisiTest | cakismayiReddeder | 5 | BR-08 · Kısmi, tam ve saatsiz çakışma |
| BakimPlanlamaServisiTest | bitisikGorevleriAyirir | 1 | BR-08 · Bitişik görev ve teknisyen programı |
| BakimPlanlamaServisiTest | tekrarYazmaz | 1 | NFR-08 · Tek kayıt ve geçmiş |
| BakimPlanlamaServisiTest | sablonGerekir | 1 | DR-06 · Eşleşmeyen şablon |
| BakimPlanlamaServisiTest | belgeyiBaglar | 1 | FR-16 · Referans raporu ve bir dakikalık süre |
| BakimPlanlamaServisiTest | gecersizBelgeyiReddeder | 1 | DR-06 · 415 ve geçmiş yok |
| BakimPlanlamaServisiTest | belgeSinirlariniUygular | 4 | FR-16 · Adet, kategori, tekil ve toplam boyut |
| BakimPlanlamaServisiTest | ilkAcikGoreviSorgular | 1 | FR-16 · Şirket ve asansör kapsamlı minimum tarih sorgusu |

## [PDD-034](../reports/034-bakim-detay-unit-testleri-raporu.md) · FR-17

| Sınıf | Metot | Çalıştırma | Kapsam |
|---|---|---:|---|
| BakimServisiTest | detayBelgeVeGecmisiYetkisizOkutmaz | 3 | Oturum, şirket ve rol |
| BakimServisiTest | sirketKapsamindaBulunmayanDetayVeBelgeyiGizler | 1 | Kapsam ve 404 |
| BakimServisiTest | bosGecmisiBulunamayanBakimdanAyirir | 1 | Boş sonuç, 404 ve sayfa varsayılanları |
| BakimServisiTest | gecersizGecmisFiltresiniSorgudanOnceReddeder | 6 | Geçersiz filtreler ve sayfalama |
| BakimRepositoryTest | detayPlanKopyasiniVeKayitliSurecVerileriniSecer | 1 | Detay eşleyicisi, kopya ve süreç sorgusu |
| BakimRepositoryTest | belgeyiYalnizAyniSirketVeBakimIleEsler | 1 | Şirket, bakım ve belge koşulları |
| BakimRepositoryTest | bakimKapsamDisindaysaGecmisSecenekleriniBileOkumaz | 1 | Kapsam dışı geçmiş |
| BakimRepositoryTest | gecmisIstanbulGununuVeFiltreleriSayimlaBirlikteUygular | 1 | Gün sınırları, filtreler ve son sayfa |

## [PDD-036](../reports/036-bakim-gerceklestirme-unit-testleri-raporu.md) · FR-07

[BakimGerceklestirmeTest](../../backend/src/test/java/com/liftsafe/unit/service/BakimGerceklestirmeTest.java)

| Kapsam | Metotlar | Yürütme |
|---|---|---:|
| Başlatma ve yetki | `atananTeknisyenBirKezBaslatir`, `rolAtamaVeSirketSiniriniKorur`, `kapaliVeyaGecikmisGoreviBaslatmaz` | 5 |
| Kontrol ve tamamlanmış bakım | `kontroluKaydederVeEskiSurumuReddeder`, `gecersizAciklamaVeyaIzniReddeder`, `tamamlanmisBakimdaKontrolVeKanitDegismez` | 8 |
| Teknik bulgu | `eksikBulguBilgileriniReddeder`, `yalnizSorunluMaddeyeTekAcikBulguOlusturur` | 6 |
| Kanıt | `kanitiMaddeyeBaglar`, `hataliPdfYapisiVeBoyutAsimindaKanitYazmaz` | 4 |
| Taslak ve sonuç | `eksikTaslagiSaklarEskiSurumleEzmez`, `kontrolVeBulguyaGoreOnerir` | 6 |
| Tamamlama | `eksigiBildirirVeTamamlamaz`, `onayGuncelSurumVeOnerilenSonucGerekir`, `acikBulguylaBirKezTamamlarVeIstanbulTarihiniKullanir` | 9 |

## [PDD-038](../reports/038-bakim-duzenleme-unit-testleri-raporu.md) · BakimGuncellemeTest · 16 metot, 32 yürütme

| Kapsam | Metotlar | Yürütme |
|---|---|---:|
| Yetki, şirket ve durum | `yetkisizBelgeSilinemez`, `baskaSirketinBakiminaErisemez`, `kapaliVeyaDevamEdenBakimiKorur` | 7 |
| Alan koruması, geçmiş ve değişiklik olmayan istek | `yalnizDegisenBilgileriYazar`, `normalizasyonSonrasiFarkYoksaYazmaz` | 3 |
| Tarih, saat, teknisyen, çakışma, kendi kaydı hariç tutma ve süre | `gecersizYeniAraligiReddeder`, `uygunOlmayanTeknisyeniReddeder`, `digerGorevleCakismayiReddeder`, `kendiKaydiniHaricTutupSureyiHesaplar` | 8 |
| Tür, teknik işlem, şablon onayı ve gerekçe | `sablonKosullariniDenetler`, `uyumsuzSablondaGecmisYazmaz`, `gerekceZorunluluguVeSiniri` | 7 |
| Belge kapsamı, dosya doğrulama ve şablon geçmişi | `baskaBakiminBelgesiniKaldiramaz`, `kategoriEksigiBozukPdfVeAdetAsiminiReddeder`, `onayliSablonVeBelgeDegisikliginiYenidenOkuyupKaydeder` | 5 |
| Sürüm denetimi | `eskiSurumVeyaBasarisizKosulluYazmadaBelgeyeDokunmaz` | 2 |

## [PDD-040](../reports/040-ariza-yonetimi-ve-listeleme-unit-testleri-raporu.md) · JUnit 5 ve Mockito

- Pdd040ArizaTest · 29/29 başarılı. Yetki, şirket, filtre, sıralama, sayfalama, grafik dönemi, istatistik eşleme ve aktarım.
- Pdd040ArizaAktarimiTest · 14/14 başarılı. CSV kaçışları, Excel metin hücreleri ve atanmış personelde boş müdahale süresi.

## [PDD-042](../reports/042-yeni-ariza-kaydi-unit-testleri-raporu.md) · Pdd042ArizaKaydiTest

| Metot | İş kuralı | Yürütme |
|---|---|---|
| zorunluAlanlarVePersonelsizBildirim | Zorunlu alanlar ve atamasız geçerli DTO | 1 |
| atamaMudahaleBaslatmazVeRiskBildirimiAsansoreYazilmaz | Kritik kayıt, bitişik görevler, bekleme durumu, riskin yalnız arızaya yazılması | 1 |
| teknisyenKayitAcamazVeBildirimDosyasiOkuyamaz | Teknisyene kayıt, belge listesi ve içerik yasağı | 1 |
| arsivlenmisAsansorAktifKayitSorgusundanDonmezseYazilmaz | Şirket kapsamlı aktif asansör kontrolü sonuçsuzsa kayıt engeli | 1 |
| bakimOturumSirketiVeSecilenAsansorlaEslesmeli | Bakımın şirket ve asansörle eşleşmesi | 1 |
| bosGerekceReddedilir | Yüksek ve kritik öncelikte boş gerekçe | 2 |
| gelecektekiTespitVeGecmisPlanReddedilir | Gelecekte tespit ve geçmişte müdahale | 1 |
| birDakikalikCakismaBileKaydiEngeller | Bakım ve arıza ile bir dakikalık çakışma | 2 |
| ayniIstekteKayitVeBelgelerTekrarYazilmaz | Tekrar isteğinde ikinci kayıt ve ek yazılmaması | 1 |
| onMbUstuDosyaOkunmadanReddedilir | 10 MB üstü dosyanın okunmadan reddi | 1 |
| pngIcerigiFarkliMimeIleBildirilemez | PNG için yanlış MIME bildirimi | 1 |
| belgeIcerigiSirketArizaVeDosyaKapsamindaAranir | Şirket, arıza ve belge kimlikleriyle içerik erişimi | 1 |

## [ReviewTest](../../backend/src/test/java/com/liftsafe/service/ReviewTest.java)

Hedef sınıf [RolServisi](../../backend/src/main/java/com/liftsafe/service/RolServisi.java) · Rol varlık sorgusu

| Metot | Tür | Amaç | Beklenen davranış | Gereksinim | PDD |
|---|---|---|---|---|---|
| `mockitoBoundary` | Mockito | Rol varlığını sorgulama | Depo TEKNISYEN için true döndürdüğünde servis true döndürür | DR-01 | PDD-078-D |
