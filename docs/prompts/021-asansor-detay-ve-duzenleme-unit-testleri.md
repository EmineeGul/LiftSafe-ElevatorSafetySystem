# PDD-021 – Asansör Detay ve Düzenleme Modülleri Unit Testleri

- PDD numarası: PDD-021
- Başlık: Asansör Detay ve Düzenleme Modülleri Unit Testleri
- Arşivleme türü: Geriye dönük özetlenmiş geliştirme promptu.
- Durum: Geçmiş geliştirme.
- Geliştirme tarihi: Belirtilmemiş

---

## Geliştirme amacı

Asansör Detay ve Asansör Bilgilerini Düzenleme modüllerinin anlamlı bütün backend iş kuralları için Unit Testler oluştur.

Mevcut 35 Unit Testi koru.

JUnit 5 ve Mockito kullan.

## İncelenecek sınıflar

- AsansorServisi
- AsansorDosyaServisi
- DosyaBicimi
- AsansorGuncellemeIstegi
- İlgili DTO sınıfları.
- İlgili Repository sınıfları.
- İlgili Entity sınıfları.
- Mevcut test sınıfları.

## Asansör detay testleri

- Geçerli asansör detay bilgilerinin getirilmesi.
- Genel, teknik ve konum bilgilerinin DTO nesnesine doğru aktarılması.
- Fotoğraf ve belge bilgilerinin doğru aktarılması.
- Opsiyonel alanların boş olması.
- Fotoğrafı veya belgesi bulunmayan asansörlerin görüntülenmesi.
- Değerlendirilmemiş uygunluk durumunun korunması.

## Şirket izolasyonu testleri

- Kullanıcının kendi şirketine ait verilere erişebilmesi.
- Başka şirkete ait fotoğraf ve belgelere erişimin reddedilmesi.
- Başka şirkete ait işlem geçmişine erişimin reddedilmesi.
- Farklı asansöre ait fotoğraf veya belge kimliğiyle işlem yapılmasının engellenmesi.
- Yetki kontrolü başarısız olduğunda kayıt veya dosya işlemlerinin gerçekleştirilmemesi.

## Fotoğraf yönetimi testleri

- Geçerli fotoğraf yükleme.
- İlk fotoğrafın ana fotoğraf olarak belirlenmesi.
- Sonraki fotoğrafın mevcut ana fotoğrafı izinsiz değiştirmemesi.
- Fotoğraf metadata bilgilerinin doğru oluşturulması.
- Boş dosyanın reddedilmesi.
- Geçersiz dosya formatının reddedilmesi.
- Maksimum dosya boyutunun aşılması.
- Maksimum fotoğraf adedinin aşılması.
- Sınır değerlerde geçerli dosyaların kabul edilmesi.
- Geçersiz dosya içeriğinin reddedilmesi.
- Ana fotoğraf değiştirme.
- Önceki ana fotoğraf durumunun kaldırılması.
- Birden fazla ana fotoğraf oluşmasının servis seviyesinde engellenmesi.
- Başka asansöre veya şirkete ait fotoğrafın ana fotoğraf yapılamaması.
- Fotoğraf silme.
- Ana fotoğraf silindiğinde mevcut iş kuralının uygulanması.
- Son fotoğrafın silinmesi.
- Başarısız işlemlerde başarılı işlem geçmişi oluşturulmaması.

## Teknik belge testleri

- Geçerli PDF ve desteklenen diğer belge formatlarının kabul edilmesi.
- Belge türü ve metadata bilgilerinin doğru oluşturulması.
- Boş belgenin reddedilmesi.
- Geçersiz belge türünün reddedilmesi.
- Desteklenmeyen dosya formatının reddedilmesi.
- Dosya boyutu sınırının uygulanması.
- Geçersiz dosya içeriğinin reddedilmesi.
- Belge görüntüleme ve indirme.
- Bulunmayan belge için uygun hata oluşturulması.
- Başka şirkete veya asansöre ait belgeye erişimin reddedilmesi.
- Belge silme.
- Yetkisiz belge silme işleminin reddedilmesi.
- Başarılı işlemlerin işlem geçmişine aktarılması.

## Dosya güvenliği testleri

- Dosya uzantısı ile gerçek içeriğin uyuşmaması.
- Desteklenmeyen dosya uzantılarının reddedilmesi.
- MIME türünün tek başına güvenilir kabul edilmemesi.
- Geçersiz dosya imzasının reddedilmesi.
- Path traversal içeren dosya isimlerinin güvenli şekilde işlenmesi.
- Dosya isimlerinin güvenli yönetilmesi.
- Aynı isimli dosyaların birbirinin üzerine yazılmaması.
- Depolama hatalarının mevcut iş kurallarına uygun yönetilmesi.

Mevcut dosya depolama mimarisini incele.

Gerçek kullanıcı dosyaları kullanma.

Yapay test içerikleri oluştur.

Fiziksel dosya sistemi kullanılıyorsa izole testlerde @TempDir kullan.

Veritabanı tabanlı dosya depolama kullanılıyorsa bellek içi yapay dosyalarla ilgili servis davranışlarını test et.

## Asansör güncelleme testleri

