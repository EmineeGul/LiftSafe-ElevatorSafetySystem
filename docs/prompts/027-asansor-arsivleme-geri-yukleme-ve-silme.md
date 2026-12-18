# PDD-027 – Asansör Arşivleme, Geri Yükleme ve Silme Yönetimi

## 1. Görevin amacı

LiftSafe projesinin mevcut Asansör Yönetimi modülüne asansör arşivleme, arşivden geri yükleme ve kontrollü kalıcı silme özellikleri ekle.

Proje dizini:

C:\YDG\LiftSafe

Mevcut teknolojileri, katmanlı mimariyi, frontend tasarımını ve şirket izolasyonu kurallarını koru.

Geliştirmeye başlamadan önce AGENTS.md dosyasını oku.

Bu geliştirme PDD yaklaşımı kapsamında gerçekleştirilecektir.

Promptun tamamını geliştirmeye başlamadan önce aşağıdaki dosyaya kaydet:

docs/prompts/027-asansor-arsivleme-geri-yukleme-ve-silme.md

PDD indeksine yeni kaydı ekle.

## 2. İş senaryosu

Bir asansörün bakım hizmeti mevcut firmadan alınarak başka bir firmaya verilebilir.

Bu durumda şirket yöneticisi ilgili asansörü tamamen silmek yerine arşive alabilmelidir.

Arşive alınan asansörün geçmiş kayıtları korunmalıdır.

Asansör daha sonra tekrar aynı firmaya dönerse yeni bir asansör kaydı oluşturulmadan mevcut kayıt arşivden geri yüklenebilmelidir.

Belirlenen arşiv saklama süresi dolduğunda şirket yöneticisi, ilgili asansörü arşivde tutmaya devam edebilmeli veya gerekli koşullar sağlanıyorsa kalıcı olarak silebilmelidir.

Otomatik kalıcı silme gerçekleştirilmemelidir.

## 3. Asansör yaşam döngüsü

Mevcut aktif ve pasif kayıt durumlarını incele.

Arşivlenmiş durumunu mevcut kayıt durumlarıyla karıştırmadan modelle.

Desteklenmesi gereken temel durumlar:

- AKTIF
- PASIF
- ARSIVLENMIS

Arşiv durumu asansörün teknik güvenlik veya uygunluk durumundan bağımsız olmalıdır.

Bir asansörün arşivlenmesi, asansörün güvensiz veya kullanıma uygun olmadığı anlamına gelmez.

Arşivleme ve geri yükleme işlemlerinde mevcut asansör kimliğini koru.

## 4. Veritabanı geliştirmesi

Mevcut Asansor Entity sınıfını ve Flyway migration dosyalarını incele.

Mevcut migration dosyalarını değiştirme.

Gerekli yeni sıralı Flyway migration dosyasını oluştur.

Mevcut veri modeline uygun şekilde aşağıdaki bilgilerin saklanmasını sağla:

- Arşiv durumu.
- Arşivlenme tarihi.
- Arşivleyen kullanıcı.
- Arşivleme nedeni.
- Arşivleme açıklaması.
- Arşivleme öncesindeki kayıt durumu.
- Kalıcı silme için en erken uygunluk tarihi.

Mevcut kayıtların durumunu bozma.

Gerekli constraint, Foreign Key ve indeksleri oluştur.

Arşivleme tarihlerini backend üzerinden oluştur.

Arşivleme işlemi sırasında asansörün mevcut fotoğraflarını, belgelerini veya işlem geçmişini silme.

## 5. Arşiv saklama politikası

Varsayılan arşiv saklama süresi 365 gün olsun.

Bu süre backend yapılandırması üzerinden değiştirilebilir olmalıdır.

Önerilen yapılandırma:

liftsafe.asansor.arsiv.saklama-suresi-gun=365

Geçersiz veya negatif saklama süresi değerlerini engelle.

Arşivleme sırasında ilgili kayıt için kalıcı silmeye uygunluk tarihini hesapla ve sakla.

Sonradan yapılandırmanın değiştirilmesi mevcut arşiv kayıtlarının silme tarihini kendiliğinden öne çekmemelidir.

