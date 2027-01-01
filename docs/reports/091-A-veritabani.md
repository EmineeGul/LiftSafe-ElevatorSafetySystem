# PDD-091-A · Veritabanı sadeleştirme analizi

[Özgün görev](../prompts/091-A-veritabani.md) · Yalnızca inceleme

**Öneri 59 → 57 tablo.** 55 KORU, 3 BIRLESTIRILEBILIR, 0 KALDIRILABILIR, 1 BELIRSIZ. İki birleşme bağımsızdır. Önce tercih taşınırsa 58, dosya modeli de doğrulanırsa 57 kalır. Dersin 15 tablo alt sınırı sağlanır. Bugün hiçbir tabloyu düşürmeyin.

## Kanıt ve sınır

- **PASS** Yerel PostgreSQL `localhost:5432/liftsafe_db` üzerinde salt okunur katalog ve COUNT sorguları. Public içinde Flyway geçmişi hariç 59 tablo, 13 dolu, 46 boş. V1–V44 içindeki 59 CREATE TABLE adı katalogla bire bir eşleşti. Satır sayısı anlık, kullanım sıklığını göstermez.
- **BLOCKED** [Compose](../../deploy/compose.yaml) ayrı `db:5432/release` kullanıyor. Docker motoruna erişilemedi. Buradaki sayılar Docker, test veya canlı ortama genellenemez. Kayıt içeriği alınmadı.
- [Flyway](../../backend/src/main/resources/db/migration), [Java](../../backend/src/main/java/com/liftsafe), [arayüz](../../frontend/src), [test](../../backend/src/test) ve [E2E](../../backend/src/e2e) statik tarandı. Çalışma zamanı sorgu istatistiği veya yeni test sonucu yok.

## İki koşullu birleşme

1. **Liste tercihi → kullanicilar (−1, düşük yapısal risk).** V27'de PK aynı zamanda kullanıcı FK’si. Mevcut dil ve görünüm tercihleriyle aynı kişiye ait tek değer. Yeni alan boşsa varsayılan, doluysa mevcut uzunluk ve boş metin yasağı geçerli olmalı. Kullanıcı silme davranışı ve eşzamanlı profil güncellemeleri kontrol edilmeli. SirketListeServisi upsert, PlatformSirketServisi tablo varlığı kontrolü ve okuma, Kullanici eşlemesi, PlatformSirketController ve SirketYonetimi etkilenir. Sadece yetkili yöneticinin kendi sütunları okunmalı, tercihler genel profil yanıtına sızmamalı. Birden fazla görünüm planlanıyorsa ayrı tutun.
2. **Asansör belge ve fotoğrafı → tek asansör dosyası (−1, orta risk).** V2 ortak üst kayıt, yükleme kimliği, boyut, içerik ve tarih kullanıyor. V5 iki FK'yi de RESTRICT yapıyor. Yerelde 2 belge ve 4 fotoğraf var. Ayrı kimlik dizileri çakışabilir. Eski tür ve kimlik eşlemesi, tür bazında yükleme tekilliği, asansör başına tek ana fotoğraf, yalnız belgede zorunlu belge türü, MIME ve boyut kuralları korunmalı. Erişim dosya kimliğinden önce asansörün şirketiyle sınırlandırılmalı. İki Entity ve Repository yanında AsansorRepository, AsansorDosyaServisi, BakimPlanlamaRepository, BakimRepository, AbonelikServisi, SirketDetaySorgusu, OperasyonController, indirme adresleri ve ana görsel seçimi etkilenir. Depolama toplamı iki kez sayılmamalı.

**Geçiş önkoşulu** Her ortamda ayrı yedek ve geri dönüş denemesi, kullanıcı ve şirket bazında sayım, dosya boyutu ve içerik özeti eşitliği, yetim ve çift kayıt kontrolü gerekir. Yetkisiz ve çapraz şirket erişimi, tekrar yükleme, eşzamanlı tercih kaydı, silme kısıtları ve eski bağlantılar sınanmadan kaynaklar kaldırılmamalı.

## Neden daha fazla azaltılmıyor?

