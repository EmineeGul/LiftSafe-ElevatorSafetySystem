# Veri sözlüğü

V5 sonrası tanımlar. NULL sütunu boş değere izin verilip verilmediğini gösterir. Birleşik kurallar katılan sütunlarda tekrar gösterilir. Çizgi açık bir tanım bulunmadığını belirtir.

| Tablo | Sütun | Tip | NULL | Varsayılan / üretim | Kısıt | Amaç |
|---|---|---|---|---|---|---|
| `sirketler` | `id` | BIGINT | Hayır | ALWAYS IDENTITY | `PRIMARY KEY` | Kayıt kimliği |
| `sirketler` | `ad` | VARCHAR(255) | Hayır | — | — | Görünen ad |
| `sirketler` | `vergi_no` | VARCHAR(20) | Hayır | — | `UNIQUE` | Vergi kimliği |
| `sirketler` | `eposta` | VARCHAR(254) | Evet | — | — | İletişim adresi |
| `sirketler` | `telefon` | VARCHAR(32) | Evet | — | — | Telefon |
| `sirketler` | `adres` | TEXT | Evet | — | — | Adres |
| `sirketler` | `aktif` | BOOLEAN | Hayır | TRUE | — | Kullanıma açık mı |
| `sirketler` | `olusturma_tarihi` | TIMESTAMPTZ | Hayır | CURRENT_TIMESTAMP | — | Kayıt zamanı |
| `kullanicilar` | `id` | BIGINT | Hayır | ALWAYS IDENTITY | `PRIMARY KEY` | Kayıt kimliği |
| `kullanicilar` | `sirket_id` | BIGINT | Evet | — | `REFERENCES sirketler (id)` | Bağlı şirket |
| `kullanicilar` | `ad` | VARCHAR(100) | Hayır | — | — | Görünen ad |
| `kullanicilar` | `soyad` | VARCHAR(100) | Hayır | — | — | Soyad |
| `kullanicilar` | `eposta` | VARCHAR(254) | Hayır | — | `UNIQUE lower(eposta)` | İletişim adresi |
| `kullanicilar` | `parola` | TEXT | Hayır | — | — | BCrypt özeti |
| `kullanicilar` | `aktif` | BOOLEAN | Hayır | TRUE | — | Kullanıma açık mı |
| `kullanicilar` | `parola_degistirilmeli` | BOOLEAN | Hayır | TRUE | — | Parola yenileme zorunluluğu |
| `kullanicilar` | `olusturma_tarihi` | TIMESTAMPTZ | Hayır | CURRENT_TIMESTAMP | — | Kayıt zamanı |
| `roller` | `id` | BIGINT | Hayır | ALWAYS IDENTITY | `PRIMARY KEY` | Kayıt kimliği |
| `roller` | `ad` | VARCHAR(50) | Hayır | — | `UNIQUE` | Görünen ad |
| `kullanici_rolleri` | `kullanici_id` | BIGINT | Hayır | — | `REFERENCES kullanicilar (id)` · `PRIMARY KEY (kullanici_id, rol_id)` | İlgili kullanıcı |
| `kullanici_rolleri` | `rol_id` | BIGINT | Hayır | — | `REFERENCES roller (id)` · `PRIMARY KEY (kullanici_id, rol_id)` | Atanan yetki grubu |
| `asansorler` | `id` | BIGINT | Hayır | ALWAYS IDENTITY | `PRIMARY KEY` | Kayıt kimliği |
| `asansorler` | `sirket_id` | BIGINT | Hayır | — | `REFERENCES sirketler (id)` · `UNIQUE (sirket_id, istek_id)` · `UNIQUE sirket_id, lower(kod)` | Bağlı şirket |
| `asansorler` | `olusturan_id` | BIGINT | Hayır | — | `REFERENCES kullanicilar (id)` | Kaydı açan kullanıcı |
| `asansorler` | `istek_id` | UUID | Hayır | — | `UNIQUE (sirket_id, istek_id)` | Yinelenen kayıt isteğini tanıma |
| `asansorler` | `kod` | VARCHAR(60) | Hayır | — | `CHECK (btrim(kod) <> '')` · `UNIQUE sirket_id, lower(kod)` | Şirket içi tanımlayıcı |
| `asansorler` | `ad` | VARCHAR(160) | Hayır | — | `CHECK (btrim(ad) <> '')` | Görünen ad |
| `asansorler` | `marka` | VARCHAR(120) | Hayır | — | `CHECK (btrim(marka) <> '')` | Marka |
| `asansorler` | `model` | VARCHAR(120) | Hayır | — | `CHECK (btrim(model) <> '')` | Model |
| `asansorler` | `seri_numarasi` | VARCHAR(120) | Evet | — | — | Üretici seri numarası |
| `asansorler` | `uretim_yili` | INTEGER | Evet | — | `CHECK (uretim_yili > 0)` | Üretim yılı |
| `asansorler` | `montaj_tarihi` | DATE | Evet | — | `CHECK (hizmete_baslama >= montaj_tarihi)` | Montaj tarihi |
| `asansorler` | `hizmete_baslama` | DATE | Evet | — | `CHECK (hizmete_baslama >= montaj_tarihi)` | Devreye alma tarihi |
| `asansorler` | `bina` | VARCHAR(200) | Hayır | — | `CHECK (btrim(bina) <> '')` | Bina adı |
| `asansorler` | `bina_turu` | VARCHAR(50) | Evet | — | `CHECK (bina_turu IN ('Konut', 'İş Merkezi', 'Alışveriş Merkezi', 'Hastane', 'Otel', 'Kamu Binası', 'Eğitim Kurumu', 'Diğer'))` | Yapı sınıfı |
| `asansorler` | `il` | VARCHAR(100) | Evet | — | `CHECK (ilce IS NULL OR il IS NOT NULL)` | Bulunduğu il |
| `asansorler` | `ilce` | VARCHAR(100) | Evet | — | `CHECK (ilce IS NULL OR il IS NOT NULL)` | Bulunduğu ilçe |
| `asansorler` | `mahalle` | VARCHAR(120) | Evet | — | — | Mahalle |
| `asansorler` | `blok_numarasi` | VARCHAR(80) | Evet | — | — | Bina bloğu |
| `asansorler` | `adres` | VARCHAR(1000) | Hayır | — | `CHECK (btrim(adres) <> '')` | Adres |
| `asansorler` | `bina_ici_konum` | VARCHAR(250) | Evet | — | — | Bina içindeki yer |
| `asansorler` | `tur` | VARCHAR(30) | Evet | — | `CHECK (tur IN ('Elektrikli', 'Hidrolik', 'Diğer'))` | Tahrik türü |
| `asansorler` | `kullanim_turu` | VARCHAR(50) | Evet | — | `CHECK (kullanim_turu IN ('Yolcu Asansörü', 'Yük Asansörü', 'Yolcu ve Yük Asansörü', 'Sedye Asansörü', 'Servis Asansörü', 'Diğer'))` | Taşıma amacı |
| `asansorler` | `kapasite` | INTEGER | Evet | — | `CHECK (kapasite > 0)` | Taşıma kapasitesi |
| `asansorler` | `kisi_sayisi` | INTEGER | Evet | — | `CHECK (kisi_sayisi > 0)` | Azami kişi sayısı |
| `asansorler` | `durak_sayisi` | INTEGER | Evet | — | `CHECK (durak_sayisi > 0)` | Durak adedi |
| `asansorler` | `seyir_mesafesi` | NUMERIC(16, 6) | Evet | — | `CHECK (seyir_mesafesi >= 0)` | Seyir mesafesi |
| `asansorler` | `nominal_hiz` | NUMERIC(16, 6) | Evet | — | `CHECK (nominal_hiz >= 0)` | Nominal hız |
| `asansorler` | `makine_dairesi` | VARCHAR(30) | Evet | — | `CHECK (makine_dairesi IN ('Makine Daireli', 'Makine Dairesiz'))` | Makine dairesi |
| `asansorler` | `kapi_turu` | VARCHAR(30) | Evet | — | `CHECK (kapi_turu IN ('Otomatik', 'Yarı Otomatik', 'Manuel'))` | Kapı mekanizması |
| `asansorler` | `kontrol_sistemi` | VARCHAR(200) | Evet | — | — | Kontrol sistemi |
| `asansorler` | `son_bakim` | DATE | Evet | — | `CHECK (sonraki_bakim >= son_bakim)` | Son bakım tarihi |
| `asansorler` | `bakim_periyodu` | VARCHAR(30) | Evet | — | `CHECK (bakim_periyodu IN ('Aylık', 'İki Aylık', 'Üç Aylık', 'Altı Aylık', 'Yıllık'))` | Bakım sıklığı |
| `asansorler` | `sonraki_bakim` | DATE | Evet | — | `CHECK (sonraki_bakim >= son_bakim)` | Planlanan bakım tarihi |
| `asansorler` | `son_denetim` | DATE | Evet | — | `CHECK (sonraki_denetim >= son_denetim)` | Son denetim tarihi |
| `asansorler` | `sonraki_denetim` | DATE | Evet | — | `CHECK (sonraki_denetim >= son_denetim)` | Planlanan denetim tarihi |
| `asansorler` | `teknik_personel` | VARCHAR(200) | Evet | — | — | Personel adı |
| `asansorler` | `teknik_notlar` | VARCHAR(1000) | Evet | — | — | Teknik notlar |
| `asansorler` | `kayit_durumu` | VARCHAR(16) | Hayır | AKTIF | arsiv_tutarliligi | AKTIF, PASIF veya ARSIVLENMIS |
| asansorler | onceki_durum | VARCHAR(8) | Evet | — | AKTIF / PASIF | Dönüş durumu |
| asansorler | arsiv_tarihi | TIMESTAMPTZ | Evet | — | Arşivde zorunlu | Arşiv anı |
| asansorler | arsivleyen_id | BIGINT | Evet | — | FK kullanicilar.id | İşlemi yapan |
| asansorler | arsiv_nedeni | VARCHAR(32) | Evet | — | SOZLESME, DEVIR, GECICI, HIZMET_DISI, DIGER | Gerekçe |
| asansorler | arsiv_aciklamasi | VARCHAR(1000) | Evet | — | DIGER için zorunlu | Açıklama |
| asansorler | silme_tarihi | TIMESTAMPTZ | Evet | — | ≥ arsiv_tarihi | En erken değerlendirme anı |
| `asansorler` | `uygunluk` | VARCHAR(24) | Hayır | 'DEGERLENDIRILMEDI' | `CHECK (uygunluk IN ('UYGUN', 'KOSULLU', 'UYGUNSUZ', 'DEGERLENDIRILMEDI'))` | Değerlendirme sonucu |
| `asansorler` | `olusturma_tarihi` | TIMESTAMPTZ | Hayır | CURRENT_TIMESTAMP | — | Kayıt zamanı |
| `asansorler` | `guncelleme_tarihi` | TIMESTAMPTZ | Hayır | CURRENT_TIMESTAMP | — | Son düzenleme zamanı |
| `asansorler` | `surum` | BIGINT | Hayır | 0 | `CHECK (surum >= 0)` | Eşzamanlı yazma kontrolü |
| `asansorler` | `guncelleyen_id` | BIGINT | Evet | — | `REFERENCES kullanicilar(id)` | Son düzenleyen |
| `asansorler` | `teknisyen_id` | BIGINT | Evet | — | `REFERENCES kullanicilar(id)` | Atanan teknisyen |
| `asansor_fotograflari` | `id` | BIGINT | Hayır | ALWAYS IDENTITY | `PRIMARY KEY` | Kayıt kimliği |
| `asansor_fotograflari` | `asansor_id` | BIGINT | Hayır | — | `REFERENCES asansorler (id) ON DELETE RESTRICT` · `UNIQUE (asansor_id, yukleme_id)` · `UNIQUE asansor_id WHERE ana` | İlgili asansör |
| `asansor_fotograflari` | `yukleme_id` | UUID | Hayır | — | `UNIQUE (asansor_id, yukleme_id)` | Tekrarlanan yüklemeyi tanıma |
| `asansor_fotograflari` | `dosya_adi` | VARCHAR(255) | Hayır | — | — | Dosya etiketi |
| `asansor_fotograflari` | `icerik_turu` | VARCHAR(32) | Hayır | — | `CHECK (icerik_turu IN ('image/jpeg', 'image/png', 'image/webp'))` | MIME türü |
| `asansor_fotograflari` | `boyut` | INTEGER | Hayır | — | `CHECK (boyut BETWEEN 1 AND 5242880)` | Bayt uzunluğu |
| `asansor_fotograflari` | `icerik` | BYTEA | Hayır | — | `CHECK (octet_length(icerik) = boyut)` | Ham dosya baytları |
| `asansor_fotograflari` | `yukleme_tarihi` | TIMESTAMPTZ | Hayır | CURRENT_TIMESTAMP | — | Yükleme zamanı |
| `asansor_fotograflari` | `ana` | BOOLEAN | Hayır | FALSE | `UNIQUE asansor_id WHERE ana` | Kapak fotoğrafı mı |
| `asansor_belgeleri` | `id` | BIGINT | Hayır | ALWAYS IDENTITY | `PRIMARY KEY` | Kayıt kimliği |
| `asansor_belgeleri` | `asansor_id` | BIGINT | Hayır | — | `REFERENCES asansorler (id) ON DELETE RESTRICT` · `UNIQUE (asansor_id, yukleme_id)` | İlgili asansör |
| `asansor_belgeleri` | `yukleme_id` | UUID | Hayır | — | `UNIQUE (asansor_id, yukleme_id)` | Tekrarlanan yüklemeyi tanıma |
| `asansor_belgeleri` | `dosya_adi` | VARCHAR(255) | Hayır | — | — | Dosya etiketi |
| `asansor_belgeleri` | `icerik_turu` | VARCHAR(32) | Hayır | — | `CHECK (icerik_turu IN ('application/pdf', 'image/jpeg', 'image/png'))` | MIME türü |
| `asansor_belgeleri` | `boyut` | INTEGER | Hayır | — | `CHECK (boyut BETWEEN 1 AND 10485760)` | Bayt uzunluğu |
| `asansor_belgeleri` | `icerik` | BYTEA | Hayır | — | `CHECK (octet_length(icerik) = boyut)` | Ham dosya baytları |
| `asansor_belgeleri` | `yukleme_tarihi` | TIMESTAMPTZ | Hayır | CURRENT_TIMESTAMP | — | Yükleme zamanı |
| `asansor_belgeleri` | `belge_turu` | VARCHAR(50) | Hayır | — | `CHECK (belge_turu IN ('Asansör Tescil Belgesi', 'CE Uygunluk Belgesi', 'Teknik Doküman', 'Bakım Raporu', 'Periyodik Kontrol Raporu', 'Diğer'))` | Belge kategorisi |
| `asansor_islem_gecmisi` | `id` | BIGINT | Hayır | BY DEFAULT IDENTITY | `PRIMARY KEY` | Kayıt kimliği |
| `asansor_islem_gecmisi` | `asansor_id` | BIGINT | Hayır | — | `REFERENCES asansorler(id)` | İlgili asansör |
| `asansor_islem_gecmisi` | `kullanici_id` | BIGINT | Hayır | — | `REFERENCES kullanicilar(id)` | İlgili kullanıcı |
| `asansor_islem_gecmisi` | `islem_turu` | VARCHAR(64) | Hayır | — | `CHECK (btrim(islem_turu) <> '')` | Olay türü |
| `asansor_islem_gecmisi` | `aciklama` | TEXT | Hayır | — | `CHECK (btrim(aciklama) <> '')` | İşlem özeti |
| `asansor_islem_gecmisi` | `islem_tarihi` | TIMESTAMPTZ | Hayır | CURRENT_TIMESTAMP | — | İşlem zamanı |

