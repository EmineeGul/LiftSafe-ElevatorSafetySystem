# Genel sistem mimarisi

React istemcisi Vite ile derlenir. Spring Boot HTTP isteklerini karşılar, JWT ile kimliği doğrular ve JPA ile PostgreSQL’e erişir. Flyway şema sürümlerini yönetir.

```mermaid
flowchart LR
  R["React · 5175"] -->|HTTP / JSON / multipart| B["Spring Boot · 8085"]
  B -->|JPA / JDBC| P[(PostgreSQL)]
  B -->|Flyway| P
  B -->|JSON veya dosya| R
```

GitHub kaynak deposu olarak bildirilmiştir. Jenkins SCM kaynağından derleme yapar. Maven, JUnit 5 testlerini çalıştırır. Mockito bağımlılıkları taklit eder. [Pipeline](../devops/02-pipeline-mimarisi.md) · PDD-001, 002, 007, 010, 017.
