# PDD-028 – Asansör Arşiv Yönetimi Unit Testleri

## 1. Görevin amacı

LiftSafe projesinde PDD-027 kapsamında geliştirilen Asansör Arşivleme, Arşivden Geri Yükleme ve Kontrollü Kalıcı Silme özelliklerinin backend Unit Testlerini oluştur.

Proje dizini:

C:\YDG\LiftSafe

Geliştirmeye başlamadan önce AGENTS.md dosyasını oku ve bütün kurallarına uy.

Bu görev PDD yaklaşımı kapsamında gerçekleştirilecektir.

Göreve başlamadan önce bu promptun tamamını aşağıdaki dosyaya kaydet:

docs/prompts/028-asansor-arsiv-yonetimi-unit-testleri.md

PDD indeksine PDD-028 kaydını ekle.

## 2. Mevcut proje durumu

PDD-027 kapsamında:

- Asansör arşivleme geliştirildi.
- Arşivden geri yükleme geliştirildi.
- Arşivlenmiş asansörlerin listelenmesi geliştirildi.
- Salt okunur arşiv detay görünümü geliştirildi.
- V5 Flyway migration oluşturuldu.
- Varsayılan 365 günlük yapılandırılabilir saklama politikası oluşturuldu.
- Dashboard ve asansör istatistikleri güncellendi.
- Kalıcı silme, yasal ve sözleşmesel saklama yükümlülükleri doğrulanamadığı için güvenli varsayılan olarak engellendi.

Son raporlanan test sonucu:

Tests run: 113
Failures: 0
Errors: 0
Skipped: 0
BUILD SUCCESS

Mevcut 113 Unit Testi koru.

Öncelikle aşağıdaki belgeleri incele:

- docs/prompts/027-asansor-arsivleme-geri-yukleme-ve-silme.md
- docs/reports/027-asansor-arsivleme-geri-yukleme-ve-silme-raporu.md
- İlgili gereksinim belgeleri.
- Mevcut Unit Test sınıfları.
- PDD-027 kapsamında oluşturulan veya değiştirilen backend sınıfları.

Yalnızca gerekli kaynak dosyalarını incele.

Gerçekte bulunmayan sınıf, metot veya iş kurallarını varsayma.

## 3. Test teknolojileri ve standartları

JUnit 5 ve Mockito kullan.

Mevcut test mimarisini koru.

Gerekli durumlarda:

- @ExtendWith(MockitoExtension.class)
- @Mock
- @InjectMocks
- @Captor
- @ParameterizedTest
- @MethodSource
- @ValueSource

kullan.

Arrange, Act, Assert yaklaşımını uygula.

Test metot isimleri Türkçe ve Türkçe karakter içermeyen şekilde oluşturulmalıdır.

Türkçe @DisplayName açıklamaları kullan.

Önemli mock, assertion ve verify işlemlerine kısa Türkçe yorumlar ekle.

Test edilen sınıfın kendisini mocklama.

Gereksiz mock ve assertion oluşturma.

Her test belirli bir iş kuralını veya hata senaryosunu doğrulamalıdır.

## 4. Asansör arşivleme testleri

Mevcut servis davranışlarına göre aşağıdaki senaryoları test et:

- Aktif asansörün başarıyla arşivlenmesi.
- Pasif asansörün başarıyla arşivlenmesi.
- Asansör kimliğinin korunması.
- Şirket kimliğinin korunması.
- Arşivleme öncesindeki durumun doğru saklanması.
- Arşivleme tarihinin doğru belirlenmesi.
- Arşivleyen kullanıcının doğru belirlenmesi.
- Arşivleme nedeninin doğru saklanması.
- Arşivleme açıklamasının doğru saklanması.
- Arşivleme nedeni bulunmadığında işlemin reddedilmesi.
- Diğer nedeni seçildiğinde gerekli açıklamanın doğrulanması.
- Zaten arşivlenmiş asansörün tekrar arşivlenmesinin engellenmesi.
- Bulunmayan asansörün arşivlenmesinin reddedilmesi.
- Arşivleme sırasında mevcut fotoğraf ve belgelerin silinmemesi.
- Asansörün teknik uygunluk durumunun değiştirilmemesi.

Birbiriyle ilişkili kontrolleri anlamlı tek bir test içerisinde doğrulayabilirsin.

## 5. Arşivden geri yükleme testleri

