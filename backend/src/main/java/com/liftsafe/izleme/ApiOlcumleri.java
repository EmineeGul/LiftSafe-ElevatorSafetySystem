package com.liftsafe.izleme;

import io.micrometer.observation.ObservationHandler;
import org.springframework.http.server.observation.ServerRequestObservationContext;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
class ApiOlcumleri implements ObservationHandler<ServerRequestObservationContext> {
    private final TeknikKayitlar records;
    ApiOlcumleri(TeknikKayitlar records) { this.records=records; }
    private static final Object START = new Object();
    private static final Map<String,String> MODULES = Map.of(
        "auth","Oturum", "arizalar","Arızalar", "asansorler","Asansörler",
        "bakimlar","Bakımlar", "denetimler","Denetimler", "profil","Profil",
        "sirket-admin","Şirket yönetimi", "super-admin","Platform");
    private Map<String, Stats> current = new HashMap<>();

    @Override public boolean supportsContext(io.micrometer.observation.Observation.Context context) {
        return context instanceof ServerRequestObservationContext;
    }

    @Override public void onStart(ServerRequestObservationContext context) {
        context.put(START, System.nanoTime());
    }

    @Override public void onStop(ServerRequestObservationContext context) {
        Long start = context.get(START);
        var request = context.getCarrier();
        var response = context.getResponse();
        if (start == null || request == null || response == null) return;
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (!path.startsWith("/api/")) return;
        String module = MODULES.getOrDefault(path.split("/", 4)[2], "Diğer");
        long elapsed = System.nanoTime() - start;
        records.record(request,path,module,response.getStatus(),elapsed);
        if (path.startsWith("/api/super-admin/sistem-izleme")) return;
        synchronized (this) {
            current.computeIfAbsent(module, k -> new Stats()).add(elapsed, response.getStatus());
        }
    }

    synchronized Map<String, Stats> drain() {
        var result = current;
        current = new HashMap<>();
        return result;
    }

    record Summary(long adet, Double ortalama, Double p50, Double p95, Double p99,
                   Map<Integer,Long> durumlar, Double hataOrani) {}

    static class Stats {
        long count, nanos, errors;
        final Map<Integer,Long> codes = new TreeMap<>();
        // Sparse logarithmic buckets, eight steps per doubling, merged before quantiles.
        final Map<Integer,Long> buckets = new TreeMap<>();
        void add(long elapsed, int status) {
            count++;
            nanos += elapsed;
            if (status >= 500) errors++;
            codes.merge(status, 1L, Long::sum);
            int bin = (int)Math.ceil(8 * Math.log(Math.max(1, elapsed)) / Math.log(2));
            buckets.merge(bin, 1L, Long::sum);
        }
        void merge(Stats s) {
            count += s.count;
            nanos += s.nanos;
            errors += s.errors;
            s.codes.forEach((k,v) -> codes.merge(k,v,Long::sum));
            s.buckets.forEach((k,v) -> buckets.merge(k,v,Long::sum));
        }
        Double percentile(double q) {
            long rank = (long)Math.ceil(count * q);
            for (var entry : buckets.entrySet()) {
                rank -= entry.getValue();
                if (rank <= 0) return Math.pow(2,entry.getKey()/8.0) / 1e6;
            }
            return null;
        }
        Summary summary() {
            return new Summary(count, count == 0 ? null : nanos/1e6/count,
                percentile(.5), percentile(.95), percentile(.99), codes,
                count == 0 ? null : errors*100.0/count);
        }
    }
}