Saklama süresi dolduğunda:

- Asansör otomatik olarak silinmemelidir.
- Arşiv ekranında silme değerlendirmesine uygun olduğu gösterilmelidir.
- Şirket yöneticisi asansörü arşivde tutabilmelidir.
- Kalıcı silme işlemi ayrıca yetkilendirme ve veri saklama kontrollerine tabi olmalıdır.

365 günlük süre uygulama politikasıdır. Yasal saklama yükümlülüklerinin yerine geçtiğini varsayma.

## 6. Asansör arşivleme işlemi

Asansör Yönetimi tablosundaki işlem menüsüne Arşive Al seçeneği ekle.

Asansör Detay ekranında da uygun bir Arşive Al işlemi bulunmalıdır.

İşlem öncesinde kullanıcıya onay penceresi göster.

Arşivleme nedenleri:

- Bakım sözleşmesi sona erdi.
- Bakım hizmeti başka firmaya geçti.
- Müşteri hizmeti geçici olarak durdurdu.
- Asansör hizmet dışı bırakıldı.
- Diğer.

Arşivleme nedeni zorunlu olmalıdır.

Diğer seçeneği seçildiğinde açıklama zorunlu olmalıdır.

Arşivleme onay penceresinde aşağıdaki bilgileri göster:

- Asansör kodu.
- Asansör adı.
- Bina adı.
- Arşivleme nedeni.
- Açıklama.
- Arşiv saklama süresi.
- Geçmiş kayıtların korunacağı bilgisi.

Arşivleme işlemi başarıyla tamamlandığında:

- Asansör aktif operasyon listesinden çıkarılmalıdır.
- Aktif asansör istatistiklerinden çıkarılmalıdır.
- Arşivlenmiş asansör istatistiklerine dahil edilmelidir.
- Geçmiş verileri korunmalıdır.
- İşlem geçmişine arşivleme kaydı eklenmelidir.

Zaten arşivlenmiş bir asansörün tekrar arşivlenmesini engelle.

Mevcut sistemde açık iş emirleri veya devam eden görevler bulunuyorsa bunları kontrol et.

Devam eden işlerin sessizce kaybolmasına veya tamamlanmış olarak işaretlenmesine izin verme.

Henüz geliştirilmemiş bakım ve görev modülleri için sahte tablolar veya servisler oluşturma.

Bu modüller geliştirildiğinde arşivleme kontrollerine dahil edilmesi gerektiğini dokümante et.

## 7. Arşivlenmiş asansörler ekranı

Mevcut Asansör Yönetimi ekranına Arşivlenmiş Asansörler sekmesi veya uygun bir arşiv erişim butonu ekle.

Önerilen sayfa adresi:

/asansorler/arsiv

Yeni bir ana menü modülü oluşturmak yerine mevcut Asansör Yönetimi modülü içerisinde konumlandır.

Mevcut Stitch tasarım dilini koru.

Arşiv ekranında aşağıdaki istatistikleri göster:

- Toplam arşivlenmiş asansör.
- Saklama süresi devam eden asansör.
- Saklama süresi dolmuş asansör.

Arşiv tablosunda:

- Asansör kodu.
- Asansör adı.
- Bina ve konum.
- Marka ve model.
- Arşivlenme tarihi.
- Arşivleme nedeni.
- Arşivleyen kullanıcı.
- Saklama süresinin durumu.
- Kalıcı silmeye uygunluk tarihi.
- İşlemler.

alanları bulunmalıdır.

Arama, filtreleme, sıralama ve sayfalama işlemlerini mevcut backend mimarisine uygun gerçekleştir.

Arşivleme tarihi, arşivleme nedeni ve saklama süresi durumuna göre filtreleme yapılabilmelidir.

İşlem seçenekleri:

- Detayları Görüntüle.
- Arşivden Geri Yükle.
- Kalıcı Olarak Sil.

Kalıcı silme koşulları sağlanmadığında silme butonu pasif olmalı ve nedeni açıklanmalıdır.