- Arşivlenmiş asansörün başarıyla geri yüklenmesi.
- Önceki durumu aktif olan asansörün aktif duruma dönmesi.
- Önceki durumu pasif olan asansörün pasif duruma dönmesi.
- Asansör kimliğinin değişmemesi.
- Yeni asansör kaydı oluşturulmaması.
- Şirket kimliğinin korunması.
- Asansör kodunun korunması.
- Mevcut fotoğraf ve belgelerin korunması.
- Saklama süresi dolmadan geri yükleme yapılabilmesi.
- Saklama süresi dolduktan sonra geri yükleme yapılabilmesi.
- Arşivlenmemiş asansörün geri yüklenmesinin reddedilmesi.
- Bulunmayan asansörün geri yüklenmesinin reddedilmesi.
- Geçmiş bakım ve denetim tarihlerinin değiştirilmemesi.
- Geri yükleme sonucunda otomatik güvenlik veya uygunluk onayı oluşturulmaması.
- Mevcut arşiv metadata alanlarının iş kurallarına uygun güncellenmesi.

## 6. Saklama süresi ve tarih hesaplama testleri

Mevcut tarih ve zaman yönetimi altyapısını incele.

Mümkünse mevcut Clock bağımlılığını kullanarak deterministik testler oluştur.

Thread.sleep kullanma.

Sistem saatine bağımlı ve zamanla bozulabilecek testler oluşturma.

Aşağıdaki senaryoları doğrula:

- Varsayılan 365 günlük saklama süresinin doğru uygulanması.
- Yapılandırılmış farklı saklama süresinin doğru uygulanması.
- Geçersiz saklama süresi değerlerinin mevcut doğrulama mekanizmasına göre reddedilmesi.
- Arşivlenme tarihinden silme değerlendirme tarihinin doğru hesaplanması.
- Saklama süresi dolmadan silme değerlendirmesinin reddedilmesi.
- Saklama süresinin dolduğu tam sınır anındaki davranış.
- Saklama süresi dolduktan sonraki davranış.
- Saklama süresi yapılandırması değiştiğinde eski kayıtların saklanan tarihlerinin korunması.
- Yıl geçişlerinde tarih hesaplamasının doğru yapılması.
- Artık yıl durumunda mevcut tarih hesaplama politikasının doğru uygulanması.

Gün, saat ve zaman dilimi davranışlarını mevcut uygulama sözleşmesine göre doğrula.

Saklama süresinin dolması ile kalıcı silmeye izin verilmesinin farklı koşullar olduğunu test et.

## 7. Kalıcı silme güvenliği testleri

PDD-027 kapsamında kalıcı silme güvenli varsayılan olarak engellenmiştir.

Bu güvenlik davranışını koru.

Kalıcı silmeyi testleri geçirmek amacıyla etkinleştirme.

Aşağıdaki senaryoları doğrula:

- Aktif asansörün kalıcı silme talebinin reddedilmesi.
- Pasif asansörün kalıcı silme talebinin reddedilmesi.
- Saklama süresi dolmamış arşivlenmiş asansörün silinmesinin reddedilmesi.
- Saklama süresi dolmuş olsa bile saklama yükümlülükleri doğrulanamadığında silmenin reddedilmesi.
- Başka şirkete ait asansörün silinmesinin reddedilmesi.
- Bulunmayan asansör için uygun hata oluşturulması.
- Mevcut doğrulama sözleşmesinde bulunuyorsa yanlış asansör kodunun reddedilmesi.
- Mevcut doğrulama sözleşmesinde bulunuyorsa eksik silme nedeninin reddedilmesi.
- Başarısız silme girişiminde repository delete işleminin çağrılmaması.
- Başarısız silme girişiminde fotoğraf veya belgelerin silinmemesi.
- Başarısız silme girişiminde başarılı silme geçmişi oluşturulmaması.

Mockito verify ve never kontrollerini gerekli durumlarda kullan.

Kalıcı silmenin engellendiği mevcut sistemde başarılı fiziksel silme senaryosu uydurma.

## 8. Şirket izolasyonu ve yetkilendirme testleri

Mevcut servis seviyesindeki güvenlik kontrollerine göre:

