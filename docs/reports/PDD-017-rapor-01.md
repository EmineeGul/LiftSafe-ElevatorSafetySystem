# PDD-017 – Jenkins Otomatik Unit Test Entegrasyonu

Geriye dönük teknik kayıt · [Prompt](../prompts/017-jenkins-otomatik-unit-test-entegrasyonu.md)

**Amaç** — LiftSafe projesinin mevcut Jenkins CI/CD pipeline yapısına otomatik backend Unit Test aşaması ekle.

**Mevcut kanıt** — Maven test aşaması paketleme öncesinde, JUnit yayını always bloğunda.

**Kaynaklar** — [Jenkinsfile](../../Jenkinsfile)

**Doğrulama** — Kaynak incelemesiyle sınırlı. Jenkins üzerinde 113 başarılı test doğrulanmadı.