- **Audit ve işlem geçmişi.** V40–V44 merkezi_denetim görünümü kaynakları zaten birleştiriyor. V42 denetim_muhru ve denetim_kontrol üzerinden eksik ve değişmiş olayları arıyor. Güncellenebilir durum, değişmez kayıt ve rapor erişimi farklı sorumluluklar. Şirket, paket ve hesap audit tablolarındaki aktör, istek tekilliği, gizli not ve sonuç alanları eşdeğer değil. Tek metin tablosu veya tür + serbest ID, bileşik FK ve silme güvencelerini zayıflatır. İş geçmişleri kendi modülünde kalsın.
- **Eski modül şüphesi.** V5 asansor_silme_denetimi için doğrudan Java yazımı bulunmadı. Silme uygunluğu kontrolü kayıt üretildiğini kanıtlamaz. V41 ve V42 bağımlı. Docker geçmişi ve harici yazıcılar incelenmeden kaldırma kararı verilemez. Denetim bulguları ve şablonlarında üretim yazarı belirsiz olsa da aktif okuyucular var.
- **Belgeler.** Bakım plan eki bakım FK’sine, kanıt ise şirket + bakım + madde FK’sine ve personele bağlı. Arıza eki harici anahtar, teknik yeterlilik ve şirket evrakı geçerlilik, dekont ödeme ilişkisi taşır. Tek genel ek tablosu önerilmez.
- **Finans.** Fatura borç, tahsilat para girişi, iade talebi karar süreci, iade gerçekleşmiş harekettir. İptal ve ikame V37 finans_fatura_gecmisi görünümüne girer. iade_toplam ile iade kayıtları arasında mutabakat yapılmalı. Tutar özeti tablo tekrarı değildir.
- **Abonelik ve platform.** V32 paket fiyatını sürümle sabitler, abonelik_kaynagi ve tetikleyiciler dönem geçmişi üretir. Profildeki paket, bitiş ve limitlerle yapılandırma ve tarife alanları örtüşüyor. Özel limitler, eski paketler ve yenilemeler karşılaştırılmadan eşdeğer sayılamaz. Ortak sunum için görünüm tercih edilebilir. Platform politikası, hesap kilidi ve kayıt isteği farklı yaşam sürelerine sahip. Teknik personel alt tipi her kullanıcı için zorunlu değil.

## 59 tablo ve bağımlılıkları

V sütunu tablo adını içeren migration numaralarını, FK sütunu yerel katalogdaki giden anahtarları gösterir. Ters ilişkiler hedef adından izlenebilir. Tire fiziksel FK bulunmadığını belirtir. Şirket anahtarı taşımayan kayıtlarda kapsam üst kayıttan veya platform yetkisinden denetlenmeli.