- Şirket yöneticisinin kendi şirketine ait asansörü arşivleyebilmesi.
- Başka şirkete ait asansörün arşivlenmesinin reddedilmesi.
- Başka şirkete ait asansörün geri yüklenmesinin reddedilmesi.
- Başka şirkete ait arşiv detayına erişimin reddedilmesi.
- Başka şirkete ait arşiv kayıtlarının listelenmemesi.
- Başka şirkete ait silme uygunluğu bilgilerinin görüntülenememesi.
- Başka şirkete ait asansörün silinmesinin reddedilmesi.
- Şirket kimliği bulunmayan kullanıcının mevcut iş kurallarına göre reddedilmesi.
- Yetkisiz rollerin servis seviyesinde kontrol edildiği durumlarda işlemlerin reddedilmesi.
- Yetkisiz işlem sonrasında repository save veya delete işlemlerinin çağrılmaması.

Şirket kapsamının kimliği doğrulanmış kullanıcı üzerinden belirlendiğini doğrula.

Gerçek Spring Security filtre zinciri ve HTTP endpoint yetkilendirmesi doğrulamalarını Unit Test ile kanıtlanmış gibi raporlama.

Bu kontroller Integration Test aşamasında ayrıca gerçekleştirilecektir.

## 9. Arşiv listeleme ve filtreleme testleri

- Yalnızca ilgili şirkete ait arşivlenmiş kayıtların sorgulanması.
- Aktif ve pasif kayıtların arşiv listesine dahil edilmemesi.
- Arşivlenmiş kayıtların normal operasyon listesinden çıkarılması.
- Boş arşiv listesinin doğru döndürülmesi.
- Sayfalama parametrelerinin doğru aktarılması.
- Sıralama parametrelerinin doğru aktarılması.
- Arama parametresinin doğru işlenmesi.
- Arşivleme nedenine göre filtreleme.
- Arşivleme tarihine göre filtreleme.
- Saklama süresi durumuna göre filtreleme.
- Geçersiz filtre değerlerinin mevcut kurallara göre yönetilmesi.
- Arşiv metadata bilgilerinin DTO nesnesine doğru aktarılması.

Repository mock kullanılarak yapılan sorgu parametresi doğrulamalarını gerçek PostgreSQL sorgu davranışının doğrulanması olarak raporlama.

## 10. Arşivlenmiş asansörlerin salt okunur davranışı

Arşivlenmiş asansörlerin mevcut backend servislerinde salt okunur olmasını sağlayan kontrolleri incele.

Aşağıdaki senaryoları test et:

- Arşivlenmiş asansör detayının görüntülenebilmesi.
- Mevcut fotoğrafların görüntülenebilmesi.
- Mevcut teknik belgelerin görüntülenebilmesi.
- Mevcut işlem geçmişinin görüntülenebilmesi.
- Arşivlenmiş asansörün genel bilgilerinin güncellenmesinin reddedilmesi.
- Yeni fotoğraf yüklenmesinin reddedilmesi.
- Fotoğraf silmenin reddedilmesi.
- Ana fotoğraf değiştirmenin reddedilmesi.
- Yeni teknik belge yüklenmesinin reddedilmesi.
- Teknik belge silmenin reddedilmesi.
- Reddedilen işlemlerde ilgili repository yazma işlemlerinin çağrılmaması.

Mevcut production kodunda bulunmayan kontrolleri varmış gibi test etme.

Eksik güvenlik kontrolü tespit edersen raporla.

## 11. Asansör kodu benzersizliği

- Arşivlenmiş asansörün kodunun aynı şirket içerisinde korunması.
- Aynı şirkette arşivlenmiş asansöre ait kodla yeni kayıt oluşturulmasının reddedilmesi.
- Farklı şirketlerin aynı asansör kodunu kullanabilmesi.
- Arşivden geri yüklemede mevcut kodun korunması.
- Kod normalizasyonunun arşivlenmiş kayıtlar için de geçerli olması.

Gerçek veritabanı Unique constraint davranışının Integration Test kapsamında doğrulanması gerektiğini belirt.

## 12. Dashboard ve istatistik testleri

Mevcut istatistik servislerini incele.

- Arşivlenmiş asansörlerin aktif asansör istatistiklerine dahil edilmemesi.
- Arşivlenmiş asansör sayısının doğru hesaplanması veya ilgili sorgudan alınması.
- Saklama süresi devam eden kayıtların doğru sınıflandırılması.
- Saklama süresi dolmuş kayıtların doğru sınıflandırılması.
- Arşivlenmiş asansörlerin yaklaşan bakım istatistiklerinden çıkarılması.
- Arşivlenmiş asansörlerin gecikmiş bakım istatistiklerinden çıkarılması.
- Arşivden geri yüklenen kayıtların önceki durumlarına göre istatistiklere dahil edilmesi.
- Hiç kayıt bulunmadığında istatistiklerin doğru oluşturulması.
- Şirket kapsamının istatistik sorgularında korunması.