## V5 · asansor_silme_denetimi

Zorunlu BIGINT alanları asansor_id (PK), sirket_id ve kullanici_id ile zorunlu silindi (TIMESTAMPTZ, varsayılan CURRENT_TIMESTAMP) alanından oluşur. FK içermez. Başarılı fiziksel silme henüz mümkün olmadığından kayıt üretilmez. Serbest metin veya dosya saklanmaz.

## PDD-029 · V6 · DR-05

Yıldız zorunlu alanı belirtir. Kimlikler bigint identity birincil anahtardır.

| Tablo | Alanlar | Tür ve kural |
|---|---|---|
| bakimlar | id*, sirket_id*, asansor_id* | bigint, şirket ve aynı şirketteki asansör |
| bakimlar | bakim_numarasi* | varchar(60), boş olamaz, şirketle benzersiz |
| bakimlar | bakim_turu*, bakim_durumu*, oncelik* | varchar(32), varchar(20), varchar(10). Dört tür, dört temel durum, dört öncelik. GECIKTI saklanmaz |
| bakimlar | planlanan_tarih*, baslama_tarihi, tamamlanma_tarihi, iptal_tarihi | date, bitiş ve iptal başlangıçtan önce olamaz |
| bakimlar | sorumlu_personel_id, olusturan_kullanici_id*, guncelleyen_kullanici_id | bigint, aynı şirketteki kullanıcılar |
| bakimlar | bakim_sonucu | varchar(40), yalnız tamamlandığında gerçekleşme tarihiyle birlikte zorunlu |
| bakimlar | aciklama, iptal_nedeni | text |
| bakimlar | olusturma_tarihi*, guncelleme_tarihi | timestamptz, oluşturma varsayılanı now() |
| bakimlar | version* | bigint, başlangıç 0 |
| bakim_islem_gecmisi | id*, sirket_id*, bakim_id*, kullanici_id* | bigint, şirketle birlikte bakım ve aktör FK |
| bakim_islem_gecmisi | islem_turu*, onceki_durum, yeni_durum, aciklama | varchar(80), iki varchar(20), text |
| bakim_islem_gecmisi | islem_tarihi* | timestamptz, varsayılan now(). Güncelleme, silme ve TRUNCATE tetikleyiciyle engellenir |

