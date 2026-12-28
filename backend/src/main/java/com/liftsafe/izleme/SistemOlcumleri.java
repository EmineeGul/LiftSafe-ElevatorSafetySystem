package com.liftsafe.izleme;

import com.sun.management.OperatingSystemMXBean;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.boot.actuate.jdbc.DataSourceHealthIndicator;
import org.springframework.boot.availability.ApplicationAvailability;
import org.springframework.boot.availability.ReadinessState;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import oshi.SystemInfo;

import javax.sql.DataSource;
import java.io.File;
import java.lang.management.ManagementFactory;
import java.util.*;

@Service
@EnableScheduling
class SistemOlcumleri {
    record Sample(long zaman, Map<String,Double> degerler, Map<String,String> servisler,
                  Map<String,ApiOlcumleri.Stats> trafik) {}
    private final Deque<Sample> history = new ArrayDeque<>();
    private final ApiOlcumleri api;
    private final MeterRegistry registry;
    private final ApplicationAvailability availability;
    private final DataSourceHealthIndicator database;
    private long previousTime, received, sent;
    private Set<String> interfaces = Set.of();
    private SystemInfo system;

    SistemOlcumleri(ApiOlcumleri api, MeterRegistry registry, ApplicationAvailability availability, DataSource ds) {
        this.api = api;
        this.registry = registry;
        this.availability = availability;
        database = new DataSourceHealthIndicator(ds, "SELECT 1");
    }

    private void network(Map<String,Double> values) {
        try {
            if (system == null) system = new SystemInfo();
            long rx = 0, tx = 0;
            Set<String> names = new HashSet<>();
            for (var nic : system.getHardware().getNetworkIFs()) {
                if (!nic.updateAttributes() || nic.getBytesRecv() < 0 || nic.getBytesSent() < 0) continue;
                names.add(nic.getName());
                rx += nic.getBytesRecv();
                tx += nic.getBytesSent();
            }
            long now = System.nanoTime();
            if (!names.isEmpty() && names.equals(interfaces) && rx >= received && tx >= sent && now > previousTime) {
                values.put("gelen", (rx-received)*8000.0/(now-previousTime));
                values.put("giden", (tx-sent)*8000.0/(now-previousTime));
            }
            previousTime = now;
            interfaces = names;
            received = rx;
            sent = tx;
        } catch (RuntimeException | LinkageError unavailable) {
            interfaces = Set.of();
        }
    }

    private void gauge(Map<String,Double> values, String key, String name, double factor) {
        var gauge = registry.find(name).gauge();
        if (gauge == null) return;
        double value = gauge.value();
        if (Double.isFinite(value) && value >= 0) values.put(key, value * factor);
    }

    @org.springframework.beans.factory.annotation.Autowired
    private com.liftsafe.service.PlatformAyarServisi ayarlar;
    private long sonOlcum;

    @Scheduled(fixedDelay = 15000, initialDelay = 1000)
    void scheduled() {
        int seconds=30;
        try { seconds=ayarlar.politika().ek().metrikSn(); }
        catch (org.springframework.dao.DataAccessException ignored) { /* DB kesintisinde de ?l? */ }
        if (System.currentTimeMillis()-sonOlcum<seconds*1000L) return;
        sonOlcum=System.currentTimeMillis();
        collect();
    }

    void collect() {
        Map<String,Double> v = new HashMap<>();
        gauge(v,"cpu","system.cpu.usage",100);
        gauge(v,"jvmCpu","process.cpu.usage",100);
        gauge(v,"thread","jvm.threads.live",1);
        gauge(v,"uptime","process.uptime",1);
        gauge(v,"aktif","hikaricp.connections.active",1);
        gauge(v,"bos","hikaricp.connections.idle",1);
        gauge(v,"bekleyen","hikaricp.connections.pending",1);
        gauge(v,"limit","hikaricp.connections.max",1);
        if (ManagementFactory.getOperatingSystemMXBean() instanceof OperatingSystemMXBean os) {
            long total = os.getTotalMemorySize(), free = os.getFreeMemorySize();
            if (total > 0 && free >= 0 && total >= free) {
                v.put("ram",100.0*(total-free)/total);
                v.put("ramGb",(total-free)/1073741824.0);
            }
        }
        File disk = new File(".");
        long capacity = disk.getTotalSpace(), free = disk.getFreeSpace();
        if (capacity > 0 && free >= 0 && free <= capacity) {
            v.put("disk",100.0*(capacity-free)/capacity);
            v.put("diskGb",(capacity-free)/1073741824.0);
        }
        var memory = ManagementFactory.getMemoryMXBean();
        v.put("heap",memory.getHeapMemoryUsage().getUsed()/1048576.0);
        v.put("nonHeap",memory.getNonHeapMemoryUsage().getUsed()/1048576.0);
        var gc = ManagementFactory.getGarbageCollectorMXBeans();
        if (!gc.isEmpty()) {
            long count = 0, time = 0;
            for (var bean : gc) {
                long c = bean.getCollectionCount(), t = bean.getCollectionTime();
                if (c < 0 || t < 0) { count = -1; break; }
                count += c;
                time += t;
            }
            if (count >= 0) {
                v.put("gc",(double)count);
                v.put("gcMs",(double)time);
            }
        }
        network(v);
        var services = Map.of("Spring Boot", availability.getReadinessState() == ReadinessState.ACCEPTING_TRAFFIC ? "UP" : "OUT_OF_SERVICE",
            "PostgreSQL", database.getHealth(false).getStatus().getCode());
        var sample = new Sample(System.currentTimeMillis(),v,services,api.drain());
        synchronized (history) {
            history.addLast(sample);
            while (history.size() > 40320 || history.getFirst().zaman() <= sample.zaman()-604800000L) history.removeFirst();
        }
    }

    List<Sample> read(long since) {
        synchronized (history) {
            return history.stream().filter(s -> s.zaman() >= since).toList();
        }
    }
}