Frontend üzerindeki pasif buton tek başına güvenlik kontrolü olarak kabul edilmemelidir.

## 8. Arşivlenmiş asansör detay ekranı

Mevcut Asansör Detay ekranını tekrar kullan.

Arşivlenmiş asansörlerde üst bölümde belirgin bir Arşivlenmiş Asansör uyarısı göster.

Uyarıda:

- Arşivlenme tarihi.
- Arşivleme nedeni.
- Arşivleyen kullanıcı.
- Saklama süresi durumu.

bilgileri bulunmalıdır.

Arşivlenmiş asansörün mevcut fotoğrafları, teknik belgeleri ve işlem geçmişi görüntülenebilmelidir.

Arşivlenmiş asansörlerde normal düzenleme ve operasyonel işlemleri engelle.

Bu kısıtlamayı hem frontend hem backend tarafında uygula.

Arşivlenmiş asansörlerin geçmiş bilgileri salt okunur olarak erişilebilir olmalıdır.

## 9. Arşivden geri yükleme

Şirket yöneticisi arşivlenmiş bir asansörü istediği zaman geri yükleyebilmelidir.

Saklama süresinin dolmuş olması geri yükleme işlemine engel olmamalıdır.

Geri yükleme öncesinde kullanıcı onayı al.

Geri yükleme sırasında:

- Mevcut asansör kimliğini koru.
- Yeni asansör kaydı oluşturma.
- Şirket kimliğini değiştirme.
- Asansör kodunu koru.
- Fotoğrafları ve teknik belgeleri koru.
- Geçmiş bakım ve denetim kayıtlarını koru.
- İşlem geçmişini koru.
- Arşivleme öncesindeki kayıt durumunu geri getir.

Asansörün önceki durumu aktif ise tekrar aktif operasyon listesine dahil et.

Önceki durumu pasif ise pasif durumunu koru.

Mevcut asansör kodu benzersizliği kurallarını arşivlenmiş kayıtlar için de koru.

Arşivlenmiş asansörün kodunun aynı şirkette yeni bir kayıt için kullanılmasına izin verme.

Geri yükleme işlemini işlem geçmişine kaydet.

Geçmiş bakım ve güvenlik denetimi tarihlerini otomatik değiştirme.

Asansörün güncel güvenlik durumunun tekrar değerlendirilmesi gerektiğini kullanıcıya bildir.

Geri yükleme işlemi otomatik olarak yeni güvenlik veya uygunluk onayı oluşturmamalıdır.

## 10. Kalıcı silme işlemi

Kalıcı silme işlemi yalnızca arşivlenmiş asansörlerde kullanılabilmelidir.

Aktif veya pasif asansörlerin doğrudan kalıcı olarak silinmesine izin verme.

Kalıcı silme için aşağıdaki koşulları backend tarafında doğrula:

- Kullanıcı yetkili şirket yöneticisi olmalıdır.
- Asansör ilgili şirkete ait olmalıdır.
- Asansör arşivlenmiş olmalıdır.
- Minimum arşiv saklama süresi dolmuş olmalıdır.
- Yasal veya sözleşmesel saklama yükümlülüğü bulunmamalıdır.
- Silinmesi engellenen ilişkili kayıtlar bulunmamalıdır.
- Kullanıcı kalıcı silme işlemini açıkça onaylamalıdır.

Mevcut veri modelinde saklama yükümlülüklerini güvenilir biçimde doğrulayacak mekanizma bulunmuyorsa kalıcı silme işlemini güvenli varsayılan olarak engelle ve eksikliği raporla.

Kalıcı silme öncesinde kullanıcıya geri alınamaz işlem uyarısı göster.

Kullanıcıdan ilgili asansör kodunu doğrulama amacıyla tekrar yazmasını iste.

Silme nedeninin girilmesini zorunlu tut.

Mevcut Foreign Key ilişkilerini incele.

İlişkili kayıtları kontrolsüz CASCADE DELETE ile silme.

Veri bütünlüğünü ve saklanması gereken kayıtları koru.

