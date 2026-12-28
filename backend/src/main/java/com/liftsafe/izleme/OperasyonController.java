package com.liftsafe.izleme;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import javax.sql.DataSource;
import java.nio.file.*;
import java.sql.Timestamp;
import java.util.*;
import static com.liftsafe.izleme.TeknikKayitlar.Event;

@RestController
@RequestMapping("/api/super-admin/sistem-izleme")
public class OperasyonController {
    private final SistemOlcumleri source;
    private final TeknikKayitlar records;
    private final JdbcTemplate db;
    private final Map<String,Double> limits = new TreeMap<>();
    @org.springframework.beans.factory.annotation.Autowired
    private com.liftsafe.service.PlatformAyarServisi ayarlar;
    private com.liftsafe.service.IslemPolitikasi politika() {
        return ayarlar==null ? com.liftsafe.service.IslemPolitikasi.TEMEL : ayarlar.politika().ek();
    }
    private final String backup;
    private long storageTime;
    private Map<Long,Long> storage;

    @org.springframework.beans.factory.annotation.Autowired
    public OperasyonController(SistemOlcumleri source,TeknikKayitlar records,DataSource ds) {
        this(source,records,ds,System.getenv());
    }

    OperasyonController(SistemOlcumleri source,TeknikKayitlar records,DataSource ds,Map<String,String> settings) {
        backup=settings.get("LIFTSAFE_BACKUP_STATUS_FILE");
        this.source=source;
        this.records=records;
        db=new JdbcTemplate(ds);
        db.setQueryTimeout(3);
        for (String metric : List.of("cpu","ram","disk","5xx")) {
            String value=settings.get("LIFTSAFE_ALERT_"+metric.toUpperCase(Locale.ROOT));
            if (value==null) continue;
            try {
                double n=Double.parseDouble(value);
                if (n>0 && n<=100) limits.put(metric,n);
            } catch (NumberFormatException ignored) { }
        }
    }