- Geçerli bilgilerle asansör güncelleme.
- Genel bilgilerin güncellenmesi.
- Teknik özelliklerin güncellenmesi.
- Konum bilgilerinin güncellenmesi.
- Bakım planlama bilgilerinin güncellenmesi.
- Teknik notların güncellenmesi.
- Opsiyonel alanların temizlenmesi.
- Güncelleme sonucunun doğru DTO nesnesine aktarılması.
- Asansör kimliğinin korunması.
- Yeni asansör kaydı oluşturulmaması.
- Şirket kimliğinin korunması.
- Oluşturan kullanıcının korunması.
- Oluşturulma tarihinin korunması.
- Son güncelleme bilgilerinin doğru oluşturulması.
- Asansörün kendi mevcut koduyla güncellenebilmesi.
- Yeni benzersiz kodun kabul edilmesi.
- Aynı şirkette tekrar eden kodun reddedilmesi.
- Farklı şirkette aynı kodun kabul edilmesi.
- Büyük-küçük harf ve boşluk normalizasyonu.
- Zorunlu alan doğrulamaları.
- Geçersiz üretim yılı.
- Geçersiz tarih ilişkileri.
- Geçersiz teknik değerler.
- Teknik not uzunluk sınırı.
- Başka şirkete ait teknisyenin reddedilmesi.
- Pasif veya uygun olmayan personelin reddedilmesi.
- Başka şirkete ait asansörün güncellenmesinin reddedilmesi.
- Bulunmayan asansörün güncellenmesinin reddedilmesi.
- Korunan alanların yetkisiz değiştirilmesinin engellenmesi.
- Başarısız doğrulama sonrasında kayıt yapılmaması.
- Mevcut sürüm kontrolü ve optimistic locking davranışları.

## Değişiklik takibi testleri

- Tek alan değişikliğinin belirlenmesi.
- Birden fazla alan değişikliğinin belirlenmesi.
- Değişmeyen alanların değişiklik listesine eklenmemesi.
- Önceki ve yeni değerlerin doğru kaydedilmesi.
- Boş değerden dolu değere geçiş.
- Dolu değerden boş değere geçiş.
- Normalizasyon sonrası eşdeğer değerlerin gereksiz değişiklik oluşturmaması.
- Değişiklik yapılmadığında gereksiz geçmiş kaydı oluşturulmaması.
- Başarısız güncellemede başarılı geçmiş kaydı oluşturulmaması.

## İşlem geçmişi testleri

- Başarılı asansör güncellemesinin kaydedilmesi.
- Fotoğraf ekleme ve silme işlemlerinin kaydedilmesi.
- Ana fotoğraf değiştirme işleminin kaydedilmesi.
- Belge ekleme ve silme işlemlerinin kaydedilmesi.
- İşlemi gerçekleştiren kullanıcının doğru belirlenmesi.
- Asansör kimliğinin doğru kaydedilmesi.
- İşlem türünün doğru kaydedilmesi.
- İşlem tarihinin doğru oluşturulması.
- Hassas bilgilerin geçmişe aktarılmaması.
- Boş işlem geçmişinin doğru döndürülmesi.
- Sayfalama.
- İşlem türü filtreleme.
- Tarih aralığı filtreleme.
- Geçersiz tarih aralığının reddedilmesi.
- Sıralama.
- Şirket izolasyonu.

## Güvenlik ve uygunluk testleri

Mevcut backend iş kuralları bulunuyorsa:

- Denetim kaydı bulunmadığında doğru boş yanıtın oluşturulması.
- Değerlendirilmemiş uygunluk durumunun korunması.
- Genel asansör güncellemesiyle otomatik uygunluk onayı verilmemesi.
- Sahte denetim veya uygunluk kayıtları oluşturulmaması.

Henüz geliştirilmemiş modüller için varsayımsal testler oluşturma.

## Test standartları

- JUnit 5 ve Mockito kullan.
- Arrange, Act, Assert yaklaşımını uygula.
- Test metot isimlerini Türkçe ve Türkçe karakter içermeyen şekilde oluştur.
- Türkçe DisplayName açıklamaları kullan.
- Gerektiğinde parametreli testler oluştur.
- Test edilen sınıfın kendisini mocklama.
- Gerçek PostgreSQL bağlantısı kurma.
- Gerçek Spring Context başlatma.
- Gerçek HTTP isteği gönderme.
- Production kodlarını testleri geçirmek amacıyla değiştirme.
- Anlamsız veya tekrar eden testler oluşturma.
- Başarısız testleri gizleme.
- Bean Validation kurallarını uygun bağımsız Validator testleriyle doğrula.

Gerçek PostgreSQL constraint, transaction rollback, eşzamanlı işlem ve Spring Security filtre zinciri davranışlarını Unit Test ile kanıtlanmış gibi raporlama.

## Çalıştırma ve raporlama

Backend dizininde mvn.cmd test komutunu çalıştır.

Mevcut 35 testi koru.

Yeni test sınıflarını, test sayılarını, başarılı ve başarısız testleri raporla.

Integration Test, Selenium E2E, React testleri, Excel testleri ve Jenkinsfile değişiklikleri bu aşamanın kapsamı dışındadır.

AGENTS.md kurallarına uy.