Henüz geliştirilmemiş bakım modülleri için sahte servisler veya testler oluşturma.

## 13. İşlem geçmişi testleri

- Başarılı arşivleme sonrasında işlem geçmişi kaydı oluşturulması.
- Başarılı geri yükleme sonrasında işlem geçmişi kaydı oluşturulması.
- İşlem türünün doğru belirlenmesi.
- İşlemi gerçekleştiren kullanıcının doğru belirlenmesi.
- Asansör kimliğinin doğru kaydedilmesi.
- İşlem tarihinin doğru kaydedilmesi.
- Arşivleme nedeni ve açıklamasının mevcut sözleşmeye uygun kaydedilmesi.
- Önceki ve yeni durum bilgilerinin doğru kaydedilmesi.
- Başarısız arşivlemede başarılı işlem geçmişi oluşturulmaması.
- Başarısız geri yüklemede başarılı işlem geçmişi oluşturulmaması.
- Engellenen kalıcı silme işleminin başarılı silme olarak kaydedilmemesi.
- Gereksiz tekrar eden geçmiş kayıtlarının oluşturulmaması.

ArgumentCaptor kullanarak kaydedilen nesnelerin ilgili alanlarını doğrula.

## 14. Hata yönetimi ve veri bütünlüğü

Mevcut servis davranışlarına göre:

- Repository hatalarının uygun şekilde yönetilmesi.
- Geçersiz durum geçişlerinin reddedilmesi.
- Eksik zorunlu alanların reddedilmesi.
- Mevcut optimistic locking davranışının korunması.
- Sürüm çakışmalarının mevcut hata sözleşmesine göre yönetilmesi.
- Arşivleme sırasında teknik bilgilerin korunması.
- Arşivleme sırasında güvenlik ve uygunluk bilgilerinin korunması.
- Arşivleme sırasında şirket ilişkisinin değiştirilmemesi.

Mockito ile simüle edilen repository hatalarını gerçek transaction rollback garantisi olarak raporlama.

Gerçek eşzamanlılık, PostgreSQL transaction ve Foreign Key davranışları Integration Test aşamasında doğrulanacaktır.

## 15. DTO ve yapılandırma doğrulama testleri

PDD-027 kapsamında oluşturulan DTO ve yapılandırma sınıflarını incele.

Mevcut Bean Validation kurallarını bağımsız Validator kullanarak test et.

Uygulanabilir senaryolar:

- Geçerli arşivleme isteği.
- Boş arşivleme nedeni.
- Geçersiz arşivleme nedeni.
- Açıklama uzunluğu sınırları.
- Zorunlu açıklama koşulları.
- Geçersiz saklama süresi.
- Geçerli saklama süresi.
- Mevcut kalıcı silme isteği doğrulama kuralları.

Sınır değerlerde parametreli testler kullan.

Spring Boot context başlatmadan test edilebilen doğrulamalara odaklan.

## 16. Test dosyalarının organizasyonu

Mevcut test sınıflarını incele.

Arşiv yönetimi ayrı bir servis sınıfında geliştirilmişse ilgili ayrı Unit Test sınıfını oluştur.

Arşiv yönetimi AsansorServisi içerisinde geliştirilmişse mevcut AsansorServisiTest sınıfını uygun şekilde genişlet veya aynı servisin arşiv davranışlarına odaklanan ayrı test sınıfı oluştur.

Önerilen test sınıfı isimleri:

- AsansorArsivServisiTest.java
- AsansorArsivlemeIstegiTest.java
- AsansorArsivPolitikasiTest.java

Bu isimler öneridir.

Gerçek production sınıflarına ve mevcut paket yapısına göre karar ver.

AsansorDosyaServisiTest gibi mevcut test sınıflarını gerektiğinde genişlet.

Önceki 113 testin hiçbirini silme veya devre dışı bırakma.

## 17. Test kapsamı ve çalışma sınırları

Bu görev yalnızca backend Unit Test geliştirmesidir.

- Gerçek PostgreSQL bağlantısı kurma.
- Flyway migration çalıştırma.
- Spring Boot uygulama context'ini başlatma.
- Gerçek HTTP istekleri gönderme.
- Selenium testleri oluşturma.
- Frontend testleri oluşturma.
- Integration Test oluşturma.
- Excel tabanlı test oluşturma.
- JaCoCo yapılandırması ekleme.
- Jenkinsfile değiştirme.
- Yeni production özellikleri geliştirme.
- Kalıcı silme güvenlik politikasını değiştirme.