    private boolean configured(String key) {
        String value=System.getenv(key);
        return value!=null && !value.isBlank();
    }
    private long since(int minutes) {
        if (!Set.of(15,60,1440,10080).contains(minutes)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        return System.currentTimeMillis()-minutes*60000L;
    }
    private record Group(String level,String service,String kind) {}
    @GetMapping("/loglar")
    public ResponseEntity<?> logs(@RequestParam(defaultValue="60") int dakika,
            @RequestParam(defaultValue="") String seviye,@RequestParam(defaultValue="") String servis,
            @RequestParam(defaultValue="true") boolean grupla,@RequestParam(defaultValue="0") int sayfa) {
        var p=politika();
        var all=records.events(false,Math.max(since(dakika),System.currentTimeMillis()-86400000L*p.logGun())).stream()
            .map(e -> p.gizle() ? new Event(e.time(),e.level(),e.service(),"Maskeli",e.count()) : e).toList();
        var filtered=all.stream().filter(e -> (seviye.isEmpty() || e.level().equals(seviye))
            && (servis.isEmpty() || e.service().equals(servis))).toList();
        if (grupla) {
            Map<Group,Event> groups=new LinkedHashMap<>();
            for (var e : filtered) groups.merge(new Group(e.level(),e.service(),e.kind()),e,
                (a,b) -> new Event(Math.max(a.time(),b.time()),a.level(),a.service(),a.kind(),a.count()+b.count()));
            filtered=List.copyOf(groups.values());
        }
        int page=Math.max(0,Math.min(sayfa,(filtered.size()-1)/10));
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(Map.of(
            "rows",filtered.stream().skip(page*10L).limit(10).toList(),"total",filtered.size(),"page",page,
            "services",all.stream().map(Event::service).distinct().sorted().toList()));
    }

    private synchronized Map<Long,Long> stored() {
        long now=System.currentTimeMillis();
        if (now-storageTime<120000) return storage;
        storageTime=now;
        Map<Long,Long> result=new TreeMap<>();
        try {
            db.query("""
                with files as (
                  select sirket_id,octet_length(icerik) bytes from sirket_kayit_dosyasi
                  union all select sirket_id,octet_length(profil_fotografi) from kullanicilar
                  union all select sirket_id,octet_length(icerik) from teknik_yeterlilik_belgeleri
                  union all select sirket_id,octet_length(icerik) from bakim_belgeleri
                  union all select sirket_id,octet_length(icerik) from bakim_kanitlari
                  union all select sirket_id,octet_length(icerik) from denetim_belgeleri
                  union all select sirket_id,boyut_bayt from ariza_bildirim_dosyalari
                  union all select a.sirket_id,f.boyut from asansor_fotograflari f join asansorler a on a.id=f.asansor_id
                  union all select a.sirket_id,b.boyut from asansor_belgeleri b join asansorler a on a.id=b.asansor_id
                )
                select s.id,coalesce(sum(f.bytes),0) from sirketler s left join files f on s.id=f.sirket_id
                group by s.id order by s.id
                """,rs -> { result.put(rs.getLong(1),rs.getLong(2)); });
            storage=result;
        } catch (RuntimeException unavailable) { storage=null; }
        return storage;
    }

    record Company(String code,Long calls,Double avg,Double errors,Long bytes) {}
    private List<Company> companies(long since) {
        var usage=records.usage(since);
        var bytes=stored();
        var ids=new TreeSet<>(usage.keySet());
        if (bytes!=null) ids.addAll(bytes.keySet());
        return ids.stream().map(id -> {
            var u=usage.get(id);
            return new Company("LS-"+id,u==null?null:u.calls(),u==null?null:u.nanos()/1e6/u.calls(),
                u==null?null:100.0*u.errors()/u.calls(),bytes==null?null:bytes.get(id));
        }).toList();
    }

    record Backup(long time,String status,String integrity,String restoreTest,Integer frequencyHours,Integer retentionDays) {}
    private Integer positive(com.fasterxml.jackson.databind.JsonNode n) {
        return n.isIntegralNumber() && n.canConvertToInt() && n.intValue()>0 ? n.intValue() : null;
    }
    private String state(String value) {
        return Set.of("SUCCESS","FAILED","RUNNING","SKIPPED").contains(value)?value:null;
    }
    List<Backup> backups(long since) {
        if (backup==null || backup.isBlank()) return List.of();
        List<Backup> rows=new ArrayList<>();
        try {
            Path file=Path.of(backup);
            if (!Files.isRegularFile(file,LinkOption.NOFOLLOW_LINKS)) return List.of();
            try (var in=Files.newInputStream(file)) {
                byte[] bytes=in.readNBytes(524289);
                if (bytes.length>524288) return List.of();
                var root=new ObjectMapper().readTree(bytes);
                if (!root.isArray()) return List.of();
                for (var row : root) {
                    long t=row.path("time").asLong();
                    if (t>=since && t<=System.currentTimeMillis()) rows.add(new Backup(t,state(row.path("status").asText()),
                        state(row.path("integrity").asText()),state(row.path("restoreTest").asText()),positive(row.path("frequencyHours")),positive(row.path("retentionDays"))));
                }
            }
        } catch (Exception unavailable) { return List.of(); }
        return rows.stream().sorted(Comparator.comparingLong(Backup::time).reversed()).limit(100).toList();
    }

    record Incident(String service,long start,Long end,String status) {}
    record Availability(long time,Double percent,int samples) {}
    void history(List<SistemOlcumleri.Sample> samples,long since,int minutes,Map<String,Object> out) {
        var p=politika();
        var limits=new TreeMap<>(this.limits);
        Map.of("cpu",p.cpu(),"ram",p.ram(),"disk",p.disk(),"5xx",p.hataOrani(),"p95",p.p95())
            .forEach((k,v) -> { if (v>0) limits.put(k,v.doubleValue()); });
        out.put("limits",limits);
        List<Incident> incidents=new ArrayList<>();
        List<Event> changes=new ArrayList<>();
        List<Event> alerts=new ArrayList<>();
        if (records.start>=since) changes.add(new Event(records.start,"INFO","LiftSafe","İzleme başladı",1));
        Map<String,Long> down=new HashMap<>();
        Map<String,String> previous=new HashMap<>();
        Map<String,Long> active=new HashMap<>();
        long last=0, width=Math.max(30000,minutes*60000L/120);
        int[] known=new int[120], up=new int[120];
        for (var sample : samples) {
            long time=sample.zaman();
            if (last>0 && time-last>60000) {
                down.forEach((k,v) -> incidents.add(new Incident(k,v,null,"Ölçüm kesildi")));
                down.clear();
                previous.clear();
                active.clear();
                changes.add(new Event(time,"INFO","LiftSafe","Ölçüm yeniden başladı",1));
            }
            last=time;
            boolean healthy=true, complete=true;
            for (var entry : sample.servisler().entrySet()) {
                String name=entry.getKey(), status=entry.getValue(), old=previous.put(name,status);
                boolean ok=status.equals("UP"), failed=status.equals("DOWN") || status.equals("OUT_OF_SERVICE");
                healthy &= ok;
                complete &= ok || failed;
                if (old!=null && !old.equals(status)) changes.add(new Event(time,ok?"INFO":"WARN",name,status,1));
                if (failed) down.putIfAbsent(name,time);
                else if (down.containsKey(name)) incidents.add(new Incident(name,down.remove(name),ok?time:null,ok?"Düzeldi":"Ölçüm kesildi"));
            }
            int index=(int)Math.min(119,(time-since)/width);
            if (complete) { known[index]++; if (healthy) up[index]++; }
            for (var limit : limits.entrySet()) {
                String key=limit.getKey();
                Double value=sample.degerler().get(key);
                if (key.equals("p95")) {
                    var total=new ApiOlcumleri.Stats();
                    sample.trafik().values().forEach(total::merge);
                    value=total.percentile(.95);
                }
                if (key.equals("5xx")) {
                    long calls=0,errors=0;
                    for (var stats : sample.trafik().values()) { calls+=stats.count; errors+=stats.errors; }
                    if (calls>0) value=100.0*errors/calls;
                }
                if (value!=null && value>=limit.getValue()) active.putIfAbsent(key,time);
                else active.remove(key);
            }
        }
        boolean fresh=last>System.currentTimeMillis()-90000;
        down.forEach((k,v) -> {
            incidents.add(new Incident(k,v,null,fresh?"Devam ediyor":"Ölçüm kesildi"));
            if (fresh) alerts.add(new Event(v,"ERROR",k,"Servis hazır değil",1));
        });
        if (fresh) active.forEach((k,v) -> alerts.add(new Event(v,"WARN",k,"Eşik ≥ "+limits.get(k)+(k.equals("p95")?" ms":"%"),1)));
        var series=new ArrayList<Availability>();
        for (int i=0;i<Math.min(120,minutes*60000L/width);i++)
            series.add(new Availability(since+i*width,known[i]==0?null:100.0*up[i]/known[i],known[i]));
        out.put("availability",series);
        out.put("alerts",alerts);
        out.put("incidents",incidents.stream().sorted(Comparator.comparingLong(Incident::start).reversed()).limit(100).toList());
        out.put("changes",changes.stream().sorted(Comparator.comparingLong(Event::time).reversed()).limit(100).toList());
    }

    @GetMapping("/operasyon")
    public ResponseEntity<?> operations(@RequestParam(defaultValue="60") int dakika) {
        long since=since(dakika);
        var result=new HashMap<String,Object>();
        long olayBaslangic=Math.max(since,System.currentTimeMillis()-86400000L*politika().olayGun());
        var security=new ArrayList<>(records.events(true,olayBaslangic));
        if (olayBaslangic<records.start && security.size()<200) {
            try {
                db.query("""
                    select zaman from hesap_hareketleri where islem='Başarısız giriş'
                    and zaman>=? and zaman<? order by zaman desc limit 200
                    """,rs -> { security.add(new Event(rs.getTimestamp(1).getTime(),"WARN","Oturum","Başarısız giriş",1)); },
                    new Timestamp(olayBaslangic),new Timestamp(records.start));
            } catch (RuntimeException ignored) { }
        }
        result.put("security",security.stream().limit(200).toList());
        result.put("companies",companies(since));
        result.put("backups",backups(since));
        result.put("backupConfigured",backup!=null && !backup.isBlank());

        result.put("jenkinsConfigured",configured("LIFTSAFE_JENKINS_URL"));
        result.put("githubConfigured",configured("LIFTSAFE_GITHUB_REPO"));
        result.put("webhookConfigured",configured("LIFTSAFE_GITHUB_HOOK_ID") && configured("LIFTSAFE_GITHUB_TOKEN"));
        result.put("appLogs",records.attached());
        result.put("storageTime",storage==null?null:storageTime);
        result.put("start",records.start);
        result.put("time",System.currentTimeMillis());
        history(source.read(since),since,dakika,result);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(result);
    }
}