package com.liftsafe.izleme;

import com.fasterxml.jackson.databind.*;
import javax.xml.stream.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

final class KaliteRaporu {
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final List<String> TYPES = List.of("LINE","BRANCH","METHOD");
    private static final Set<String> GROUPS = Set.of("Birim","Entegrasyon","Selenium");
    record Suite(String name,String group,long time,int passed,int failed,int skipped) {}
    record Counts(int passed,int failed,int skipped,long time) {
        Counts plus(Counts other) {
            return new Counts(passed+other.passed,failed+other.failed,skipped+other.skipped,Math.max(time,other.time));
        }
    }

    static String group(String name) {
        if (name.contains(".e2e.") || name.endsWith("E2E")) return "Selenium";
        return name.contains(".integration.") || name.endsWith("IT") ? "Entegrasyon" : "Birim";
    }

    private static byte[] read(Path path) throws IOException {
        if (!Files.isRegularFile(path,LinkOption.NOFOLLOW_LINKS) || Files.size(path)>8388608) throw new IOException();
        return Files.readAllBytes(path);
    }

    static Object local() {
        Path root = Path.of(System.getenv().getOrDefault("LIFTSAFE_QUALITY_TARGET",
            Files.isDirectory(Path.of("backend/target")) ? "backend/target" : "target"));
        return local(root);
    }

    static Object local(Path root) {
        var latest = new HashMap<String,Suite>();
        var coverage = new HashMap<String,Double>();
        long stamp = 0;
        // quality.py already filters missing sources and retains one report per suite.
        try {
            Path page = root.resolve("site/quality-dashboard/index.html");
            String html = new String(read(page),java.nio.charset.StandardCharsets.UTF_8);
            String marker = "const data=";
            int start = html.indexOf(marker)+marker.length();
            JsonNode data = JSON.readTree(html.substring(start,html.indexOf('\n',start)));
            for (var suite : data.path("suites")) {
                String name = suite.path("name").asText(), group = suite.path("group").asText();
                if (!GROUPS.contains(group) || name.isBlank()) continue;
                int[] totals = new int[4];
                for (var test : suite.path("tests")) {
                    int status = test.path(1).asInt();
                    if (status>=1 && status<=3) totals[status]++;
                }
                long time = Math.round(suite.path("time").asDouble()*1000);
                latest.put(name,new Suite(name,group,time,totals[1],totals[2],totals[3]));
            }
            for (int i=0;i<3;i++) {
                var pair = data.path("counts").path(i);
                percent(coverage,TYPES.get(i),pair.path(0).asLong(-1),pair.path(1).asLong(-1));
            }
            stamp = Files.getLastModifiedTime(page).toMillis();
        } catch (IOException | RuntimeException ignored) { }
        for (String dir : List.of("surefire-reports","failsafe-reports")) {
            try (var paths = Files.newDirectoryStream(root.resolve(dir),"TEST-*.xml")) {
                int remaining = 500;
                for (Path p : paths) {
                    if (--remaining < 0) break;
                    try {
                        long time = Files.getLastModifiedTime(p).toMillis();
                        String file = p.getFileName().toString();
                        var prior = latest.get(file.substring(5,file.length()-4));
                        if (prior != null && prior.time >= time) continue;
                        Suite suite = junit(read(p),time);
                        latest.merge(suite.name,suite,(a,b) -> a.time >= b.time ? a : b);
                    } catch (Exception ignored) { }
                }
            } catch (IOException ignored) { }
        }
        var groups = new TreeMap<String,Counts>();
        for (var s : latest.values()) {
            groups.merge(s.group,new Counts(s.passed,s.failed,s.skipped,s.time),Counts::plus);
        }
        try {
            var file = root.resolve("site/jacoco/jacoco.xml");
            var xml = coverage(read(file));
            coverage.clear();
            coverage.putAll(xml);
            stamp = Files.getLastModifiedTime(file).toMillis();
        } catch (Exception ignored) { }
        return Map.of("groups",groups,"coverage",coverage,"time",stamp);
    }

    private static XMLStreamReader reader(byte[] bytes) throws XMLStreamException {
        var f = XMLInputFactory.newFactory();
        f.setProperty(XMLInputFactory.SUPPORT_DTD,false);
        f.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES,false);
        return f.createXMLStreamReader(new ByteArrayInputStream(bytes));
    }

    private static Suite junit(byte[] bytes,long time) throws XMLStreamException {
        var r = reader(bytes);
        String name = null;
        int passed=0,failed=0,skipped=0,status=0;
        while (r.hasNext()) {
            int event = r.next();
            if (event == XMLStreamConstants.START_ELEMENT) {
                switch (r.getLocalName()) {
                    case "testsuite" -> name = r.getAttributeValue(null,"name");
                    case "testcase" -> status = 1;
                    case "failure","error" -> status = 2;
                    case "skipped" -> status = 3;
                }
            } else if (event == XMLStreamConstants.END_ELEMENT && r.getLocalName().equals("testcase")) {
                if (status==1) passed++;
                if (status==2) failed++;
                if (status==3) skipped++;
            }
        }
        r.close();
        return new Suite(name,group(name),time,passed,failed,skipped);
    }

    private static void percent(Map<String,Double> data,String type,long covered,long missed) {
        if (TYPES.contains(type) && covered>=0 && missed>=0 && covered+missed>0)
            data.put(type,100.0*covered/(covered+missed));
    }

    static Map<String,Double> coverage(byte[] bytes) throws XMLStreamException {
        var data = new HashMap<String,Double>();
        var r = reader(bytes);
        int depth = 0;
        while (r.hasNext()) {
            int event = r.next();
            if (event == XMLStreamConstants.START_ELEMENT && ++depth==2 && r.getLocalName().equals("counter"))
                percent(data,r.getAttributeValue(null,"type"),Long.parseLong(r.getAttributeValue(null,"covered")),
                    Long.parseLong(r.getAttributeValue(null,"missed")));
            if (event == XMLStreamConstants.END_ELEMENT) depth--;
        }
        r.close();
        return data;
    }
}