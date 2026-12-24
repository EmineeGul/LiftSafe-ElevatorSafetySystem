# PDD-042 – Yeni Arıza Kaydı Unit Testleri

Proje: C:\YDG\LiftSafe



AGENTS.md dosyasını oku. Minimum token kullan.



PDD-041 tamamlandı. Mevcut 369/369 Unit Test başarılı.



JUnit 5 ve Mockito kullanarak yeni arıza kaydı modülünün yalnızca mevcut testlerle kapsanmayan önemli iş kurallarını test et.

## Test kapsamı

- Geçerli arıza oluşturma ve başlangıç durumu.
- Şirket izolasyonu ve yetkilendirme.
- Arşivlenmiş asansöre kayıt engeli.
- Zorunlu alanlar ve yüksek/kritik öncelik gerekçesi.
- Geçersiz tarih ve personel çakışması.
- Mükerrer kayıt koruması.
- Dosya türü, boyutu ve belge erişim güvenliği.
- Personel atamasının müdahale başlangıcı sayılmaması.
- Arıza kaydının resmi kullanım uygunluğunu değiştirmemesi.

## Test kalitesi

- Test sayısını artırmayı hedefleme.
- Getter, setter, constructor ve basit enum testleri yazma.
- Mevcut testleri tekrarlama.
- Mock nesnesinin kendi cevabını test etme.
- Anlamsız assertion kullanma.
- Benzer senaryolarda gerektiğinde parametrik test kullan.
- Gerçek SQL, transaction ve eş zamanlılık davranışlarını Mockito ile doğrulanmış gibi gösterme.
- Her test gerçek bir iş kuralını veya hata senaryosunu doğrulasın.

## Doğrulama

Tüm testler yazıldıktan sonra mvn.cmd test komutunu yalnızca bir kez çalıştır.



Surefire üzerinden önceki 369 testin korunduğunu ve yeni testlerin başarılı olduğunu doğrula.

## Sınırlar

Yalnızca ilgili servisleri ve mevcut testleri incele. Gereksiz repo taraması yapma.



Üretim kodunu, frontend'i, migration dosyalarını ve gerçek veritabanını değiştirme. Gerçek üretim hatası bulursan raporla.



Sunucu başlatma. Git, GitHub, Jenkins, JaCoCo ve AI Agent işlemleri yapma.

## PDD arşivi

Prompt:\
docs/prompts/042-yeni-ariza-kaydi-unit-testleri.md



Rapor:\
docs/reports/042-yeni-ariza-kaydi-unit-testleri-raporu.md



Test envanterini, test sonuçlarını, izlenebilirlik matrisini ve ilgili indeksleri güncelle.



Bütün testler başarılıysa PDD-042'yi kapat.



Eklenen test metodu sayısını, toplam test yürütme sayısını ve sonuçları kısa şekilde raporla.



PDD-043'e geçme.
