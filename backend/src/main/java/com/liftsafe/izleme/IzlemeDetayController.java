package com.liftsafe.izleme;

import io.micrometer.core.instrument.MeterRegistry;
import jakarta.annotation.PreDestroy;
import org.flywaydb.core.Flyway;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import javax.sql.DataSource;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Supplier;

@RestController
@RequestMapping("/api/super-admin/sistem-izleme")
public class IzlemeDetayController {
    @org.springframework.beans.factory.annotation.Value("${liftsafe.izleme.external:true}")
    private boolean external;
    private final ExecutorService workers = Executors.newFixedThreadPool(4);
    private final JdbcTemplate jdbc;
    private final ObjectProvider<Flyway> flyway;
    private final MeterRegistry meters;
    private final Map<String,Slot> cache = new HashMap<>();
    private record Slot(long expires, CompletableFuture<Object> value) {}

    public IzlemeDetayController(DataSource ds, ObjectProvider<Flyway> flyway, MeterRegistry meters) {
        jdbc = new JdbcTemplate(ds);
        jdbc.setQueryTimeout(2);
        this.flyway = flyway;
        this.meters = meters;
    }

    @PreDestroy void close() { workers.shutdownNow(); }

    private synchronized CompletableFuture<Object> cached(String key, int seconds, Supplier<Object> task) {
        long now = System.nanoTime();
        var old = cache.get(key);
        if (old != null && (old.expires > now || !old.value.isDone())) return old.value;
        var value = CompletableFuture.supplyAsync(task, workers).exceptionally(e -> null);
        cache.put(key, new Slot(now + TimeUnit.SECONDS.toNanos(seconds), value));
        return value;
    }

    @org.springframework.beans.factory.annotation.Autowired private OperasyonController operasyon;
    @org.springframework.beans.factory.annotation.Autowired private TeknikKayitlar records;
    @org.springframework.beans.factory.annotation.Autowired private ObjectProvider<org.springframework.boot.actuate.health.HealthEndpoint> health;

    private synchronized CompletableFuture<Object> sonKontrol(String key) {
        var slot=cache.get(key);
        return slot==null || slot.expires<System.nanoTime() ? null : slot.value;
    }

    @GetMapping("/baglantilar")
    public ResponseEntity<?> connections(@RequestParam(defaultValue="false") boolean kontrol) {
        var result=new HashMap<String,Object>();
        result.put("yedek",operasyon.backups(0).stream().findFirst().orElse(null));
        result.put("log",records.attached());
        result.put("Actuator",health.getIfAvailable()!=null ? "Etkin" : "Algılanmadı");
        try { result.put("PostgreSQL",Boolean.TRUE.equals(jdbc.queryForObject("select version() like 'PostgreSQL%'",Boolean.class)) ? "Bağlı" : "Doğrulanamadı"); }
        catch (RuntimeException e) { result.put("PostgreSQL","Erişilemiyor"); }
        var quality=cached("kalite",60,KaliteRaporu::local).copy().completeOnTimeout(null,3,TimeUnit.SECONDS).join();
        result.put("JaCoCo",quality instanceof Map<?,?> q && q.get("coverage") instanceof Map<?,?> c && !c.isEmpty()
            ? "Rapor okundu" : "Rapor bulunamadı");
        for (String name:List.of("Jenkins","GitHub")) {
            boolean github=name.equals("GitHub");
            String env=System.getenv(github?"LIFTSAFE_GITHUB_REPO":"LIFTSAFE_JENKINS_URL");
            var job=external && env!=null && !env.isBlank()
                ? !kontrol ? sonKontrol(github?"github":"ci")
                  : cached(github?"github":"ci",90,github?CiVerileri::github:CiVerileri::jenkins) : null;
            Object value=job==null ? null : job.copy().completeOnTimeout(null,3,TimeUnit.SECONDS).join();
            boolean valid=github ? value instanceof Map<?,?> m && m.containsKey("repo") : value!=null;
            result.put(name,!external?"Pasif":env==null || env.isBlank()?"Yapılandırılmadı":job==null?"Kontrol edilmedi":!job.isDone()?"Bekleniyor":
                valid?"Son kontrol başarılı":"Doğrulanamadı");
        }
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(result);
    }

    @GetMapping("/detay")
    public ResponseEntity<Map<String,Object>> detail() {
        var jobs = Map.of("db",cached("db",30,this::database),
            "flyway",cached("flyway",300,this::migrations),
            "kalite",cached("kalite",60,KaliteRaporu::local),
            "ci",cached("ci",90,() -> external ? CiVerileri.jenkins() : null),
            "github",cached("github",90,() -> external ? CiVerileri.github() : null));
        try {
            CompletableFuture.allOf(jobs.values().toArray(CompletableFuture[]::new)).get(9,TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException | TimeoutException ignored) { }
        var result = new HashMap<String,Object>();
        jobs.forEach((key,job) -> result.put(key,job.getNow(null)));
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(result);
    }

    private Object database() {
        var data = new HashMap<String,Object>();
        var timeout = meters.find("hikaricp.connections.timeout").counter();
        var acquire = meters.find("hikaricp.connections.acquire").timer();
        if (timeout != null) data.put("timeouts",timeout.count());
        if (acquire != null && acquire.count() > 0) data.put("wait",acquire.mean(TimeUnit.MILLISECONDS));
        try {
            long start = System.nanoTime();
            data.putAll(jdbc.queryForMap("""
                select pg_database_size(current_database()) / 1048576.0 as size,
                       current_setting('max_connections')::int as capacity,
                       (select count(*) from pg_stat_activity where backend_type='client backend') as clients,
                       (select count(*) from pg_locks where not granted and database=d.datid) as waiting,
                       (select count(*) from pg_stat_activity where datid=d.datid and state='active'
                         and pid<>pg_backend_pid() and query_start < now()-interval '1 second') as slow
                from pg_stat_database d where datname=current_database()
                """));
            data.put("probe",(System.nanoTime()-start)/1e6);
        } catch (RuntimeException unavailable) { return data; }
        try {
            var avg = jdbc.queryForObject("""
                select sum(total_exec_time)/nullif(sum(calls),0) from pg_stat_statements
                where dbid=(select oid from pg_database where datname=current_database())
                """, Double.class);
            if (avg != null) data.put("avg",avg);
        } catch (RuntimeException unavailable) { /* Optional pg_stat_statements. */ }
        return data;
    }

    record Migration(String version,String state,Date date,Integer duration) {}
    private Object migrations() {
        var engine = flyway.getIfAvailable();
        if (engine == null) return null;
        var info = engine.info();
        var data = new HashMap<String,Object>();
        if (info.current() != null) data.put("version",String.valueOf(info.current().getVersion()));
        var rows = new ArrayList<Migration>();
        int passed = 0, failed = 0;
        for (var item : info.all()) {
            var state = item.getState();
            if (state.isFailed()) failed++;
            if (state.name().equals("SUCCESS")) passed++;
            rows.add(new Migration(item.getVersion()==null ? "R" : item.getVersion().toString(),
                state.name(),item.getInstalledOn(),item.getExecutionTime()));
        }
        Collections.reverse(rows);
        data.put("rows",rows.stream().limit(100).toList());
        data.put("passed",passed);
        data.put("failed",failed);
        data.put("pending",info.pending().length);
        try { data.put("valid",engine.validateWithResult().validationSuccessful); }
        catch (RuntimeException unavailable) { /* No validation result. */ }
        return data;
    }
}