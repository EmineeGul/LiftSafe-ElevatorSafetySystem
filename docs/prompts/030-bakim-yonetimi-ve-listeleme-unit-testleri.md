# PDD-030 – Bakım Yönetimi ve Listeleme Unit Testleri

## 1. Görevin amacı

LiftSafe projesinde PDD-029 kapsamında geliştirilen Bakım Yönetimi ve Listeleme modülünün gerekli ve anlamlı backend Unit Testlerini oluştur.

Proje dizini:

C:\YDG\LiftSafe

Geliştirmeye başlamadan önce AGENTS.md dosyasını oku ve bütün kurallarına uy.

Bu görev PDD yaklaşımı kapsamında gerçekleştirilecektir.

Temel amaç test sayısını artırmak değil; gerçek iş kurallarını, güvenlik kontrollerini, kritik sınır değerleri ve hata senaryolarını doğrulamaktır.

Gereksiz, birbirini tekrar eden veya hiçbir anlamlı davranışı doğrulamayan testler oluşturma.

Belirli bir test sayısına ulaşmaya çalışma.

## 2. PDD yaklaşımı

Göreve başlamadan önce bu promptun tamamını özgün haliyle aşağıdaki dosyaya kaydet:

docs/prompts/030-bakim-yonetimi-ve-listeleme-unit-testleri.md

PDD indeksine PDD-030 kaydını ekle.

Görev sonunda ilgili geliştirme ve test raporunu oluştur.

Stitch promptlarını veya tasarım görsellerini arşivleme.

docs/designs/ klasörüne müdahale etme.

Önceki PDD promptlarını ve geliştirme raporlarını değiştirme.

## 3. Mevcut proje durumunu incele

Öncelikle aşağıdaki belgeleri ve ilgili kaynak dosyalarını incele:

- docs/prompts/029-bakim-yonetimi-ve-listeleme-modulu.md
- docs/reports/029-bakim-yonetimi-ve-listeleme-modulu-raporu.md
- docs/modules/bakim-yonetimi/README.md
- Bakım Yönetimi ile ilgili gereksinimler.
- PDD-029 kapsamında oluşturulan backend sınıfları.
- Mevcut Unit Test sınıfları.
- V6__bakim_yonetimi_tablolari.sql

Yalnızca görev için gerekli dosyaları incele.

Mevcut proje durumu:

- 199 başarılı Unit Test.
- React frontend tamamlandı.
- Spring Boot backend tamamlandı.
- V6 migration oluşturuldu.
- bakimlar tablosu oluşturuldu.
- bakim_islem_gecmisi tablosu oluşturuldu.
- Dashboard entegrasyonu gerçekleştirildi.
- Açık bakım kaydı bulunan asansörlerin arşivlenmesi engellendi.

Mevcut API endpointleri:

- GET /api/bakimlar
- GET /api/bakimlar/istatistikler
- GET /api/bakimlar/performans
- GET /api/bakimlar/yaklasan
- GET /api/bakimlar/filtre-secenekleri

Mevcut 199 Unit Testin tamamını koru.

Gerçek production kodunda bulunmayan sınıfları, metotları veya iş kurallarını varsayma.

## 4. Test teknolojileri ve kod standartları

JUnit 5 ve Mockito kullan.

Mevcut test mimarisini koru.

Gerektiğinde aşağıdaki araçları kullan:

- @ExtendWith(MockitoExtension.class)
- @Mock
- @InjectMocks
- @Captor
- @ParameterizedTest
- @MethodSource
- @ValueSource

Arrange, Act, Assert yaklaşımını uygula.

Test metot isimleri Türkçe ve Türkçe karakter içermeyen şekilde oluşturulmalıdır.

Türkçe @DisplayName açıklamaları kullan.

Önemli mock, assertion ve verify işlemlerine kısa Türkçe yorumlar ekle.

Test edilen sınıfın kendisini mocklama.

Sistem tarihine bağımlı testler yerine mevcut Clock altyapısını kullanarak deterministik testler oluştur.

Thread.sleep kullanma.

## 5. Gereksiz testlerin önlenmesi

Aşağıdaki türde testler oluşturma:

- Basit getter ve setter testleri.
- Sadece constructor çalıştığını doğrulayan testler.
- Enum sabitlerinin varlığını doğrulayan testler.
- Her DTO alanı için ayrı ve anlamsız testler.
- Aynı iş kuralını farklı isimlerle tekrar test eden senaryolar.
- Mock nesnesine verilen değerin yine mock nesnesinden döndüğünü doğrulayan testler.
- Gerçek bir assertion içermeyen testler.
- Framework tarafından zaten sağlanan standart davranışların gereksiz testleri.
- Yalnızca test sayısını veya kod kapsamını artırmak amacıyla oluşturulan testler.

