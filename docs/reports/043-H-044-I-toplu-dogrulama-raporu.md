# PDD-043-H ve PDD-044-I · PASS

25.12.2026 · [Özgün prompt](../prompts/043-H-044-I-toplu-dogrulama.md) · PDD-043 ve PDD-044 kapalı

## Derleme ve PostgreSQL 17

Gerçek veritabanına bağlanılmadı. Yerel geçici kümelerde Flyway önce V12'ye kadar çalıştı. Tek taslak kısıtı ikinci kaydı 23505 ile reddetti. V13 eski bulgu tarihini müdahale zamanından taşıdı. V14 ilk denemede geri alındı. İki CHECK ve üç FOREIGN KEY önüne eksik ADD eklendi. Hedefli testte Flyway doğrulaması geçti ve başka şirketin bulgusuna belge bağlama 23503 ile reddedildi. Uygulamanın ayrı boş kümesinde V12, V13 ve V14 başarı kayıtları da okundu.

Tek tam paket çalıştırmasında 386 testten 385'i geçti, 1 migration hatası oluştu, atlanan yok. Düzeltmeden sonra yalnız Pdd044MigrationTest çalıştı ve geçti. Benzersiz sonuç 386/386. Yeni kapsam 2 birim ve 1 entegrasyon testi. Entegrasyon testi yalnız PDD_IZOLE_PORT tanımlandığında yerel pdd044_test veritabanında rastgele şema kullanır.

Frontend build geçti. Chrome eksik Alanlar importunu ve özet panelinin alt içeriği göstermediğini ortaya çıkardı. Her düzeltme sonrası yalnız frontend paketi yenilendi. Son pakette ilerleme 5/5 gösterildi.

## Chrome ve canlı API

- Genel Bakış, Müdahale Kayıtları, Teknik Bulgular, Çözüm ve Sonuç, Fotoğraflar ve Belgeler, İşlem Geçmişi açıldı. Çözüm açıklaması, belge ve beş geçmiş satırı kayıt sonrası kontrol edildi.
- Farklı şirket yöneticisi 404, teknisyen 403 aldı. Detay, belge listesi, geçmiş, müdahale okuma, yazma ve tamamlama sınandı.
- İnceleme ve teşhis yeniden yüklemede korundu. İşlem, bulgu, kontrol ve sonuç birlikte yazıldı. Ayrılma iptali, 400 ve 409 sonrasında form verisi korundu. Çakışmada diğer oturumun kaydı değişmedi.
- İşlem ve bulgu bağlantılı PNG yüklendi, iki ekranda açıldı. PDF ön izleme çerçevesi açıldı. İki dosyanın inen baytları özgün içerikle eşleşti.
- Eksik kayıt ve başarısız kontrol 400, kritik açık bulgu 409 verdi. Başarılı müdahale COZUMLENDI oldu. Başarısız müdahale BASARISIZ kaydedildi, arıza MUDAHALE_EDILIYOR kaldı. İki bulgu açık, asansör KOSULLU kaldı. Çözülen arızada rapor ve salt okunur form görüldü. Açık arızada doğrudan rapor adresi içerik göstermedi.
- Eşzamanlı taslak ve tamamlama çiftlerinin her birinde 200 ve 409 alındı. Tek işlem ve oluşturma dahil üç geçmiş satırı doğrulandı. Tamamlanmış isteğin tekrarı 409 verdi.

## Görsel kanıt

1400 × 900 [detay](043-H-044-I-toplu-dogrulama/detail.jpg), [müdahale](043-H-044-I-toplu-dogrulama/panel.jpg), [onay](043-H-044-I-toplu-dogrulama/modal.jpg). 390 × 844 [detay](043-H-044-I-toplu-dogrulama/mobile.jpg) ve [müdahale](043-H-044-I-toplu-dogrulama/mobileform.jpg) sayfa genişliği 390 piksel kaldı. Stitch referansı bulunmadığı için birebir uyum değerlendirilmedi.

## Süreçler

Başlangıçta ve kapanışta 8085 ve 5175 üzerinde dinleyici yoktu. Yerel saatle 08:34:48'de başlayan Python 39472 (üst 20352, `python -u -X utf8 .pdd43/run.py live`) üretim çıktısını 5175'te sundu. Vite sunucusu açılmadı, command-lock bulunmadı. Alt süreç Java 58740, 08:34:55, `java @java.args --server.address=127.0.0.1` ile Spring Boot'u 8085'te çalıştırdı. Java alt süreci yoktu ve normal kapanış kodu 0 oldu. Playwright 26436, Chrome 52160 ve alt süreçleri kapandı. PostgreSQL 12492 ilk yol karşılaştırması sonrası kimliği doğrulanarak pg_ctl ile kapatıldı. PostgreSQL 57016 ve 48632 de kapandı.
