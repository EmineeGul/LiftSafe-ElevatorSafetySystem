package com.liftsafe.izleme;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

@RestController
@RequestMapping("/api/super-admin/sistem-izleme")
public class SistemIzlemeController {
    private final SistemOlcumleri source;
    public SistemIzlemeController(SistemOlcumleri source) { this.source = source; }

    record Point(long zaman, Map<String,Double> degerler) {}
    record Report(long zaman, long baslangic, Map<String,String> servisler, String saglik,
                  Map<String,Double> son, ApiOlcumleri.Summary api,
                  Map<String,ApiOlcumleri.Summary> moduller, List<Point> seri) {}

    @GetMapping
    public ResponseEntity<Report> report(@RequestParam(defaultValue="60") int dakika,
                                         @RequestParam(defaultValue="mevcut") String ortam) {
        if (!"mevcut".equals(ortam) || !Set.of(15,60,1440,10080).contains(dakika))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        long now = System.currentTimeMillis();
        var samples = source.read(now - dakika * 60000L);
        if (samples.isEmpty() || samples.get(samples.size()-1).zaman() < now-90000)
            return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();
        var latest = samples.get(samples.size()-1);
        var modules = new TreeMap<String,ApiOlcumleri.Stats>();
        var points = new ArrayList<Point>();
        int step = (samples.size()+119)/120;
        for (int i=0; i<samples.size(); i+=step) {
            var window = new ApiOlcumleri.Stats();
            int end = Math.min(samples.size(),i+step);
            for (var sample : samples.subList(i,end)) {
                sample.trafik().forEach((name,stats) -> {
                    modules.computeIfAbsent(name,k -> new ApiOlcumleri.Stats()).merge(stats);
                    window.merge(stats);
                });
            }
            var last = samples.get(end-1);
            var values = new HashMap<>(last.degerler());
            if (window.count > 0) {
                values.put("ortalama",window.nanos/1e6/window.count);
                values.put("p95",window.percentile(.95));
            }
            points.add(new Point(last.zaman(),values));
        }
        var total = new ApiOlcumleri.Stats();
        var summaries = new TreeMap<String,ApiOlcumleri.Summary>();
        modules.forEach((name,stats) -> {
            total.merge(stats);
            summaries.put(name,stats.summary());
        });
        var states = latest.servisler().values();
        String health = states.stream().allMatch("UP"::equals) ? "UP" :
            states.contains("DOWN") || states.contains("OUT_OF_SERVICE") ? "DOWN" : "UNKNOWN";
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(
            new Report(latest.zaman(),samples.get(0).zaman(),latest.servisler(),health,
                latest.degerler(),total.summary(),summaries,points));
    }
}
