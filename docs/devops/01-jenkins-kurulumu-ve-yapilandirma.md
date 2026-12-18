# Jenkins ortamı ve yapılandırması

PDD-010, 017, 026 · Kullanıcının bildirdiği geçmiş Windows yapılandırması. Jenkins ve GitHub bağlantısıyla doğrulanmadı.

| Ayar | Bildirilen değer |
|---|---|
| Jenkins | `http://localhost:8080/` |
| Job | LiftSafe-CI-CD |
| Depo | `https://github.com/EmineeGul/LiftSafe-ElevatorSafetySystem` |
| Dal | main |
| Script Path | Jenkinsfile |
| Araçlar | JDK17, Maven3 |
| SCM polling | `H/2 * * * *` |
| Backend / frontend | 8085 / 5175 |