## DR-06 · [PDD-031](../prompts/031-yeni-bakim-planlama-modulu.md) · [Geliştirme raporu](../reports/031-yeni-bakim-planlama-modulu-raporu.md)

| Tablo | Alan ve kural |
|---|---|
| bakim_sablonlari | id bigint kimlik, ad varchar(120) ve surum pozitif integer birlikte tekil, tur varchar(32), isteğe bağlı asansor_turu varchar(30), kategoriler boş olmayan JSONB dizi, ortak boolean varsayılan false |
| bakimlar | istek_id UUID şirket içinde tekil, bakim_basligi varchar(160), planlanan_baslangic_saati ve tahmini_bitis_saati time, tahmini_sure_dakika pozitif integer, ozel_talimatlar varchar(1000), sablon_id bigint FK, sablon_kopyasi JSONB nesne |
| bakim_belgeleri | id bigint kimlik, sirket_id ve bakim_id birlikte bakimlar FK, kategori varchar(40), ad varchar(255), mime varchar(32), icerik bytea 1–10485760 bayt |
| bakim_islem_gecmisi | Mevcut tabloya BAKIM_PLANLANDI eklenir. Önceki durum null, yeni durum PLANLANDI. |

V6 kayıtlarının yeni alanları boş kalır. Yeni satırlarda tetikleyici istek kimliğini, CHECK tam planı ve dakika farkını zorunlu kılar. Sıra bakim_numara_sirasi, indeksler bakim_acik_gun ve bakim_referans.

