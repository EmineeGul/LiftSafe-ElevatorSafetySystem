# PDD-092-C · NFR-04

[Özgün prompt](../prompts/092-BC-teslim.md) · [Jenkinsfile](../../Jenkinsfile)

Ön derleme test-compile ile biter. FULL akışında birim testi bulunmazsa Surefire hata verir. Birim, entegrasyon, Selenium ve JaCoCo sonrasında yalnız SUCCESS durumunda JAR oluşturulur. Paketlemedeki -DskipTests önceki testlerin tekrarını önler. AI Agent aynı JAR özetini kullanır. Quality Gate ve SUCCESS denetimi dağıtımdan önce korunur. FAST ve DOCS dağıtım paketi üretmez.

PASS — Jenkinsfile içinde 20 sıralama noktası ve tek package çağrısı statik olarak kontrol edildi. Yerel Maven birim testleri 129/129. NOT TESTED — canlı Jenkins, AI Agent, entegrasyon, Selenium ve deploy. #88 önceki sürüme aittir.