Silme işlemini transaction içerisinde gerçekleştir.

Herhangi bir hata oluştuğunda kısmi silme meydana gelmemelidir.

Kalıcı silme işlemine ait gerekli denetim kaydı asansör silindikten sonra da korunabilmelidir.

Mevcut asansör işlem geçmişi tablosu bu ihtiyacı karşılamıyorsa bağımsız ve minimum veri içeren denetim kaydı mekanizması tasarla.

Denetim kaydında hassas veya gereksiz kişisel veri saklama.

## 11. Backend API geliştirmesi

Mevcut AsansorController ve AsansorServisi sınıflarını incele.

Mevcut API sözleşmesine uygun şekilde aşağıdaki işlemleri destekle:

- Asansör arşivleme.
- Arşivlenmiş asansörleri listeleme.
- Arşivlenmiş asansör detaylarını görüntüleme.
- Arşivden geri yükleme.
- Kalıcı silmeye uygunluk kontrolü.
- Kontrollü kalıcı silme.

Önerilen endpointler:

PATCH /api/asansorler/{id}/arsivle

GET /api/asansorler/arsiv

PATCH /api/asansorler/{id}/geri-yukle

GET /api/asansorler/{id}/silme-uygunlugu

DELETE /api/asansorler/{id}

Mevcut route ve API yapısıyla çakışma oluşturma.

Silme nedeni ve doğrulama bilgilerinin güvenli aktarımı için mevcut API standartlarına uygun istek sözleşmesini belirle.

Gerekli DTO, Repository ve Service sınıflarını oluştur veya mevcut sınıfları genişlet.

Constructor injection kullan.

Lombok kullanma.

Entity nesnelerini doğrudan API yanıtı olarak döndürme.

Mevcut exception yönetimini koru.

## 12. Şirket izolasyonu ve güvenlik

Bütün arşivleme, geri yükleme, listeleme ve silme işlemlerinde mevcut şirket izolasyonunu uygula.

Şirket kimliğini frontend tarafından gönderilen veriden güvenilir kabul etme.

Şirket kapsamını kimliği doğrulanmış kullanıcı üzerinden belirle.

Başka şirkete ait arşivlenmiş asansörlere erişimi engelle.

Başka şirkete ait asansörlerin arşivlenmesini, geri yüklenmesini veya silinmesini engelle.

SIRKET_ADMIN yetkilendirmesini mevcut güvenlik mimarisiyle uyumlu şekilde uygula.

Arşivlenmiş asansörlerin doğrudan API üzerinden düzenlenmesini engelle.

Eşzamanlı arşivleme, geri yükleme ve silme işlemlerinde veri tutarlılığını koru.

Mevcut optimistic locking mekanizması varsa tekrar kullan.

## 13. Dashboard entegrasyonu

Mevcut Dashboard ve Asansör Yönetimi istatistiklerini incele.

Arşivlenmiş asansörleri aktif operasyonel istatistiklerden çıkar.

Toplam asansör sayısı ile aktif asansör sayısının anlamını açık şekilde ayır.

Arşivlenmiş asansörleri mevcut bakım gecikmesi ve yaklaşan bakım istatistiklerine dahil etme.

Arşivden geri yüklenen asansörleri mevcut durumlarına göre ilgili istatistiklere yeniden dahil et.

Sahte istatistik oluşturma.

## 14. Frontend kod standartları

Mevcut React katmanlı mimarisini koru.

Önerilen bileşenler:

- ArsivlenmisAsansorlerSayfasi.jsx
- AsansorArsivlemeModal.jsx
- AsansorGeriYuklemeModal.jsx
- AsansorKaliciSilmeModal.jsx
- AsansorArsivDurumuRozeti.jsx
- AsansorArsivIstatistikleri.jsx

Mevcut AsansorServisi.js dosyasını genişlet.

Gereksiz kod tekrarından kaçın.

Mevcut tablo, filtreleme, sayfalama ve modal bileşenlerini mümkün olduğunca tekrar kullan.

Selenium testlerinde kullanılabilecek anlamlı data-testid değerleri ekle.

