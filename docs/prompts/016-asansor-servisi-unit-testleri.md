# PDD-016 – Asansör Servisi Unit Testleri

- PDD numarası: PDD-016
- Başlık: Asansör Servisi Unit Testleri
- Arşivleme türü: Geriye dönük yeniden oluşturulmuş prompt
- Durum: Geçmiş geliştirme
- Geliştirme tarihi: Belirtilmemiş

---

LiftSafe projesinin mevcut Asansör Yönetimi backend modülü için anlamlı Unit Testler oluştur.

Mevcut kimlik doğrulama modülüne ait 26 Unit Testi koru.

Bu aşamada Codex kullanım hakkı sınırlı olduğundan yalnızca AsansorServisi sınıfının temel iş kurallarına odaklan.

JUnit 5 ve Mockito kullan.

Test dosyası:

backend/src/test/java/com/liftsafe/unit/service/AsansorServisiTest.java

Öncelikle mevcut AsansorServisi, AsansorRepository, ilgili DTO ve Entity sınıflarını incele.

Aşağıdaki davranışları test et:

## Başarılı kayıt

- Geçerli bilgilerle yeni asansör oluşturulması.
- Asansör kodunun mevcut normalizasyon kurallarına uygun kaydedilmesi.
- Yeni asansörün uygunluk durumunun değerlendirilmedi olarak belirlenmesi.

## Kod benzersizliği

- Aynı şirket içerisinde tekrar eden asansör kodunun reddedilmesi.
- Farklı şirketlerin aynı asansör kodunu kullanabilmesi.

## Şirket izolasyonu

- Başka şirkete ait asansör kaydına erişimin reddedilmesi.
- Listeleme ve sayfalama işlemlerinin kullanıcının şirketiyle sınırlandırılması.
- Bulunmayan asansör için uygun exception oluşturulması.

## Veri doğrulama

- Gelecekteki üretim yılının reddedilmesi.
- Geçersiz montaj, bakım ve denetim tarihi ilişkilerinin reddedilmesi.

Birbiriyle ilişkili kontrolleri aynı anlamlı test içerisinde gerçekleştirebilirsin.

Mevcut iş kurallarına göre testleri oluştur. Gerçekte bulunmayan servis metotlarını varsayma.

Repository ve diğer bağımlılıkları Mockito ile mockla.

Test edilen AsansorServisi sınıfının kendisini mocklama.

Arrange, Act, Assert yaklaşımını kullan.

Test metot isimlerini Türkçe ve Türkçe karakter içermeyen şekilde oluştur.

Önemli mock ve assertion işlemlerini kısa Türkçe yorumlarla açıkla.

Gerçek PostgreSQL bağlantısı kurma.

Spring Boot uygulama context'ini başlatma.

Production kodlarını testleri geçirmek amacıyla değiştirme.

Mevcut 26 testi koru.

Backend dizininde mvn.cmd test komutunu çalıştır.

Yeni test sayısını ve toplam Maven test sonucunu raporla.

Bu aşamada Jenkinsfile, Integration Test, Selenium E2E Test ve diğer modüller üzerinde çalışma yapma.
