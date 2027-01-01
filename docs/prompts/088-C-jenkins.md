PDD-088-C: Jenkins süresini minimuma indir.

- \#81 aşama sürelerini incele.
- 50 Selenium testini kritik, tamamlayıcı ve mükerrer kapsam açısından sınıflandır.
- FAST ve FULL CI modları oluştur.
- FAST modunda 15–20 kritik Selenium testi, tüm unit/integration/Python testleri ve değişiklik odaklı AI analizi çalışsın.
- FULL modunda mevcut 738 test, AI Agent, mutasyon ve deploy korunsun.
- Selenium için iki izole paralel grup uygula; ayrı DB, port, Chrome profili ve JaCoCo çıktısı kullan.
- Gerçekten mükerrer test varsa silmeden önce kanıtla ve onay iste.
- FAST modunda deploy yapılmasın; FULL Quality Gate eşikleri gevşetilmesin.
- GitHub push varsayılan FULL davranışını şimdilik koru; FAST manuel seçilebilsin.
- Dokümantasyon değişikliklerinde gereksiz tam pipeline çalışmasını önle; değişiklik sınıflandırmasını güvenli doğrula.
- Önce/sonra hedefli süre ölçümü yap.
- PDD raporu, README ve izlenebilirliği güncelle.

Hedef FAST 3–4 dakika, FULL 5–6 dakika. Mevcut verileri ve aktif dağıtımı koru. Tam Jenkins build, Groq, gerçek deploy, commit ve push yapma. Minimum token kullan.