## Bakım gerçekleştirme (V8)

Dört tabloda da id birincil anahtar, sirket_id ve bakim_id kapsam, kullanici_id ve islem_tarihi son kayıt bilgisi, version ise iyimser kilit sayacıdır.

| Tablo | Alanlar ve kurallar |
|---|---|
| bakim_degerlendirmeleri | kategori_no ve madde_no sablon_kopyasi içinde 1 ile başlayan sabit sıralardır. Bakım başına çift benzersizdir. sonuc başlangıçta DEGERLENDIRILMEDI, diğer değerler UYGUN, UYGUN_DEGIL ve UYGULANAMAZ. aciklama isteğe bağlıdır. İlk kayıt planlayıcı ve plan zamanını taşır. |
| bakim_bulgulari | madde_id değerlendirmeyi gösterir. baslik, aciklama ve oncelik zorunludur. |
| bakim_kanitlari | madde_id, ad, mime ve icerik zorunludur. JPEG, PNG veya PDF için sınır 10 MiB. |
| bakim_taslaklari | Bakım başına en fazla bir satır. genel_aciklama, yapilan_islemler, oneriler ve geçici sonuc tutulur. |

Başlatmada bakimlar.baslama_tarihi İstanbul gününü, bakim_islem_gecmisi.islem_tarihi gerçek başlangıç anını saklar. Eski kopyasız planlara madde üretilmez.

