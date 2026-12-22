# PDD-037-F/G/H – Bakım Düzenleme Entegrasyonu ve Modül Kapanışı

22.12.2026 · Tamamlandı · [Özgün prompt](../prompts/037-FGH-bakim-duzenleme-entegrasyonu-ve-kapanis.md) · [Modül raporu](037-bakim-duzenleme-modulu-raporu.md)

## F – Karşılaştırma ve gerekçe

Sağ panel değişen form alanlarını ve her eklenen veya kaldırılan belgeyi ayrı sayar. Başlıktaki dış boşluklar, yalnızca boşluk içeren boş talimat ve tek başına gerekçe kayıt oluşturmaz. Geri alma kayıtlı değerleri yükler, ekleri ve kaldırma seçimlerini temizler. Zaman veya personel değiştiğinde müsaitlik yanıtı beklenir. Şablon değişiminde ayrıca kapsam onayı gerekir. Bu değişikliklerin gerekçesi 1–500 karakterdir.

## G – Kayıt

Onay penceresi numara, karşılaştırma, belgeler ve gerekçeyi gösterir. Açık onayla PUT gönderilir. Ek dosya varsa multipart kullanılır. Dosya başına 10 MB ve istek başına 51 MB sınırı korunur. Form kilidi yinelenen iletimi engeller. Hata durumunda seçimler saklanır. Başarı için yanıtın bakım kimliği ve ilerleyen sürümü doğrulanır. Detay ve istatistikler yenilenir. Gezinme uyarısı ve tarayıcıdan ayrılma koruması eklendi.

## H – Doğrulama

İzole PostgreSQL 17.9 üzerinde Spring Boot Flyway geçmişinde başarılı sürümler sırasıyla 1–9 görüldü. Gerçek veritabanına bağlanılmadı. Test verileri geçici kümelerde oluşturuldu. Backend derlemesi ve Vite üretim derlemesi başarılı. Maven güncel sınıflar bildirdi. Birim testleri bir kez çalıştırıldı. 16 Surefire XML dosyasında 294 yürütme, 0 başarısızlık, 0 hata, 0 atlama bulundu. Bu koşu son gerekçe düzenlemesinden önceydi. Son sürüm gerçek API ve Chrome ile sınandı.

| Denetim | Gözlem |
|---|---|
| Değişiklik yok, geri al, ayrıl | Chrome’da düğme pasif kaldı, PUT gitmedi. Uyarıdan forma dönüldü. API aynı değerlerde sürümü ve geçmişi değiştirmedi. |
| Yetki ve kapsam | Oturumsuz kullanıcı, teknisyen ve farklı şirket yöneticisinin güncellemesi reddedildi. |
| Durum ve teknik işlem | Başlamış, tamamlanmış ve iptal edilmiş kayıtların güncellemesi, değerlendirme veya kanıt bulunan kayıtların şablon değişimi 409 aldı. |
| Çakışma | Asansör ve personel ayrı ayrı 409 ve ilgili alan hatasını verdi. Kendi aralığıyla örtüşen güncelleme kabul edildi ve süre 45 dakika oldu. |
| Gerekçe ve şablon | Eksik, boş veya 501 karakterlik gerekçe, eksik onay ve uyumsuz şablonlar 400 aldı. |
| Eşzamanlılık | Eski sürüm reddedildi. Paralel HTTP isteklerinde başlatma 200, güncelleme 409 aldı. Başlık korunup sürüm bir arttı. |
| Atomik geri alma | Önceki belgeyi kaldırma, şablon değiştirme, geçerli ve bozuk PNG ekleme tek istekte denendi. 415 sonrası detay, sürüm, dosya baytları ve geçmiş sayısı korundu. |
| Boyut | 10 MB üzerindeki tek dosya ve toplam 54 MB olan altı adet 9 MB dosya ayrı isteklerde 413 aldı. Sürüm değişmedi. |
| Chrome üzerinden kayıt | Onaydan geri dönünce istek gitmedi. 415 sonrası başlık ve bekleyen belge korundu. Geçerli dosya ile çift tıklama tek başarılı PUT üretti. Tarih, 12.30–13.45 aralığı, 75 dakika, teknisyen, tür, şablon, belge ve gerekçe geçmişten veya detaydan doğrulandı. |
| Belge ve görünüm | PNG ön izlendi, indirilen baytlar karşılaştırıldı ve kaldırma onaylandı. Detay, liste, asansörün ilk açık görev tarihi ve yönetim panelindeki yeni bakım türü kontrol edildi. |
| Korunan veriler | Son gerçekleşen bakım tarihi, uygunluk, teknik değerlendirme ve kanıt verileri önceki değerlerle eşleşti. |

İlk tarayıcı denemelerinde teknisyen seçicisi bulunamadı, gerekçe etiketi iki öğeyle eşleşti ve aranan kayıt ilk on satırda yoktu. Doğrulama betiğinin seçicileri ve sayfa boyutu düzeltildi. Son koşu tüm adımları geçti. Belge akışında PNG kullanıldı. Diğer uzantılar ayrı ayrı denenmedi.

## Süreçler

Her koşu öncesi iki portta dinleyici yoktu. Geçici Python başlatıcısı Java ile Spring Boot uygulamasını ve Node ile Vite CLI'yi doğrudan çalıştırdı. Başlatma komutları, üst süreç, alt süreçler ve başlangıç zamanları doğrulama sırasında izlendi. Kapanışta Spring bağlamı kapatıldı ve Vite durduruldu.

| Üst PID | Java 8085 | Node 5175 | Geçici PostgreSQL | Sonuç |
|---|---|---|---|---|
| 9704 | 13712 | 33352 | 17772 | Kapandı |
| 37392 | 8388 | 23860 | 9020 | Kapandı |
| 404 | 5196 | 7580 | 35100 | Kapandı |
| 10112 | 28784 | 11924 | 27296 | Kapandı |
| 25064 | 31592 | 32028 | 25224 | Kapandı |

İzlenen alt süreçler kapandı. Vite komut kilidi kalmadı. 8085 ve 5175 üzerinde dinleyici yok.