| No | Tablo | Yerel | V | Karar | Amaç ve kullanım | FK |
|---:|---|---:|---|---|---|---|
| 1 | `abonelik_degisiklik_talebi` | 0 | 33, 34 | KORU | Paket değişimi talep, onay ve uygulama adımlarını ayırır. | (hedef_paket) → platform_paket(id)<br>(mevcut_paket) → platform_paket(id)<br>(sirket_id, abonelik_no) → sirket_yapilandirma(sirket_id, abonelik_no) |
| 2 | `abonelik_gecmisi` | 0 | 32, 40, 41, 42 | KORU | Dönem ve bedel anlık görüntülerini geçmiş analizinde kullanır. | — |
| 3 | `abonelik_izleme` | 1 | 32, 33 | KORU | Analitik için güvenilir gözlem başlangıçlarını verir. Tek satır kasıtlı. | — |
| 4 | `ariza_bildirim_dosyalari` | 0 | 11, 14, 39 | KORU | Bildirim ve müdahale eklerini depolama anahtarıyla ilişkilendirir. | (sirket_id, ariza_id) → arizalar(sirket_id, id)<br>(sirket_id, ariza_id, mudahale_id) → ariza_mudahaleleri(sirket_id, ariza_id, id)<br>(sirket_id, mudahale_id, bulgu_id) → ariza_teknik_bulgulari(sirket_id, mudahale_id, id)<br>(sirket_id, mudahale_id, islem_id) → ariza_teknik_islemleri(sirket_id, mudahale_id, id)<br>(sirket_id, yukleyen_kullanici_id) → kullanicilar(sirket_id, id) |
| 5 | `ariza_islem_gecmisi` | 0 | 10, 15, 40, 42 | KORU | Durum ve personel değişimlerini zaman çizelgesinde gösterir. | (sirket_id, ariza_id) → arizalar(sirket_id, id)<br>(sirket_id, kullanici_id) → kullanicilar(sirket_id, id)<br>(sirket_id, onceki_personel_id) → kullanicilar(sirket_id, id)<br>(sirket_id, yeni_personel_id) → kullanicilar(sirket_id, id) |
| 6 | `ariza_mudahale_kontrolleri` | 0 | 12 | KORU | Her kontrol maddesinin sırasını ve uygunluğunu kaydeder. | (sirket_id, mudahale_id) → ariza_mudahaleleri(sirket_id, id) |
| 7 | `ariza_mudahaleleri` | 0 | 12, 13, 14, 41, 42 | KORU | Teşhis, taslak ve kesin sonuç için müdahale başlığıdır. | (sirket_id, ariza_id) → arizalar(sirket_id, id)<br>(sirket_id, kullanici_id) → kullanicilar(sirket_id, id) |
| 8 | `ariza_teknik_bulgulari` | 0 | 12, 13, 14 | KORU | Öncelik ve kapanış bilgisi açık riskleri belirler. | (sirket_id, mudahale_id) → ariza_mudahaleleri(sirket_id, id) |
| 9 | `ariza_teknik_islemleri` | 0 | 13, 14 | KORU | Zamanlı teknik adımlar ve bunlara bağlı kanıtlar için gerekir. | (sirket_id, mudahale_id) → ariza_mudahaleleri(sirket_id, id) |
| 10 | `arizalar` | 0 | 10, 11, 12, 17 | KORU | Bildirim, atama, çözüm ve sürüm kontrolünün merkezidir. | (sirket_id, asansor_id, bakim_id) → bakimlar(sirket_id, asansor_id, id)<br>(sirket_id, asansor_id) → asansorler(sirket_id, id)<br>(sirket_id) → sirketler(id)<br>(sirket_id, guncelleyen_kullanici_id) → kullanicilar(sirket_id, id)<br>(sirket_id, olusturan_kullanici_id) → kullanicilar(sirket_id, id)<br>(sirket_id, sorumlu_personel_id) → kullanicilar(sirket_id, id) |
| 11 | `asansor_belgeleri` | 2 | 2, 5, 39 | BIRLESTIRILEBILIR | Türü belirli tescil ve teknik belgeleri saklar. | (asansor_id) → asansorler(id) ON DELETE RESTRICT |
| 12 | `asansor_fotograflari` | 4 | 2, 5, 39 | BIRLESTIRILEBILIR | Fotoğraf yükleme ve ana görsel seçimini destekler. | (asansor_id) → asansorler(id) ON DELETE RESTRICT |
| 13 | `asansor_islem_gecmisi` | 10 | 3, 40, 42 | KORU | Asansör bazında yapılan işlemleri listeler. | (asansor_id) → asansorler(id)<br>(kullanici_id) → kullanicilar(id) |
| 14 | `asansor_silme_denetimi` | 0 | 5, 41, 42 | BELIRSIZ | Silme sonrası kalıcı iz için V41 okur ve V42 mühürler. Üretim yazarı bulunamadı. | — |
| 15 | `asansorler` | 4 | 2, 3, 4, 5, 6, 10, 16, 22, 39, 40, 41 | KORU | Şirket envanteri, arşiv ve saha kayıtlarının ana varlığıdır. | (arsivleyen_id) → kullanicilar(id)<br>(guncelleyen_id) → kullanicilar(id)<br>(olusturan_id) → kullanicilar(id)<br>(sirket_id) → sirketler(id)<br>(teknisyen_id) → kullanicilar(id) |
| 16 | `bakim_belgeleri` | 0 | 7, 39 | KORU | Plan düzeyinde kategorili ekleri saklar. | (sirket_id, bakim_id) → bakimlar(sirket_id, id) |
| 17 | `bakim_bulgulari` | 0 | 8, 9 | KORU | Değerlendirme maddesine bağlı öncelikli bulguyu izler. | (sirket_id, bakim_id, madde_id) → bakim_degerlendirmeleri(sirket_id, bakim_id, id)<br>(sirket_id, kullanici_id) → kullanicilar(sirket_id, id) |
| 18 | `bakim_degerlendirmeleri` | 0 | 8, 9, 41 | KORU | Kontrol maddesinin sonucunu sürümlü tutar. | (sirket_id, bakim_id) → bakimlar(sirket_id, id)<br>(sirket_id, kullanici_id) → kullanicilar(sirket_id, id) |
| 19 | `bakim_islem_gecmisi` | 0 | 6, 9, 40, 42 | KORU | Bakım durum geçişini ve aktörü kaydeder. | (sirket_id, bakim_id) → bakimlar(sirket_id, id)<br>(sirket_id, kullanici_id) → kullanicilar(sirket_id, id) |
| 20 | `bakim_kanitlari` | 0 | 8, 9, 39 | KORU | Madde kanıtı kullanıcı, tarih ve sürüm taşır. | (sirket_id, bakim_id, madde_id) → bakim_degerlendirmeleri(sirket_id, bakim_id, id)<br>(sirket_id, kullanici_id) → kullanicilar(sirket_id, id) |
| 21 | `bakim_sablonlari` | 6 | 7, 9 | KORU | Ortak kontrol listesini plana kopyalamak için seçer. | — |
| 22 | `bakim_taslaklari` | 0 | 8, 9 | KORU | Kesinleşmemiş sonuç ve önerileri sürümlü saklar. | (sirket_id, bakim_id) → bakimlar(sirket_id, id)<br>(sirket_id, kullanici_id) → kullanicilar(sirket_id, id) |
| 23 | `bakimlar` | 0 | 6, 7, 8, 9, 11, 17 | KORU | Plan, görevli, asansör ve tamamlanma durumunu bağlar. | (sablon_id) → bakim_sablonlari(id)<br>(sirket_id, asansor_id) → asansorler(sirket_id, id)<br>(sirket_id) → sirketler(id)<br>(sirket_id, guncelleyen_kullanici_id) → kullanicilar(sirket_id, id)<br>(sirket_id, olusturan_kullanici_id) → kullanicilar(sirket_id, id)<br>(sirket_id, sorumlu_personel_id) → kullanicilar(sirket_id, id) |
| 24 | `denetim_belgeleri` | 0 | 19, 39 | KORU | Planlama ekini şirket ve denetime bağlar. | (sirket_id, denetim_id) → guvenlik_denetimleri(sirket_id, id) |
| 25 | `denetim_bulgulari` | 0 | 16 | KORU | Açık kritik bulgular şirket durum kararını etkiler. E2E veri ekler, üretim yazarı belirsiz. | (sirket_id, denetim_id) → guvenlik_denetimleri(sirket_id, id) |
| 26 | `denetim_muhru` | 28 | 42 | KORU | V42 tetikleyicileri iz üretir. denetim_kontrol eksik veya değişmiş olayı saptar. | — |
| 27 | `denetim_olayi` | 0 | 41, 42 | KORU | Erişim ve sonuç olaylarını merkezi geçmişe taşır. | — |
| 28 | `denetim_raporu` | 0 | 42, 44 | KORU | Raporu isteyen kişi, biçim ve satır sayısını kaydeder. | — |
| 29 | `denetim_sablonlari` | 0 | 18 | KORU | Şirkete uygun aktif şablonu seçer. Test verisi mevcut, üretim tanımlama akışı belirsiz. | (sirket_id) → sirketler(id) |
| 30 | `finans_dekont` | 0 | 36, 39 | KORU | Ödemeye bağlı dekont içeriğini saklar. | (sirket_id, odeme_id) → sirket_tahsilat(sirket_id, odeme_id) |
| 31 | `finans_fatura_iptal` | 0 | 37 | KORU | İptal edilen faturayı varsa yenisine bağlar. | (sirket_id, fatura_id) → sirket_fatura(sirket_id, fatura_id)<br>(sirket_id, yerine) → sirket_fatura(sirket_id, fatura_id) |
| 32 | `finans_iade_talebi` | 0 | 37 | KORU | İade isteği ve sonucunu gerçekleşen para hareketinden ayırır. | (sirket_id, iade_ref) → sirket_iade(sirket_id, referans)<br>(sirket_id, odeme_id) → sirket_tahsilat(sirket_id, odeme_id) |
| 33 | `guvenlik_denetimleri` | 0 | 16, 17, 18, 19, 25, 41 | KORU | Planlanan kontrolü personel, kaynak iş ve sonuçla ilişkilendirir. | (sirket_id, asansor_id, ariza_id) → arizalar(sirket_id, asansor_id, id)<br>(sirket_id, asansor_id, bakim_id) → bakimlar(sirket_id, asansor_id, id)<br>(sirket_id, asansor_id) → asansorler(sirket_id, id)<br>(sirket_id, personel_id) → kullanicilar(sirket_id, id)<br>(sirket_id, planlayan_id) → kullanicilar(sirket_id, id)<br>(sirket_id, sablon_id) → denetim_sablonlari(sirket_id, id) |
| 34 | `hesap_hareketleri` | 18 | 22, 25, 31, 40, 41, 42 | KORU | Hesap hareketlerini ve oturum çıkışını izler. | (kullanici_id) → kullanicilar(id) ON DELETE CASCADE<br>(sirket_id) → sirketler(id) |
| 35 | `kullanici_rolleri` | 4 | 1, 10, 15, 41 | KORU | Kullanıcı ve rol arasında çoklu atamayı kurar. | (kullanici_id) → kullanicilar(id)<br>(rol_id) → roller(id) |
| 36 | `kullanici_yonetici_notlari` | 0 | 25 | KORU | Yöneticiye özel tarihli notları sınırlar. | (sirket_id, kullanici_id) → kullanicilar(sirket_id, id) ON DELETE CASCADE<br>(sirket_id, yonetici_id) → kullanicilar(sirket_id, id) |
| 37 | `kullanicilar` | 4 | 1, 2, 3, 4, 5, 6, 8, 10, 11, 12, 16, 17, 20, 21, 22, 23, 24, 25, 27, 28, 31, 34, 38, 39, 40, 41, 43, 44 | KORU | Kimlik, profil, şirket ve oturum sürümünü tutar. | (sirket_id) → sirketler(id) |
| 38 | `paket_fiyat_gecmisi` | 0 | 32 | KORU | Paket fiyatını sürüm ve vergi bilgisiyle tarihsel olarak çözer. | (paket_id) → platform_paket(id) |
| 39 | `paket_yonetim_audit` | 0 | 34, 40, 42 | KORU | Paket düzenleme isteği ve önceki değerleri saklar. | (islem_sahibi) → kullanicilar(id)<br>(paket_id) → platform_paket(id) |
| 40 | `platform_ayar_audit` | 0 | 38, 40, 41, 42 | KORU | Ayar sürümünün gerekçe ve değişiklik izini kaydeder. | — |
| 41 | `platform_ayarlari` | 1 | 38, 39 | KORU | Genel politikaları ve varsayılanları sürümlü yönetir. | — |
| 42 | `platform_giris_sayaci` | 0 | 38, 41 | KORU | Başarısız denemeleri kapsam bazında sayar ve kilit süresini uygular. | (kullanici_id) → kullanicilar(id) ON DELETE CASCADE |
| 43 | `platform_hesap_audit` | 0 | 44 | KORU | Hesap yönetim işlemlerinde hedefi ve sonucu kaydeder. | — |
| 44 | `platform_kullanici_kaydi` | 0 | 43 | KORU | Aynı oluşturma isteğinin ikinci hesap açmasını önler ve not saklar. | (hedef) → kullanicilar(id)<br>(yapan) → kullanicilar(id) |
| 45 | `platform_paket` | 0 | 29, 32, 33, 34 | KORU | Güncel tarife, modül, depolama ve kullanıcı limitlerini tanımlar. | — |
| 46 | `platform_sirket_profili` | 0 | 26, 28, 29, 32 | KORU | Şirketin platform profili, limitleri ve abonelik görünümünü sağlar. | (sirket_id) → sirketler(id) |
| 47 | `roller` | 4 | 1, 10, 15, 41 | KORU | Rol sözlüğü kimlik doğrulama ve yetki seçimine temel olur. | — |
| 48 | `sirket_durum_audit` | 0 | 27, 40, 41, 42 | KORU | Şirket durum geçişi ve gerekçesini değişmez kaydeder. | (islem_sahibi) → kullanicilar(id)<br>(sirket_id) → sirketler(id) |
| 49 | `sirket_fatura` | 0 | 30, 35, 36, 37 | KORU | Dönem borcu, vergi ve vadeyi saklar. | (sirket_id) → sirketler(id) |
| 50 | `sirket_iade` | 0 | 35, 37 | KORU | Gerçekleşmiş iadeyi ödeme referansıyla eşler. | (sirket_id, odeme_ref) → sirket_tahsilat(sirket_id, referans) |
| 51 | `sirket_kayit_dosyasi` | 0 | 29, 30, 39 | KORU | Şirket evrakı için doğrulama, sıra ve geçerliliği saklar. | (sirket_id) → sirket_yapilandirma(sirket_id) |
| 52 | `sirket_liste_tercihi` | 0 | 27 | BIRLESTIRILEBILIR | Yöneticiye özgü şirket listesi sütunlarını okur ve kaydeder. | (kullanici_id) → kullanicilar(id) |
| 53 | `sirket_olusturma_audit` | 0 | 28, 29, 40, 41, 42 | KORU | Kuruluş isteğini yönetici ve işlemi yapan kişiye bağlar. | (islem_sahibi) → kullanicilar(id)<br>(sirket_id) → sirketler(id)<br>(yonetici_id) → kullanicilar(id) |
| 54 | `sirket_tahsilat` | 0 | 30, 35, 36, 37 | KORU | Parasal hareket, doğrulama ve iade toplamını izler. | (sirket_id, fatura_no) → sirket_fatura(sirket_id, numara) |
| 55 | `sirket_yapilandirma` | 0 | 29, 32, 33, 34 | KORU | Paketi ve sözleşme dönemini şirkete bağlar. Modül erişimini etkiler. | (paket_id) → platform_paket(id)<br>(paket_id, paket_surumu) → paket_fiyat_gecmisi(paket_id, surum)<br>(sirket_id) → platform_sirket_profili(sirket_id) |
| 56 | `sirket_yonetim_audit` | 0 | 31, 40, 41, 42 | KORU | Şirket yönetimi değişikliklerini istek ve dahili notla izler. | (islem_sahibi) → kullanicilar(id)<br>(sirket_id) → sirketler(id) |
| 57 | `sirketler` | 2 | 1, 2, 6, 10, 18, 22, 26, 27, 28, 30, 31 | KORU | Şirket kimliği ve kiracı sınırını sağlar. | — |
| 58 | `teknik_personel_bilgileri` | 0 | 23, 24 | KORU | Teknik personele özel uzmanlık ve sertifika alanlarını saklar. | (sirket_id, kullanici_id) → kullanicilar(sirket_id, id) ON DELETE CASCADE |
| 59 | `teknik_yeterlilik_belgeleri` | 0 | 24, 25, 39 | KORU | Kişi başına birden fazla yeterlilik belgesi ve doğrulama tutar. | (kullanici_id) → teknik_personel_bilgileri(kullanici_id) ON DELETE CASCADE<br>(sirket_id, kullanici_id) → kullanicilar(sirket_id, id) ON DELETE CASCADE |

