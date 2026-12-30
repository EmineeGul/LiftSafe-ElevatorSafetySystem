PDD-075-F2: F1 raporundaki BLOCKED durumlarını gider.

- Jenkins LocalSystem için doğru Docker Engine bağlamını yapılandır ve doğrula.
- Gerekli resmi Nginx imajını indir, SYSTEM erişimini doğrula.
- liftsafe-deploy-config credential için güvenli yapılandırmayı hazırla. Manuel Jenkins işlemi gerekiyorsa adım adım bildir.
- Jenkinsfile canlı doğrulamasındaki HTTP 403 nedenini araştır. Güvenlik ve CSRF kontrollerini kapatma.
- Jenkins #66 referans raporu mevcutken NO_BASELINE oluşmasının kök nedenini belirle.
- Geçerli JaCoCo referansı varsa bağla; yoksa ilk güvenilir baseline oluşturma prosedürünü hazırla. Sahte kapsam üretme, eşikleri gevşetme.
- Tüm dağıtım ön koşullarını yeniden doğrula.
- PDD, README, rapor, indeks ve izlenebilirliği güncelle.

Docker açık kalsın. Kalıcı yetki değişikliği için onay iste. Git, Jenkins build, Groq, gerçek deploy ve geliştirme DB işlemi yapma. Minimum token kullan.
