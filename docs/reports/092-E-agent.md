# PDD-092-E · AI Agent doğrulaması

**PASS · Yerel doğrulama** — Jenkinsfile ile aynı test-compile ve JaCoCo/Surefire komutları, yöntem filtresi olmadan 130/130 testi geçirdi. TEST-com.liftsafe.dto.UygunlukKarariTest.xml bir başarılı test içeriyor. UygunlukKarari kapsamı 8/9 satıra ve 13/16 dala çıktı. test_review ve test_analysis 10/10 geçti. Canlı pipeline çalıştırılmadı. Sonraki çalıştırmanın yeni testi görmesi için kaynak dosyanın o çalışma alanında bulunması gerekir.

[Özgün prompt](../prompts/092-DE-selenium-agent.md) · [Onaylanan test](../../backend/src/test/java/com/liftsafe/dto/UygunlukKarariTest.java)

129 birim testiyle yeniden üretilen JaCoCo raporunda UygunlukKarari için 7/9 satır ve 12/16 dal çalıştı. 12. satırdaki olumsuz denetim kolu çalışmamıştı. Temiz bakıma rağmen UYGUN_DEGIL sonucunun UYGUNSUZ kaldığı senaryo seçildi. Mevcut bakım maddesi testi farklı bir işlemi doğruluyor.

Agent'ın Groq sağlayıcısı tek başarılı yanıtta 383 token bildirdi. Sandbox bağlantı denemesi sonuç vermedi. Model çıktısı yalnızca beklenen nesne oluşturma ve assertEquals ifadeleriyle karşılaştırıldı. İki metin sabitine eksik tırnaklar eklendi. Yerel sınıf şablonunda derlendi. Doğru beklenti geçti, ters beklenti AssertionFailedError verdi. Kullanıcı onayından sonra kalıcı kaynak eklendi. ReviewTest korundu.

**no_unique_target** — proposals.py dört sabit şablonu puanlıyor. Eşdeğer kaynak, hedef filtresi ve aynı işte daha önce kabul edilen parmak izleri adayları eliyor. FR-10 şablonlar arasında yok. Yerel verilerle geçmiş filtresinden önce üç aday çıktı. Rol testi zaten mevcut. #88'in özel geçmişi incelenmediği için hangi elemenin son adayı çıkardığı doğrulanmadı. Bu çalışma hedefli Groq çağrısı kullandı. Otomatik şablon kataloğu değiştirilmedi.
