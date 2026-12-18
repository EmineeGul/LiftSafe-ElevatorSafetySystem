# Pipeline mimarisi

[Jenkinsfile](../../Jenkinsfile) varsayılan checkout işlemini kapatır. Aşamalar sırasıyla ilerler.

```mermaid
flowchart TD
  S0["Kaynak kodu al"] --> S1["Araç sürümlerini denetle"] --> S2["Backend Unit Test"] --> S3["Backend paketini oluştur"] --> S4["Frontend bağımlılıklarını yükle"] --> S5["Frontend üretim derlemesini oluştur"]
  S2 -->|Maven hatası| F["Sonraki aşamalar atlanır"]
```

| Aşama | İşlem |
|---|---|
| Kaynak kodu al | SCM kaynağını çalışma dizinine alır. |
| Araç sürümlerini denetle | Java 17 şartını denetler. Maven, Git, Node.js ve npm sürümlerini gösterir. |
| Backend Unit Test | backend içinde mvn -B test çalışır. |
| Backend paketini oluştur | mvn -B -DskipTests clean package ile tekrar test etmeden paketler. |
| Frontend bağımlılıklarını yükle | package-lock.json kontrolünden sonra npm ci --include=dev çalışır. |
| Frontend üretim derlemesini oluştur | npm run build üretim çıktısı oluşturur. |

Başarıda paket ve frontend çıktısı bildirilir. Başarısızlıkta konsoldaki hatalı aşamaya yönlendirilir. Otomatik dağıtım yoktur.