Aynı iş kuralına ait farklı girdiler için anlamlı olduğunda parametreli test kullan.

Birbiriyle ilişkili alanları tek bir mantıklı senaryoda doğrula.

Mevcut 199 test içerisinde zaten doğrulanan genel kimlik doğrulama ve asansör davranışlarını gereksiz yere tekrar etme.

Ancak bakım modülüne özgü yeni güvenlik ve entegrasyon davranışlarını mutlaka test et.

## 6. Bakım listeleme testleri

Mevcut BakimServisi veya ilgili servis sınıflarını incele.

Aşağıdaki temel davranışları doğrula:

- Yetkili şirket yöneticisinin kendi şirketine ait bakım kayıtlarını listeleyebilmesi.
- Bakım kayıtlarının ilgili DTO nesnelerine doğru dönüştürülmesi.
- Boş bakım listesinin doğru şekilde döndürülmesi.
- Sayfalama bilgilerinin doğru oluşturulması.
- Tamamlanmamış bakım kayıtlarında gerçekleşme tarihi ve bakım sonucunun oluşturulmaması.
- Arşivlenmiş asansörlere ait geçmiş bakım kayıtlarının korunması ve görüntülenebilmesi.

DTO dönüşümünde yalnızca iş mantığı açısından önemli alanları doğrula.

Her DTO alanı için ayrı test oluşturma.

## 7. Şirket izolasyonu ve yetkilendirme

Bu bölüm kritik önceliklidir.

Mevcut servis seviyesindeki güvenlik kontrollerine göre aşağıdaki davranışları doğrula:

- Şirket kapsamının kimliği doğrulanmış kullanıcı üzerinden belirlenmesi.
- Bakım listeleme sorgusunun doğru şirket kimliğiyle gerçekleştirilmesi.
- Başka şirkete ait asansör veya personel kimliği kullanılarak yetkisiz veri elde edilmesinin engellenmesi.
- İstatistik, performans, yaklaşan bakım ve filtre seçenekleri sorgularında şirket kapsamının korunması.
- Şirket kimliği bulunmayan veya mevcut iş kurallarına göre yetkisiz kullanıcıların reddedilmesi.
- Yetkisiz işlemlerde korunan verilere erişim sağlayan repository sorgularının gerçekleştirilmemesi.

Aynı güvenlik kontrolü ortak bir servis metodunda uygulanıyorsa gereksiz tekrar oluşturma.

Ancak farklı endpointlerin şirket kapsamını doğru kullandığını anlamlı şekilde doğrula.

Spring Security filtre zincirini ve gerçek HTTP/JWT yetkilendirmesini Unit Test ile doğrulanmış gibi raporlama.

Bu kontroller Integration Test aşamasına bırakılacaktır.

## 8. Arama, filtreleme ve sayfalama

Mevcut sorgu altyapısına göre aşağıdaki gerekli davranışları doğrula:

- Arama parametresinin doğru işlenmesi.
- Asansör, bakım türü, bakım durumu, personel ve öncelik filtrelerinin doğru sorguya aktarılması.
- Birden fazla filtrenin birlikte kullanılabilmesi.
- Geçerli tarih aralığının doğru işlenmesi.
- Başlangıç tarihi bitiş tarihinden sonra olduğunda isteğin reddedilmesi.
- Sayfalama parametrelerinin doğru işlenmesi.
- Geçersiz sayfa büyüklüğü veya sıralama alanının mevcut sözleşmeye göre reddedilmesi ya da güvenli varsayılana dönüştürülmesi.
- Geciken bakım filtresinin doğru durum ve tarih koşullarını kullanması.

Her filtre için yalnızca mock çağrısını tekrar eden ayrı testler yazmak yerine uygun birleşik senaryolar kullan.

Repository mock ile yapılan doğrulamaların gerçek PostgreSQL sorgu davranışını kanıtlamadığını raporda belirt.

## 9. Bakım durumu ve gecikme hesaplaması

Bu bölüm kritik önceliklidir.

Mevcut iş kurallarına göre aşağıdaki durumları doğrula:

- Gelecekte planlanan bakımın PLANLANDI olarak değerlendirilmesi.
- Bugün planlanan bakımın gecikmiş kabul edilmemesi.
- Planlanan tarihi geçmiş ve henüz başlamamış bakımın GECIKTI olarak değerlendirilmesi.
- Başlatılmış bakımın tarihi geçmiş olsa bile DEVAM_EDIYOR durumunu koruması.
- Devam eden bakımın gecikme bilgisinin doğru hesaplanması.
- Tamamlanmış bakımın aktif gecikmiş bakım olarak değerlendirilmemesi.
- İptal edilmiş bakımın aktif gecikmiş bakım olarak değerlendirilmemesi.
- Gecikme gün sayısının doğru hesaplanması.