Production kodunda hata veya eksik iş kuralı tespit edilirse bunu testleri geçirmek amacıyla gizleme.

Tespit edilen problemi, ilgili test senaryosunu ve önerilen düzeltmeyi raporla.

Test başarısını artırmak amacıyla assertion kaldırma veya test devre dışı bırakma.

Belirli bir test sayısına ulaşmak için anlamsız testler oluşturma.

Tahmini hedef 60–84 yeni test çalıştırmasıdır. Ancak gerçek sayı mevcut iş kurallarına göre belirlenmelidir.

## 18. Testlerin çalıştırılması

Backend dizininde:

mvn.cmd test

komutunu çalıştır.

Aşağıdaki bilgileri gerçek Maven çıktısından al:

- Önceki test sayısı.
- Yeni eklenen test metodu sayısı.
- Yeni test çalıştırması sayısı.
- Toplam test çalıştırması.
- Başarılı test sayısı.
- Başarısız test sayısı.
- Error sayısı.
- Skipped sayısı.
- Maven build sonucu.

Parametreli test metodu sayısı ile ayrı test çalıştırması sayısını birbirinden ayır.

Mevcut 113 testin regresyon durumunu doğrula.

Yüzde 100 test başarısını yüzde 100 kod kapsamı olarak raporlama.

## 19. PDD dokümantasyonu

Geliştirme tamamlandığında aşağıdaki raporu oluştur:

docs/reports/028-asansor-arsiv-yonetimi-unit-testleri-raporu.md

Raporda:

- Geliştirme amacı.
- İncelenen production sınıfları.
- Oluşturulan test sınıfları.
- Genişletilen test sınıfları.
- Test kategorileri.
- Test metodu sayıları.
- Test çalıştırması sayıları.
- Önceki ve yeni toplam test sayısı.
- Gerçek Maven sonuçları.
- Tespit edilen eksiklikler.
- Test edilemeyen davranışlar.
- Integration Test gerektiren kontroller.

bulunmalıdır.

Mevcut dokümantasyonun ilgili bölümlerini güncelle:

- docs/prompts/README.md
- docs/reports/README.md
- docs/testing/02-unit-test-envanteri.md
- docs/testing/03-test-sonuclari.md
- docs/testing/04-gereksinim-test-izlenebilirligi.md
- docs/testing/05-gelecek-test-asamalari.md
- docs/requirements/05-izlenebilirlik-matrisi.md
- docs/modules/asansor-yonetimi/README.md

Yeni testleri PDD-027 kapsamında tanımlanan ilgili gereksinimlerle ilişkilendir.

PDD-028 promptu ile geliştirme raporu arasındaki bağlantıları oluştur.

Önceki PDD kayıtlarını değiştirme.

## 20. Zorunlu çalışma kuralları

AGENTS.md dosyasındaki bütün kurallara uy.

Backend portu: 8085

Frontend portu: 5175

Unit Test çalıştırmak için backend veya frontend sunucusu başlatma.

Portları değiştirme.

İşlem sonunda 8085 ve 5175 portlarının durumunu kontrol et.

Kullanıcıya veya başka projelere ait süreçleri kapatma.

Git ve GitHub işlemleri kesinlikle yasaktır.

- Git add yapma.
- Git commit yapma.
- Git push yapma.
- Git pull veya fetch yapma.
- GitHub API veya CLI kullanma.
- Branch işlemleri yapma.
- Git yapılandırmasına müdahale etme.

Bütün değişiklikleri yerel bilgisayarda bırak.

GitHub işlemlerini kullanıcı kendisi gerçekleştirecektir.

Minimum token tüketimiyle yalnızca gerekli kaynak ve test dosyalarına odaklan.

## 21. Sonuç raporu

Görev sonunda kısa bir rapor ver.

Test sınıfı | Önceki test sayısı | Yeni test sayısı | Toplam test sayısı

Ayrıca:

- Maven sonucu.
- Başarısız testler.
- Tespit edilen production eksiklikleri.
- Güncellenen PDD belgeleri.
- Integration Test gerektiren davranışlar.
- 8085 ve 5175 portlarının durumu.
- Git/GitHub işlemi yapılmadığı bilgisi.

Sonuç raporundan sonra dur.