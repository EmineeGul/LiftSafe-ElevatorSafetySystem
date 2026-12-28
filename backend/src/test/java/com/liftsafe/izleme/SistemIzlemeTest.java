package com.liftsafe.izleme;

import com.fasterxml.jackson.databind.*;
import com.liftsafe.dto.OturumBilgisi;
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.nio.file.attribute.FileTime;
import java.util.*;
import javax.sql.DataSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.*;
import org.springframework.http.server.observation.ServerRequestObservationContext;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.HandlerInterceptor;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SistemIzlemeTest {
    private final ObjectMapper json = new ObjectMapper();
    private final TeknikKayitlar records = new TeknikKayitlar();
    private final SistemOlcumleri source = mock(SistemOlcumleri.class);
    private final long now = System.currentTimeMillis();
    private OperasyonController controller(Map<String,String> options) {
        return new OperasyonController(source,records,mock(DataSource.class),options);
    }
    private SistemOlcumleri.Sample sample(long t,String state,Map<String,Double> values) {
        return new SistemOlcumleri.Sample(t,values,Map.of("Spring Boot","UP","PostgreSQL",state),Map.of());
    }

    @Test void eskiVeEksikOlcumSaglikliSayilmaz() {
        var api = new SistemIzlemeController(source);
        when(source.read(anyLong())).thenReturn(List.of(sample(now-120000,"UP",Map.of())));
        assertEquals(204,api.report(15,"mevcut").getStatusCode().value());
        when(source.read(anyLong())).thenReturn(List.of(sample(now,"UNKNOWN",Map.of())));
        var report = api.report(15,"mevcut").getBody();
        assertEquals("UNKNOWN",report.saglik());
        assertNull(report.son().get("cpu"));
        assertNull(report.api().p95());
        assertNull(report.api().hataOrani());
    }

    @Test void apiGozlemiModulVeYuzdelikleriBirlestirir() {
        var metrics = new ApiOlcumleri(records);
        for (int code : List.of(200,403,503)) {
            var req = new MockHttpServletRequest("GET","/api/arizalar/123");
            var res = new MockHttpServletResponse();
            res.setStatus(code);
            var ctx = new ServerRequestObservationContext(req,res);
            metrics.onStart(ctx);
            metrics.onStop(ctx);
        }
        var first = metrics.drain();
        assertTrue(metrics.drain().isEmpty());
        var extra = new ApiOlcumleri.Stats();
        extra.add(100000000,200);
        when(source.read(anyLong())).thenReturn(List.of(
            new SistemOlcumleri.Sample(now-30000,Map.of(),Map.of("DB","UP"),first),
            new SistemOlcumleri.Sample(now,Map.of(),Map.of("DB","DOWN"),Map.of("Arızalar",extra))));
        var r = new SistemIzlemeController(source).report(60,"mevcut").getBody();
        assertEquals("DOWN",r.saglik());
        var stats = r.moduller().get("Arızalar");
        assertEquals(4,stats.adet());
        assertEquals(25.0,stats.hataOrani());
        assertEquals(2L,stats.durumlar().get(200));
        assertTrue(stats.p50()<=stats.p95() && stats.p95()<=stats.p99());
        assertTrue(stats.ortalama()>=25 && stats.p99()>=100);
    }

    @Test void sirketKimligiYalnizDogrulanmisOturumdanAlinir() throws Exception {
        class Registry extends InterceptorRegistry {
            HandlerInterceptor first() { return (HandlerInterceptor)getInterceptors().get(0); }
        }
        var registry = new Registry();
        records.addInterceptors(registry);
        for (long id : List.of(1L,2L,3L)) {
            var req = new MockHttpServletRequest("GET","/api/bakimlar");
            req.addHeader("X-Company-Id","999");
            var user = new OturumBilgisi(id,"","","",List.of(id==3?"SUPER_ADMIN":"SIRKET_ADMIN"),
                new OturumBilgisi.SirketBilgisi(id,""));
            req.setUserPrincipal(UsernamePasswordAuthenticationToken.authenticated(user,null,List.of()));
            registry.first().preHandle(req,new MockHttpServletResponse(),this);
            records.record(req,req.getRequestURI(),"Bakımlar",id==1?500:200,id*1000000);
        }
        var usage = records.usage(0);
        assertEquals(Set.of(1L,2L),usage.keySet());
        assertEquals(1,usage.get(1L).errors());
        assertEquals(0,usage.get(2L).errors());
        assertEquals(2000000,usage.get(2L).nanos());
    }

    @Test void guvenlikOlaylariVeMaskeleme() throws Exception {
        var req = new MockHttpServletRequest();
        req.addHeader("Authorization","Bearer gizliTestDegeri");
        records.record(req,"/api/auth/giris","Oturum",401,1);
        records.record(req,"/api/profil","Profil",403,1);
        req.setAttribute("liftsafe.invalidJwt",true);
        records.record(req,"/api/profil","Profil",401,1);
        org.springframework.web.context.request.RequestContextHolder.setRequestAttributes(
            new org.springframework.web.context.request.ServletRequestAttributes(req));
        try { TeknikKayitlar.izolasyonEngeli(); }
        finally { org.springframework.web.context.request.RequestContextHolder.resetRequestAttributes(); }
        records.record(req,"/api/super-admin/sirketler","Platform",403,1);
        assertEquals(List.of("Şirket izolasyonu","Geçersiz JWT","Yetkisiz erişim","Başarısız giriş"),
            records.events(true,0).stream().map(TeknikKayitlar.Event::kind).toList());
        assertFalse(json.writeValueAsString(records.events(true,0)).contains("gizliTestDegeri"));
    }

    @Test void logMesajiVeAuditDisaridaKalir() throws Exception {
        records.init();
        try {
            var logger = (ch.qos.logback.classic.Logger)org.slf4j.LoggerFactory.getLogger("com.liftsafe.izleme.test");
            var app = ((ch.qos.logback.classic.Logger)org.slf4j.LoggerFactory.getLogger("ROOT")).iteratorForAppenders();
            var event = new ch.qos.logback.classic.spi.LoggingEvent(getClass().getName(),logger,
                ch.qos.logback.classic.Level.ERROR,"gizliTestDegeri",new IllegalStateException("gizliTestDegeri"),null);
            while (app.hasNext()) {
                var sink = app.next();
                if (sink.getClass().getEnclosingClass()!=TeknikKayitlar.class) continue;
                sink.doAppend(event);
                event.setLoggerName("com.liftsafe.audit");
                sink.doAppend(event);
            }
            var events=records.events(false,0);
            assertEquals(2,events.size());
            assertEquals("IllegalStateException",events.get(0).kind());
            assertFalse(json.writeValueAsString(events).contains("gizliTestDegeri"));
        } finally { records.stop(); }
    }

    @Test void teknikLogFiltreSayfaVeGruplama() {
        for (int i=0;i<12;i++) records.log(new TeknikKayitlar.Event(now+i,"ERROR","API","HTTP 500",1));
        records.log(new TeknikKayitlar.Event(now,"WARN","API","HTTP 401",1));
        records.log(new TeknikKayitlar.Event(now,"ERROR","DB","SQL",1));
        var c=controller(Map.of());
        JsonNode page=json.valueToTree(c.logs(60,"ERROR","API",false,1).getBody());
        assertEquals(12,page.get("total").asInt());
        assertEquals(2,page.get("rows").size());
        JsonNode grouped=json.valueToTree(c.logs(60,"ERROR","API",true,0).getBody());
        assertEquals(1,grouped.get("rows").size());
        assertEquals(12,grouped.at("/rows/0/count").asInt());
    }

    @Test void esikTekrariKesintiVeOlcumBosluklari() {
        var c=controller(Map.of("LIFTSAFE_ALERT_CPU","80","LIFTSAFE_ALERT_RAM","101"));
        var out=new HashMap<String,Object>();
        c.history(List.of(sample(now-150000,"DOWN",Map.of()),sample(now-30000,"UP",Map.of("cpu",80.0)),
            sample(now,"UP",Map.of("cpu",90.0))),now-900000,15,out);
        JsonNode data=json.valueToTree(out);
        assertEquals(1,data.get("alerts").size());
        assertEquals(now-30000,data.at("/alerts/0/time").asLong());
        assertTrue(data.at("/availability/0/percent").isNull());
        assertEquals("Ölçüm kesildi",data.at("/incidents/0/status").asText());
        assertTrue(data.at("/incidents/0/end").isNull());
        c.history(List.of(sample(now,"UP",Map.of("cpu",79.0))),now-900000,15,out);
        assertTrue(((List<?>)out.get("alerts")).isEmpty());
    }

    @Test void yedekButunlukVeGeriYuklemeBagimsiz(@TempDir Path dir) throws Exception {
        Path file=dir.resolve("backup.json");
        var c=controller(Map.of("LIFTSAFE_BACKUP_STATUS_FILE",file.toString()));
        assertTrue(c.backups(0).isEmpty());
        Files.writeString(file,"""
            [{"time":%d,"status":"SUCCESS","integrity":"FAILED","restoreTest":"SKIPPED"},
             {"time":%d,"status":"SUCCESS","integrity":"bilinmiyor"}]
            """.formatted(now,now-1000));
        var rows=c.backups(0);
        assertEquals("SUCCESS",rows.get(0).status());
        assertEquals("FAILED",rows.get(0).integrity());
        assertEquals("SKIPPED",rows.get(0).restoreTest());
        assertNull(rows.get(1).integrity());
        assertNull(rows.get(1).restoreTest());
        assertEquals(1,c.backups(now).size());
    }
    @Test void xmlSonSinifRaporuVeKapsam(@TempDir Path root) throws Exception {
        var old=Files.createDirectories(root.resolve("surefire-reports")).resolve("TEST-A.xml");
        Files.writeString(old,"<testsuite name='A'><testcase><failure/></testcase></testsuite>");
        Files.setLastModifiedTime(old,FileTime.fromMillis(now-60000));
        var dir=Files.createDirectories(root.resolve("failsafe-reports"));
        Files.writeString(dir.resolve("TEST-A.xml"),"<testsuite name='A'><testcase/><testcase><skipped/></testcase></testsuite>");
        Files.writeString(dir.resolve("TEST-BIT.xml"),"<testsuite name='BIT'><testcase><error/></testcase></testsuite>");
        Files.writeString(dir.resolve("TEST-CE2E.xml"),"<testsuite name='CE2E'><testcase/></testsuite>");
        Files.writeString(Files.createDirectories(root.resolve("site/jacoco")).resolve("jacoco.xml"),"""
            <report><package><counter type="LINE" covered="1" missed="0"/></package>
             <counter type="LINE" covered="3" missed="1"/><counter type="BRANCH" covered="1" missed="1"/>
             <counter type="METHOD" covered="0" missed="0"/></report>
            """);
        JsonNode result=json.valueToTree(KaliteRaporu.local(root));
        assertEquals(1,result.at("/groups/Birim/passed").intValue());
        assertEquals(0,result.at("/groups/Birim/failed").asInt(-1));
        assertEquals(1,result.at("/groups/Birim/skipped").intValue());
        assertEquals(1,result.at("/groups/Entegrasyon/failed").intValue());
        assertEquals(1,result.at("/groups/Selenium/passed").intValue());
        assertEquals(75,result.at("/coverage/LINE").intValue());
        assertEquals(50,result.at("/coverage/BRANCH").intValue());
        assertTrue(result.at("/coverage/METHOD").isMissingNode());
    }

    private CiVerileri.Client client(CiVerileri.Transport transport) {
        return new CiVerileri.Client("https://mock.invalid/","",System.nanoTime()+8000000000L,transport);
    }

    @Test void baglantiHatasiVeZamanAsimiBasariSayilmaz() throws Exception {
        var broken=client(uri -> { throw new ConnectException(); });
        assertNull(CiVerileri.jenkins(broken));
        assertEquals(Map.of(),CiVerileri.github(broken,"a/b","1",true));
        var socket=mock(HttpURLConnection.class);
        when(socket.getResponseCode()).thenThrow(new SocketTimeoutException());
        var slow=client(uri -> socket);
        assertNull(CiVerileri.jenkins(slow));
        assertEquals(Map.of(),CiVerileri.github(slow,"a/b","",false));
        verify(socket,times(2)).setReadTimeout(intThat(i -> i>0 && i<=1500));
        verify(socket,times(2)).disconnect();
        var expired=new CiVerileri.Client("https://mock.invalid/","",System.nanoTime()-1,uri -> fail("Süre doldu"));
        assertThrows(IOException.class,() -> expired.get("data",10));
    }

    private HttpURLConnection response(String data) throws IOException {
        var http=mock(HttpURLConnection.class);
        when(http.getResponseCode()).thenReturn(200);
        when(http.getInputStream()).thenReturn(new ByteArrayInputStream(data.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        return http;
    }

    @Test void jenkinsBuildTestDeployVeTekilKosu() {
        var mockClient=client(uri -> response(switch(uri.getPath()) {
            case "/api/json" -> """
                {"builds":[{"number":7,"result":"FAILURE"},{"number":7},{"number":6,"result":"SUCCESS"}]}
                """;
            case "/7/testReport/api/json" -> """
                {"passCount":2,"failCount":0,"skipCount":1}
                """;
            case "/7/wfapi/describe" -> """
                {"stages":[{"name":"Backend paketini oluştur","status":"SUCCESS"},
                 {"name":"Frontend üretim derlemesini oluştur","status":"SUCCESS"},{"name":"Deploy","status":"FAILED"}]}
                """;
            default -> "{}";
        }));
        JsonNode result=json.valueToTree(CiVerileri.jenkins(mockClient));
        assertEquals(2,result.get("rows").size());
        assertEquals(50,result.get("rate").asInt());
        assertEquals("SUCCESS",result.at("/rows/0/build").asText());
        assertEquals("SKIPPED",result.at("/rows/0/test").asText());
        assertEquals("FAILED",result.at("/rows/0/deploy").asText());
        assertTrue(result.at("/rows/1/deploy").isMissingNode());
        assertTrue(result.at("/rows/1/test").isMissingNode());
    }

    @Test void webhookTeslimiVeDepoAyriDogrulanir() {
        var client=new CiVerileri.Client("https://mock.invalid/repos/a/b","",System.nanoTime()+8000000000L,uri -> response(switch(uri.getPath()) {
            case "/repos/a/b" -> "{\"full_name\":\"a/b\"}";
            case "/repos/a/b/hooks/1" -> "{\"active\":true,\"secret\":\"private-value\"}";
            default -> "[{\"status_code\":502,\"delivered_at\":\"2026-01-01T00:00:00Z\"}]";
        }));
        JsonNode data=json.valueToTree(CiVerileri.github(client,"a/b","1",true));
        assertEquals("a/b",data.get("repo").asText());
        assertTrue(data.get("active").asBoolean());
        assertEquals(502,data.get("code").asInt());
        assertFalse(data.toString().contains("private-value"));
    }
}