## Kod ve test izleri

Aynı sıra numaraları kullanıldı. Entity sütunu @Table veya @JoinTable eşlemesidir. Repository sütunu tablo ya da Entity adı geçen aday dosyaları içerir. Service ve Controller için bir ilgili akış, arayüz için ilgili ekran veya istemci verildi. Ekranlar tabloya API üzerinden dolaylı bağlıdır. V41–V42 bağımlılıkları görünüm üzerinden ilerler. Ad eşleşmesi tek başına SQL çalıştırıldığını göstermez.

Test sütununda **T** tablo adının geçtiği örnek dosyaları, **M** yalnızca ilgili sınıf adlarının geçtiği modül örneklerini gösterir. Özellikle çoğul URL adları SQL ile aynı olabilir. Bunlar doğrulanmış kapsama iddiası değildir. Tire doğrudan eşleşme bulunmadığını gösterir.

| No | Tablo | Entity | Repository | Service / yardımcı | Controller | Frontend | Test |
|---:|---|---|---|---|---|---|---|
| 1 | abonelik_degisiklik_talebi | — | — | AbonelikYonetimServisi | AbonelikController | AbonelikIslemleri | M FinansIT, Pdd044MigrationIT, AbonelikTest |
| 2 | abonelik_gecmisi | — | — | AbonelikServisi | AbonelikController | AbonelikYonetimi | T Pdd044MigrationIT |
| 3 | abonelik_izleme | — | — | AbonelikServisi | AbonelikController | AbonelikYonetimi | M AbonelikTest, FinansIT |
| 4 | ariza_bildirim_dosyalari | ArizaBildirimDosyasi | ArizaMudahaleRepository | ArizaDosyaServisi | ArizaKayitController | ArizaBelgeleri | T Pdd044MigrationIT |
| 5 | ariza_islem_gecmisi | ArizaIslemi | ArizaRepository, KullaniciYonetimiRepository | ArizaServisi | ArizaController | ArizaDetaySayfasi | M ArizaDuzenlemeServisiTest, Pdd040ArizaTest, Pdd042ArizaKaydiTest |
| 6 | ariza_mudahale_kontrolleri | — | ArizaMudahaleRepository | ArizaMudahaleServisi | ArizaMudahaleController | ArizaMudahaleSayfasi | M ArizaDuzenlemeServisiTest, Pdd044MudahaleTest |
| 7 | ariza_mudahaleleri | — | ArizaKayitRepository, ArizaMudahaleRepository, ArizaRepository | ArizaMudahaleServisi | ArizaMudahaleController | ArizaMudahaleSayfasi | T LiftSafeIT, Pdd044MigrationIT |
| 8 | ariza_teknik_bulgulari | — | ArizaMudahaleRepository | ArizaMudahaleServisi | ArizaMudahaleController | ArizaTeknikFormu | T Pdd044MigrationIT |
| 9 | ariza_teknik_islemleri | — | ArizaKayitRepository, ArizaMudahaleRepository, ArizaRepository | ArizaMudahaleServisi | ArizaMudahaleController | ArizaTeknikFormu | M ArizaDuzenlemeServisiTest, DenetimPlanlamaServisiTest, Pdd040ArizaTest |
| 10 | arizalar | Ariza | ArizaKayitRepository, ArizaMudahaleRepository, ArizaRepository, BakimPlanlamaRepository, DenetimRepository, KullaniciYonetimiRepository | ArizaServisi | ArizaController | ArizaYonetimiSayfasi | T BakimArizaE2E, GirisE2E, LiftSafeIT |
| 11 | asansor_belgeleri | AsansorBelgesi | AsansorBelgesiRepository, AsansorRepository | AsansorDosyaServisi | AsansorController | FotografBelgelerSekmesi | M AsansorDosyaServisiTest, FinansIT, BakimRepositoryTest |
| 12 | asansor_fotograflari | AsansorFotografi | AsansorFotografiRepository, AsansorRepository, BakimPlanlamaRepository, BakimRepository | AsansorDosyaServisi | AsansorController | FotografBelgelerSekmesi | M AsansorDosyaServisiTest, FinansIT, BakimRepositoryTest |
| 13 | asansor_islem_gecmisi | AsansorIslemi | AsansorRepository | AsansorServisi | AsansorController | AsansorDetaySayfasi | M AsansorArsivDosyaTest, AsansorArsivPolitikasiTest, AsansorArsivServisiTest |
| 14 | asansor_silme_denetimi | — | — | MerkeziDenetimServisi | MerkeziDenetimController | IslemGecmisi | — |
| 15 | asansorler | Asansor | ArizaRepository, AsansorRepository, AsansorSorgulari, BakimPlanlamaRepository, BakimRepository, DenetimRepository, KullaniciYonetimiRepository | AsansorServisi | AsansorController | AsansorYonetimiSayfasi | T GirisE2E, LiftSafeIT, Pdd044MigrationIT |
| 16 | bakim_belgeleri | — | BakimPlanlamaRepository, BakimRepository | BakimPlanlamaServisi | BakimPlanlamaController | PlanBelgeleri | M BakimPlanlamaServisiTest, FinansIT, BakimRepositoryTest |
| 17 | bakim_bulgulari | BakimBulgu | BakimBulguRepository, BakimRepository | BakimBulguServisi | BakimBulguController | BulguFormu | M BakimRepositoryTest, BakimGerceklestirmeTest, BakimGuncellemeTest |
| 18 | bakim_degerlendirmeleri | BakimDegerlendirme | BakimDegerlendirmeRepository, BakimRepository | BakimServisi | BakimController | DegerlendirmeSekmeleri | M BakimRepositoryTest, BakimGerceklestirmeTest, BakimGuncellemeTest |
| 19 | bakim_islem_gecmisi | — | BakimPlanlamaRepository, BakimRepository, KullaniciYonetimiRepository | BakimTamamlamaServisi | BakimTamamlamaController | IslemGecmisi | T BakimArizaE2E |
| 20 | bakim_kanitlari | BakimKanit | BakimKanitRepository, BakimRepository | BakimKanitServisi | BakimKanitController | BakimGerceklestirmeSayfasi | M FinansIT, BakimRepositoryTest, AbonelikTest |
| 21 | bakim_sablonlari | — | BakimPlanlamaRepository | BakimPlanlamaServisi | BakimPlanlamaController | YeniBakimPlanlamaSayfasi | T BakimArizaE2E, LiftSafeIT |
| 22 | bakim_taslaklari | BakimTaslak | BakimRepository, BakimTaslakRepository | BakimTaslakServisi | BakimTaslakController | BakimGerceklestirmeSayfasi | M BakimRepositoryTest, BakimGerceklestirmeTest, BakimGuncellemeTest |
| 23 | bakimlar | — | ArizaKayitRepository, ArizaRepository, AsansorRepository, BakimPlanlamaRepository, BakimRepository, DenetimRepository, KullaniciYonetimiRepository | BakimServisi | BakimController | BakimYonetimiSayfasi | T BakimArizaE2E, LiftSafeIT, SistemIzlemeTest |
| 24 | denetim_belgeleri | — | DenetimRepository | DenetimPlanlamaServisi | DenetimPlanlamaController | YeniDenetimPlanlamaSayfasi | M DenetimPlanlamaServisiTest, FinansIT, AbonelikTest |
| 25 | denetim_bulgulari | — | DenetimRepository | DenetimServisi | DenetimController | DenetimListesi | T DenetimKullaniciE2E |
| 26 | denetim_muhru | — | — | MerkeziDenetimServisi | MerkeziDenetimController | IslemGecmisi | T LiftSafeIT |
| 27 | denetim_olayi | — | KullaniciRepository | ErisimDenetimi | MerkeziDenetimController | IslemGecmisi | T LiftSafeIT |
| 28 | denetim_raporu | — | — | MerkeziDenetimServisi | MerkeziDenetimController | IslemGecmisi | T LiftSafeIT |
| 29 | denetim_sablonlari | — | DenetimRepository | DenetimPlanlamaServisi | DenetimPlanlamaController | YeniDenetimPlanlamaSayfasi | T DenetimKullaniciE2E, LiftSafeIT |
| 30 | finans_dekont | — | — | TahsilatServisi | FinansController | FinansIcerigi | M FinansIT, FinansTest |
| 31 | finans_fatura_iptal | — | — | TahsilatServisi | FinansController | FinansIcerigi | T FinansIT |
| 32 | finans_iade_talebi | — | — | TahsilatServisi | FinansController | FinansIcerigi | T FinansIT |
| 33 | guvenlik_denetimleri | — | ArizaKayitRepository, BakimPlanlamaRepository, DenetimRepository, KullaniciYonetimiRepository | DenetimServisi | DenetimController | DenetimListesi | T DenetimKullaniciE2E, LiftSafeIT |
| 34 | hesap_hareketleri | — | KullaniciRepository, KullaniciYonetimiRepository | ProfilServisi | ProfilController | ProfilServisi | T LiftSafeIT |
| 35 | kullanici_rolleri | Kullanici | AsansorRepository, BakimPlanlamaRepository, BakimRepository, KullaniciRepository, KullaniciYonetimiRepository | KullaniciYonetimiServisi | KullaniciYonetimiController | KullaniciYetkileri | T DenetimKullaniciE2E, GirisE2E, PlatformE2E |
| 36 | kullanici_yonetici_notlari | — | KullaniciYonetimiRepository | KullaniciYonetimiServisi | KullaniciYonetimiController | KullaniciDetayPanelleri | M KullaniciYonetimiServisiTest, KullaniciEklemeServisiTest, YeniSirketTest |
| 37 | kullanicilar | Kullanici | ArizaRepository, AsansorRepository, BakimPlanlamaRepository, BakimRepository, DenetimRepository, KullaniciRepository, KullaniciYonetimiRepository | KullaniciYonetimiServisi | KullaniciYonetimiController | KullaniciYonetimiSayfasi | T BakimArizaE2E, DenetimKullaniciE2E, GirisE2E |
| 38 | paket_fiyat_gecmisi | — | — | AbonelikServisi | AbonelikController | AbonelikYonetimi | T Pdd044MigrationIT |
| 39 | paket_yonetim_audit | — | — | AbonelikYonetimServisi | AbonelikController | AbonelikIslemleri | T Pdd044MigrationIT, AbonelikTest |
| 40 | platform_ayar_audit | — | — | PlatformAyarServisi | PlatformAyarController | SistemAyarlari | T LiftSafeIT |
| 41 | platform_ayarlari | — | — | PlatformAyarServisi | PlatformAyarController | SistemAyarlari | T LiftSafeIT |
| 42 | platform_giris_sayaci | — | — | PlatformAyarServisi | PlatformKullaniciController | PlatformKullanicilari | T LiftSafeIT |
| 43 | platform_hesap_audit | — | — | PlatformHesapYonetimi | PlatformKullaniciController | PlatformKullanicilari | T DenetimKullaniciE2E |
| 44 | platform_kullanici_kaydi | — | — | PlatformHesapServisi | PlatformKullaniciController | PlatformKullaniciFormu | — |
| 45 | platform_paket | — | — | AbonelikYonetimServisi | AbonelikController | AbonelikYonetimi | T PlatformE2E, LiftSafeIT, Pdd044MigrationIT |
| 46 | platform_sirket_profili | — | — | PlatformSirketServisi | PlatformSirketController | SirketDetayi | T DenetimKullaniciE2E, PlatformE2E, FinansIT |
| 47 | roller | Rol | AsansorRepository, BakimPlanlamaRepository, BakimRepository, KullaniciRepository, KullaniciYonetimiRepository, RolRepository | KimlikDogrulamaServisi | KimlikDogrulamaController | GirisFormu | T DenetimKullaniciE2E, GirisE2E, PlatformE2E |
| 48 | sirket_durum_audit | — | — | SirketDurumServisi | PlatformSirketController | SirketDurumOnayi | T PlatformE2E, LiftSafeIT, Pdd044MigrationIT |
| 49 | sirket_fatura | — | — | FinansServisi | FinansController | FinansIcerigi | T PlatformE2E, FinansIT, LiftSafeIT |
| 50 | sirket_iade | — | — | TahsilatServisi | FinansController | FinansIcerigi | M FinansIT, FinansTest |
| 51 | sirket_kayit_dosyasi | — | — | SirketAyarServisi | YeniSirketController | YeniSirket | T LiftSafeIT |
| 52 | sirket_liste_tercihi | — | — | SirketListeServisi | PlatformSirketController | SirketYonetimi | — |
| 53 | sirket_olusturma_audit | — | — | YeniSirketServisi | YeniSirketController | YeniSirket | T LiftSafeIT |
| 54 | sirket_tahsilat | — | — | TahsilatServisi | FinansController | FinansIcerigi | T PlatformE2E, FinansIT |
| 55 | sirket_yapilandirma | — | — | SirketIslemServisi | SirketIslemController | SirketIslemleri | T PlatformE2E, LiftSafeIT, Pdd044MigrationIT |
| 56 | sirket_yonetim_audit | — | — | SirketIslemServisi | SirketIslemController | SirketIslemleri | T PlatformE2E, FinansIT, LiftSafeIT |
| 57 | sirketler | Sirket | BakimPlanlamaRepository, BakimRepository, KullaniciRepository, KullaniciYonetimiRepository, SirketRepository | YeniSirketServisi | YeniSirketController | YeniSirket | T GirisE2E, PlatformE2E, FinansIT |
| 58 | teknik_personel_bilgileri | — | KullaniciYonetimiRepository | KullaniciYonetimiServisi | KullaniciYonetimiController | KullaniciDetayPanelleri | M KullaniciYonetimiServisiTest, KullaniciEklemeServisiTest, YeniSirketTest |
| 59 | teknik_yeterlilik_belgeleri | — | KullaniciYonetimiRepository | KullaniciYonetimiServisi | KullaniciYonetimiController | YeterlilikBelgeleri | M KullaniciYonetimiServisiTest, FinansIT, AbonelikTest |
