# PDD-067-J2 · BLOCKED

29.12.2026 · [Prompt](../prompts/067-J2-ai-agent.md) · [#58](067-J-ai-agent.md) · [İzlenebilirlik](../testing/04-gereksinim-test-izlenebilirligi.md#pdd-067-j2)

Jenkins LocalSystem olarak çalışıyor. Son build #58. Salt okunur ön kontrolde şu sonuçlar alındı.

| Kontrol | Bulgular |
|---|---|
| Python | SYSTEM için pgAdmin 4 Python 3.13 dizini, python.exe, DLL, standart kütüphane, SQLite ve SSL modüllerinde FullControl var. Hizmet hesabıyla çalıştırma yapılmadı. |
| venv | Jenkins workspace içinde ai-agent/.venv yok. #58 sürümü venv oluşturmayı bekliyor. Yerel [başlatıcı](../../ai-agent/ci-python.ps1) Jenkins için venv gerektirmiyor. |
| Jenkinsfile | Yerel Groovy ve iki PowerShell betiği ayrıştırıldı. Workspace hâlâ eski Jenkinsfile sürümünde, ci-python.ps1 bulunmuyor. |
| Credential | Genel depoda groq-api-key kimliği bulunamadı. Secret Text tanımı gerekli. |
| SQLite | LIFTSAFE_AGENT_DB ayarı saptanmadı. LocalSystem varsayılan systemprofile/AppData/Local üst dizininin ACL okuması reddedildi. Yazma izni belirsiz. Alternatif olarak Jenkins ana dizini SYSTEM için kalıtımlı FullControl sağlıyor. Workspace dışında ayrı bir alt dizin açıkça yapılandırılabilir. |
| XML | #58 workspace içinde eski Pdd044MigrationTest XML’i ve yeni test XML’leri yok. Yerel Jenkinsfile başlangıçta backend/target dizinini temizliyor. |

Hizmet yapılandırması değiştirilmedi. Yeni build, test, Groq çağrısı veya SQLite yazması yapılmadı.