## Şablon değişikliği (V9)

Yeni sablon_id ve sablon_kopyasi, bakım türüne ait şablonun kimliği ve to_jsonb(s) çıktısıyla eşleşmelidir. Başlatılmamış planda yalnızca ilk kullanıcı ve zaman bilgilerini taşıyan, açıklamasız, sürümü sıfır ve sonucu DEGERLENDIRILMEDI olan maddeler yenilenebilir. Madde kimlikleri değişir. Kanıt, bulgu veya taslak varsa değişiklik reddedilir.

## Arıza yönetimi (V10–V11)

Her iki tabloda id bigint identity PK, sirket_id bigint zorunludur. Tüm zamanlar timestamptz, ilişki kimlikleri bigint türündedir.

### arizalar

| Alan | Tür ve kural |
|---|---|
| asansor_id, ariza_numarasi | Aynı şirketin asansörü, sistem genelinde benzersiz varchar(60) |
| baslik, aciklama, bildirim_kaynagi | Zorunlu varchar(255), text ve varchar(80) |
| ariza_turu | varchar(40) · KAPI_VE_KABIN_SISTEMLERI, ELEKTRIK_VE_KONTROL_SISTEMLERI, MEKANIK_SISTEMLER, TAHRIK_VE_FREN_SISTEMLERI, ACIL_DURUM_SISTEMLERI, KUYU_VE_MAKINE_DAIRESI (V11), DIGER |
| oncelik | varchar(10) · DUSUK, NORMAL, YUKSEK, KRITIK |
| durum | varchar(24) · MUDAHALE_BEKLIYOR (varsayılan), MUDAHALE_EDILIYOR, COZUMLENDI, IPTAL_EDILDI |
| sorumlu_personel_id | İsteğe bağlı teknisyen. Atama müdahaleyi başlatmaz. |
| bildirim_zamani, mudahale_baslangici, cozum_zamani | Kronolojik sıra. Beklemede başlangıç boş, müdahalede ve çözümde zorunlu. İptalde başlangıç korunabilir. |
| cozum_aciklamasi, iptal_gerekcesi | text. Çözüm zamanı ve açıklaması yalnızca çözümde, gerekçe yalnızca iptalde zorunlu ve doludur. |
| olusturan_kullanici_id, olusturma_tarihi | Zorunlu kayıt bilgileri |
| guncelleyen_kullanici_id, guncelleme_tarihi | Güncellemede zorunlu |
| version | bigint, başlangıç 0, JPA @Version |

