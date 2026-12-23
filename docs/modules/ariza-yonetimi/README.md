# Arıza Yönetimi · PDD-039

Şirket yöneticisi #/arizalar ekranında kendi şirketinin kayıtlarını inceler. JWT oturumundaki şirket kimliği tüm sorguları sınırlar. V10 arizalar ve ariza_islem_gecmisi tablolarını kullanır.

| GET /api/arizalar altında | Davranış |
|---|---|
| Ana liste | Arama, asansör, tür, öncelik, durum, personel, kaynak ve bildirim tarihleri. Sayfa boyutu 10, 25 veya 50. |
| /filtre-secenekleri | Şirkette kaydı bulunan asansörler, personel ve kaynaklar |
| /istatistikler | Altı sayaç, ortalama süreler ve eksik politikalar |
| /aylik ve /tur-dagilimi | İstanbul saatinde 3, 6, 12 ay ve şirketin tür dağılımı |
| /disa-aktar | bicim=xlsx, csv veya pdf. Filtrelenmiş tüm satırlar seçili sırada. PDF için Türkçe destekli TTF gerekir. |

Kritik panel acik=true ve kritik=true koşullarını kullanır. Atama süreyi başlatmaz. Resmî kullanım uygunluğu ayrı değerlendirilir. Hedef süre ve tekrar politikaları tanımsızdır. Göstergeler “Tanımlanmadı” olarak görünür. Bu filtreler ile oluşturma, detay, düzenleme ve müdahale işlemleri pasiftir.

[Genel rapor](../../reports/039-ariza-yonetimi-modulu-raporu.md)