Bugün, dün ve yarın gibi kritik tarih sınırlarını sabit Clock kullanarak doğrula.

Aynı durum hesaplama metodunu farklı test sınıflarında gereksiz yere tekrar test etme.

Uygun senaryoları parametreli testlerle birleştir.

## 10. Bakım istatistikleri

Mevcut istatistik hesaplama mantığını incele.

Aşağıdaki davranışları doğrula:

- Planlanan, devam eden, tamamlanan, geciken ve iptal edilen bakım sayılarının doğru oluşturulması.
- Geciken bakımın aynı anda planlanan bakım olarak tekrar sayılmaması.
- Devam eden fakat gecikmiş bakımın temel durumunun korunması.
- Hiç bakım kaydı bulunmadığında istatistiklerin sıfır olarak oluşturulması.
- Arşivlenmiş asansörlerin aktif operasyonel bakım istatistiklerinden çıkarılması.
- Geçmiş tamamlanmış bakım kayıtlarının mevcut istatistik sözleşmesine uygun korunması.
- Geciken bakım kaydı sayısı ile geciken farklı asansör sayısının karıştırılmaması.

İstatistik hesaplamaları tamamen PostgreSQL sorgusunda gerçekleştiriliyorsa Mockito ile sahte hesaplama doğrulaması oluşturma.

Bu durumda yalnızca servis seviyesindeki gerçek dönüşüm ve sorgu parametrelerini test et.

SQL hesaplamalarının doğruluğunu Integration Test aşamasına bırak.

## 11. Aylık bakım performansı

Mevcut performans hesaplama mantığına göre gerekli testleri oluştur:

- Son altı takvim ayının doğru belirlenmesi.
- Yıl geçişinde ay aralığının doğru oluşturulması.
- Veri bulunmayan ayların sıfır değerle gösterilmesi.
- Planlanan ve tamamlanan bakım bilgilerinin doğru aylara eşlenmesi.
- Geciken bakım serisinin mevcut hesaplama sözleşmesine uygun oluşturulması.
- Arşivlenmiş asansörlere ait geçmiş tamamlanmış bakımların korunması.

Yalnızca Java tarafında gerçekten gerçekleştirilen hesaplama ve dönüşümleri Unit Test ile doğrula.

SQL sorgusunun sonucunu mocklayıp aynı değerin döndüğünü doğrulayan anlamsız testler oluşturma.

## 12. Yaklaşan bakımlar

Aşağıdaki kritik tarih ve durum kurallarını doğrula:

- Bugün planlanan bakımın yaklaşan bakım kapsamına dahil edilmesi.
- Yedi günlük tarih aralığının başlangıç ve bitiş sınırlarının doğru hesaplanması.
- Belirlenen tarih aralığı dışındaki kayıtların sorgu kapsamına alınmaması.
- Tamamlanan ve iptal edilen bakımların yaklaşan bakım kapsamından çıkarılması.
- Arşivlenmiş asansörlere ait bakımların yaklaşan bakım kapsamından çıkarılması.
- En yakın bakım tarihine göre sıralama kuralının uygulanması.
- Kayıt bulunmadığında boş sonuç döndürülmesi.

Yalnızca mevcut servis mantığıyla gerçekten doğrulanabilen davranışları test et.

Repository sorgusunun gerçek filtreleme ve sıralama davranışını Integration Test aşamasına bırak.

## 13. Filtre seçenekleri

Asansör ve sorumlu personel filtre seçenekleri için gerekli kontrolleri doğrula:

- Yalnızca ilgili şirkete ait seçeneklerin sorgulanması.
- Geçmiş kayıtların filtrelenebilmesi için arşivlenmiş asansör ve pasif personel bilgilerinin mevcut sözleşmeye uygun işlenmesi.
- Seçeneklerin doğru DTO biçimine dönüştürülmesi.

Bu bölümde gereksiz sayıda test oluşturma.

## 14. Asansör arşiv yönetimi entegrasyonu

PDD-029 kapsamında Asansör Arşiv Yönetimi modülüne eklenen açık bakım kontrolünü incele.

Aşağıdaki kritik senaryoları doğrula:

- Açık bakım kaydı bulunmayan asansörün arşivlenebilmesi.
- Planlanmış bakım kaydı bulunan asansörün arşivlenmesinin engellenmesi.
- Gecikmiş ancak henüz tamamlanmamış bakım kaydı bulunan asansörün arşivlenmesinin engellenmesi.
- Devam eden bakım kaydı bulunan asansörün arşivlenmesinin engellenmesi.
- Yalnızca tamamlanmış veya iptal edilmiş geçmiş bakım kayıtları bulunan asansörün arşivlenebilmesi.
- Arşivleme reddedildiğinde asansör durumunun değiştirilmemesi.
- Başarısız arşivleme sonrasında başarılı işlem geçmişi oluşturulmaması.
- Bakım kontrolünün ilgili şirket ve asansör kapsamında gerçekleştirilmesi.

Mevcut AsansorArsivServisiTest sınıfını gerektiğinde genişlet.

PDD-028 kapsamında zaten test edilmiş arşivleme davranışlarını tekrar yazma.

Yalnızca PDD-029 ile eklenen yeni bakım entegrasyonu davranışlarına odaklan.

Kalıcı silme güvenlik politikasını değiştirme.

## 15. Dashboard entegrasyonu

Mevcut Dashboard bakım verisi entegrasyonunu incele.

Dashboard için ayrı bir Java iş mantığı veya veri dönüşümü bulunuyorsa gerekli testleri oluştur.

Dashboard yalnızca mevcut bakım API endpointlerini frontend üzerinden kullanıyorsa bunun için anlamsız backend Unit Testleri oluşturma.

Mevcut istatistik ve yaklaşan bakım servislerinin testlerini tekrar etme.

## 16. Hata yönetimi ve sınır değerler

Gerçek uygulama davranışına göre gerekli hata senaryolarını doğrula:

- Geçersiz tarih aralığı.
- Geçersiz filtre veya enum değeri.
- Geçersiz sayfalama ve sıralama parametreleri.
- Yetkisiz şirket kapsamı.
- Eksik zorunlu istek bilgileri.
- Mevcut iş kurallarında anlamlı olan null değer kontrolleri.

Spring MVC tarafından otomatik olarak gerçekleştirilen HTTP parametre dönüşümlerini Unit Test ile taklit etmeye çalışma.

Bean Validation sınıflarında özel iş kuralları varsa bağımsız Validator ile test et.

Repository hataları için yalnızca uygulamanın özel hata yönetimi bulunuyorsa test oluştur.

## 17. Test organizasyonu

Mevcut production sınıflarına göre uygun test sınıflarını oluştur.

Önerilen isimler:

- BakimServisiTest.java
- BakimDurumuTest.java
- BakimIstatistikleriTest.java
- BakimListeSorgusuTest.java

Bu isimler yalnızca öneridir.

Gerçekte bulunmayan production sınıfları için test sınıfı oluşturma.

Bir servis sınıfının bütün davranışları makul büyüklükte tek test sınıfında doğrulanabiliyorsa gereksiz yere parçalama.

Asansör arşiv entegrasyonu için mevcut test sınıfını genişlet.

Ortak test verileri gerektiğinde küçük ve anlaşılır yardımcı metotlar kullan.

## 18. Görev kapsamı dışında kalan işlemler

Bu görev yalnızca mevcut Bakım Yönetimi ve Listeleme modülünün backend Unit Testlerini kapsamaktadır.

Aşağıdaki işlemleri gerçekleştirme:

- Yeni Bakım Planlama geliştirmesi.
- Bakım Detay geliştirmesi.
- Bakım Düzenleme geliştirmesi.
- Bakım başlatma veya tamamlama geliştirmesi.
- Bakım iptal işlemi geliştirmesi.
- Bakım kontrol listesi geliştirmesi.
- Frontend testleri.
- Integration Testler.
- Selenium testleri.
- Excel tabanlı testler.
- JaCoCo yapılandırması.
- Gerçek PostgreSQL bağlantısı.
- Flyway migration çalıştırılması.
- Spring Boot uygulama context'inin başlatılması.
- Gerçek HTTP istekleri.
- Jenkinsfile değişikliği.

Production kodunda bir hata veya eksik iş kuralı tespit edersen gizleme.

İlgili davranışı, etkisini ve önerilen düzeltmeyi raporla.

Testleri geçirmek amacıyla production iş kurallarını değiştirme.

Mevcut testleri silme, devre dışı bırakma veya assertion kaldırma.

## 19. Testlerin çalıştırılması

Backend dizininde aşağıdaki komutu çalıştır:

mvn.cmd test

Gerçek Maven ve Surefire sonuçlarını incele.

Aşağıdaki bilgileri ayrı ayrı raporla:

- Önceki test çalıştırması sayısı: 199.
- Yeni test metodu sayısı.
- Parametreli test metodu sayısı.
- Yeni test çalıştırması sayısı.
- Toplam test çalıştırması sayısı.
- Başarılı test sayısı.
- Failures.
- Errors.
- Skipped.
- Maven build sonucu.

Mevcut 199 testin tamamının korunduğunu doğrula.

Başarılı test sayısını kod kapsamı yüzdesi olarak raporlama.

Belirli bir test sayısı hedefi yoktur.

Gerekli bütün iş kuralları doğrulandığında yeni test eklemeyi bırak.

## 20. PDD geliştirme ve test raporu

Görev tamamlandığında aşağıdaki dosyayı oluştur:

docs/reports/030-bakim-yonetimi-ve-listeleme-unit-testleri-raporu.md

Raporda:

- Test geliştirme amacı.
- İncelenen production sınıfları.
- Oluşturulan test sınıfları.
- Genişletilen mevcut test sınıfları.
- Doğrulanan iş kuralları.
- Kritik güvenlik senaryoları.
- Tarih ve durum sınır değerleri.
- Test metodu ve test çalıştırması sayıları.
- Gerçek Maven sonuçları.
- Tespit edilen production eksiklikleri.
- Integration Test aşamasına bırakılan kontroller.

bulunmalıdır.

Her yeni testin hangi gerçek iş kuralını, gereksinimi veya hata senaryosunu doğruladığını test envanterinde belirt.

Gereksiz test tekrarlarının önlendiğini kontrol et.

## 21. Mevcut dokümantasyonun güncellenmesi

Aşağıdaki belgeleri gerektiği ölçüde güncelle:

- docs/README.md
- docs/prompts/README.md
- docs/reports/README.md
- docs/testing/02-unit-test-envanteri.md
- docs/testing/03-test-sonuclari.md
- docs/testing/04-gereksinim-test-izlenebilirligi.md
- docs/testing/05-gelecek-test-asamalari.md
- docs/requirements/05-izlenebilirlik-matrisi.md
- docs/modules/bakim-yonetimi/README.md
- docs/modules/asansor-yonetimi/README.md

Yeni testleri PDD-029 kapsamında tanımlanan mevcut gereksinimlerle ilişkilendir.

Önceki gereksinim numaralarını değiştirme.

PDD-030 özgün promptu ile test raporu arasındaki bağlantıları oluştur.

Önceki PDD kayıtlarını koru.

Stitch dokümantasyonuna müdahale etme.

## 22. Zorunlu çalışma kuralları

AGENTS.md içerisindeki bütün kurallara uy.

Backend portu: 8085

Frontend portu: 5175

Unit Test çalıştırmak için backend veya frontend sunucusu başlatma.

Portları değiştirme.

İşlem sonunda 8085 ve 5175 portlarının durumunu kontrol et.

Kullanıcıya, Jenkins'e, PostgreSQL'e veya başka projelere ait süreçleri kapatma.

Git ve GitHub işlemleri kesinlikle yasaktır.

- Git add yapma.
- Git commit yapma.
- Git push yapma.
- Git pull yapma.
- Git fetch yapma.
- GitHub API veya CLI kullanma.
- Branch işlemleri gerçekleştirme.
- Git yapılandırmasına müdahale etme.

Bütün değişiklikleri yerel bilgisayarda bırak.

GitHub işlemlerini kullanıcı kendisi gerçekleştirecektir.

Jenkinsfile dosyasını değiştirme.

Minimum token tüketimiyle yalnızca gerekli kaynak ve test dosyalarına odaklan.

Gereksiz refactoring veya kapsam dışı geliştirme gerçekleştirme.

## 23. Sonuç raporu

Görev sonunda kısa ve doğrulanabilir bir sonuç raporu ver.

Aşağıdaki tabloyu gerçek test sonuçlarıyla oluştur:

Test sınıfı | Önceki test sayısı | Yeni test sayısı | Toplam test sayısı

Ayrıca aşağıdaki bilgileri belirt:

- PDD-030 durumu.
- Yeni test metodu sayısı.
- Yeni test çalıştırması sayısı.
- Toplam başarılı test sayısı.
- Maven build sonucu.
- Tespit edilen eksiklikler.
- Integration Test gerektiren davranışlar.
- Güncellenen PDD belgeleri.
- 8085 ve 5175 portlarının durumu.
- Git ve GitHub işlemi yapılmadığı bilgisi.

PDD-030 özgün prompt ve geliştirme raporu dosyalarının bağlantılarını ver.

Görev tamamlandıktan sonra dur.

Yeni Bakım Planlama modülünün geliştirmesine kendiliğinden başlama.