### arizalar ek alanları (V11)

Tümü isteğe bağlıdır. NULL bilgi verilmediğini gösterir. Metinler yalnızca boşluk içeremez.

| Alan | Tür ve anlam |
|---|---|
| tespit_zamani | timestamptz · bildirilen tespit anı, bildirim_zamani ve olusturma_tarihi ayrı tutulur |
| teknik_gozlemler, belirtiler, oncelik_gerekcesi, ek_teknik_talimatlar | text |
| hata_kodu | varchar(100) |
| bildirilen_calisma_durumu | varchar(32) · CALISIYOR, CALISMIYOR, KISITLI_CALISIYOR |
| bildirilen_guvenlik_riski | varchar(32) · RISK_BILDIRILDI, RISK_BILDIRILMEDI |
| kabinde_mahsur_kalan_var, yaralanma_bildirildi, asansor_devre_disi_birakildi, guvenlik_onlemleri_alindi | boolean |
| ek_guvenlik_bildirimi | text · bildirimler resmi uygunluğu değiştirmez |
| bildiren_ad_soyad, bildiren_telefon, bildiren_eposta, bildirim_kanali | Sırasıyla varchar(160), varchar(40), varchar(254), varchar(80) |
| planlanan_mudahale_zamani, tahmini_sure_dakika | timestamptz ve pozitif integer · planlama ve atama müdahaleyi başlatmaz |
| bakim_id | bigint · şirket ve asansör ile bileşik FK |

### ariza_bildirim_dosyalari (V11)

Yalnızca bildirim eklerinin üst verilerini tutar. Tüm alanlar zorunludur.

| Alan | Tür ve anlam |
|---|---|
| id | bigint identity PK |
| sirket_id, ariza_id, yukleyen_kullanici_id | bigint · arıza ve yükleyen aynı şirkette olmalıdır |
| dosya_turu | varchar(32) · FOTOGRAF veya BELGE |
| dosya_adi, depolama_anahtari, mime_turu | varchar(255), benzersiz varchar(512), varchar(127) |
| boyut_bayt, yukleme_zamani | pozitif bigint, timestamptz |

### ariza_islem_gecmisi

Arıza ekleme ve güncelleme tetikleyicisi satır ekler. UPDATE, DELETE ve TRUNCATE engellenir.

| Alan | Tür ve kural |
|---|---|
| ariza_id, kullanici_id | Aynı şirketin arızası ve işlemi yapan kullanıcı |
| islem_turu | varchar(32) · OLUSTURMA, DURUM_DEGISIKLIGI, PERSONEL_DEGISIKLIGI, GUNCELLEME |
| onceki_durum, yeni_durum | varchar(24), ilk kayıtta önceki durum boş |
| onceki_personel_id, yeni_personel_id | İsteğe bağlı kullanıcı bağlantıları |
| aciklama, islem_tarihi | text ve işlem anı |