Önemli iş mantıklarına kısa Türkçe yorumlar ekle.

## 15. Doğrulama

Mevcut 113 Unit Testi koru.

Bu PDD kapsamında öncelikle frontend, backend ve veritabanı geliştirmelerini gerçekleştir.

Yeni kapsamlı Unit Test geliştirmesi ayrı bir PDD aşamasında yapılacaktır.

Mevcut testleri çalıştırarak regresyon kontrolü gerçekleştir.

Backend ve frontend build işlemlerini doğrula.

Mümkün olan manuel kontroller:

- Aktif asansörün arşive alınması.
- Arşivlenmiş asansörün aktif listeden çıkarılması.
- Geçmiş fotoğraf ve belgelerin korunması.
- Arşiv ekranında görüntülenmesi.
- Arşivden geri yüklenmesi.
- Aynı asansör kimliğinin korunması.
- Saklama süresi dolmadan silmenin engellenmesi.
- Başka şirkete ait asansör üzerinde işlem yapılamaması.
- Arşivlenmiş asansörün düzenlenmesinin engellenmesi.
- Kalıcı silme ön koşullarının doğrulanması.

Kalıcı silme doğrulamasında gerçek kullanıcı kayıtlarını silme.

Gerekirse izole ve yapay test kayıtları kullan.

Gerçekleştirilmeyen kontrolleri başarılı olarak raporlama.

## 16. PDD dokümantasyonu

Geliştirme tamamlandığında aşağıdaki raporu oluştur:

docs/reports/027-asansor-arsivleme-geri-yukleme-ve-silme-raporu.md

Raporda:

- Geliştirme amacı.
- Oluşturulan dosyalar.
- Değiştirilen dosyalar.
- Yeni migration bilgileri.
- Yeni API endpointleri.
- Uygulanan iş kuralları.
- Şirket izolasyonu kontrolleri.
- Gerçek test sonuçları.
- Gerçek build sonuçları.
- Manuel doğrulamalar.
- Bilinen eksiklikler.
- Sonraki test geliştirme ihtiyaçları.

bulunmalıdır.

Mevcut dokümantasyonun ilgili bölümlerini güncelle:

- docs/prompts/README.md
- docs/requirements/
- docs/database/
- docs/modules/asansor-yonetimi/
- docs/testing/
- docs/reports/

Yeni gereksinimleri benzersiz gereksinim numaralarıyla tanımla.

Mevcut gereksinim numaralarını değiştirme.

ER diyagramını, veri sözlüğünü ve migration geçmişini güncelle.

Gereksinim izlenebilirlik matrisine PDD-027 bağlantılarını ekle.

Henüz yazılmamış Unit Testleri tamamlanmış gösterme.

Önceki PDD kayıtlarının içeriğini değiştirme.

## 17. Zorunlu çalışma kuralları

AGENTS.md içerisindeki bütün mevcut kurallara uy.

Backend portu: 8085

Frontend portu: 5175

Portları değiştirme.

Yalnızca kendi başlattığın süreçleri kapat.

Kullanıcıya veya başka projelere ait süreçleri kapatma.

İşlem sonunda kendi başlattığın bütün backend ve frontend süreçlerini kapat.

8085 ve 5175 portlarının durumunu kontrol et.

Git ve GitHub işlemleri kesinlikle yasaktır.

- Git add yapma.
- Git commit yapma.
- Git push yapma.
- Git pull veya fetch yapma.
- GitHub API veya CLI kullanma.
- Branch işlemleri gerçekleştirme.
- Git yapılandırmasını değiştirme.

Bütün değişiklikleri yerel bilgisayarda bırak.

GitHub işlemlerini kullanıcı kendisi gerçekleştirecektir.

Jenkinsfile dosyasını değiştirme.

Bakım Yönetimi ve Arıza Yönetimi gibi diğer modüllerin geliştirmesine başlama.

Minimum token tüketimiyle yalnızca bu görevin kapsamına odaklan.

Geliştirme tamamlandığında kısa ve doğrulanabilir bir sonuç raporu ver ve dur.