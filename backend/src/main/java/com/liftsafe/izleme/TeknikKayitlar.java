package com.liftsafe.izleme;

import ch.qos.logback.classic.*;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.AppenderBase;
import com.liftsafe.dto.OturumBilgisi;
import jakarta.annotation.*;
import jakarta.servlet.http.*;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.*;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.*;
import java.util.*;

@Component
public class TeknikKayitlar implements WebMvcConfigurer {
    private static final String COMPANY = TeknikKayitlar.class.getName()+".company";
    private static final String BLOCK = TeknikKayitlar.class.getName()+".block";
    final long start = System.currentTimeMillis();
    record Event(long time,String level,String service,String kind,int count) {}
    private final Deque<Event> logs = new ArrayDeque<>(), security = new ArrayDeque<>();
    record Usage(long minute,long company,long calls,long nanos,long errors) {
        Usage add(Usage next) {
            return new Usage(next.minute,company,calls+next.calls,nanos+next.nanos,errors+next.errors);
        }
    }
    private record Key(long minute,long company) {}
    private final Map<Key,Usage> traffic = new LinkedHashMap<>();
    private final AppenderBase<ILoggingEvent> appender = new AppenderBase<>() {
        @Override protected void append(ILoggingEvent event) {
            if (!event.getLevel().isGreaterOrEqual(Level.WARN)) return;
            String name = event.getLoggerName();
            if (name.toLowerCase(Locale.ROOT).contains("audit")) return;
            String service = name.startsWith("com.zaxxer.hikari") ? "HikariCP" :
                name.startsWith("org.hibernate") ? "Hibernate" :
                name.startsWith("org.springframework") ? "Spring" :
                name.startsWith("com.liftsafe.") ? "LiftSafe" : null;
            if (service == null) return;
            // No raw messages, parameters, identifiers, MDC or stack traces leave the logger.
            String kind = "Uygulama kaydı";
            if (event.getThrowableProxy()!=null) {
                String type = event.getThrowableProxy().getClassName();
                kind = type.matches("[a-zA-Z0-9_.]+(Exception|Error)") ?
                    type.substring(type.lastIndexOf('.')+1) : "İstisna";
            }
            log(new Event(event.getTimeStamp(),event.getLevel().toString(),service,kind,1));
        }
    };
    @PostConstruct void init() {
        if (LoggerFactory.getILoggerFactory() instanceof LoggerContext ctx) {
            appender.setContext(ctx);
            appender.start();
            ctx.getLogger("ROOT").addAppender(appender);
        }
        log(new Event(start,"INFO","LiftSafe","İzleme başladı",1));
    }
    boolean attached() { return appender.isStarted(); }
    @PreDestroy void stop() {
        if (LoggerFactory.getILoggerFactory() instanceof LoggerContext ctx) ctx.getLogger("ROOT").detachAppender(appender);
        appender.stop();
    }

    public static void izolasyonEngeli() {
        var attributes = RequestContextHolder.getRequestAttributes();
        if (attributes instanceof ServletRequestAttributes a) a.getRequest().setAttribute(BLOCK,true);
    }
    @Override public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override public boolean preHandle(HttpServletRequest req,HttpServletResponse response,Object handler) {
                if (req.getUserPrincipal() instanceof Authentication auth &&
                    auth.getPrincipal() instanceof OturumBilgisi user && user.sirket()!=null &&
                    !user.roller().contains("SUPER_ADMIN")) req.setAttribute(COMPANY,user.sirket().id());
                return true;
            }
        }).addPathPatterns("/api/**");
    }

    synchronized void record(HttpServletRequest request,String path,String module,int status,long nanos) {
        long now = System.currentTimeMillis();
        String kind = null;
        if (Boolean.TRUE.equals(request.getAttribute(BLOCK))) kind = "Şirket izolasyonu";
        else if (Boolean.TRUE.equals(request.getAttribute("liftsafe.invalidJwt"))) kind = "Geçersiz JWT";
        else if (status==401 && path.equals("/api/auth/giris")) kind = "Başarısız giriş";
        else if (status==401 || status==403) kind = "Yetkisiz erişim";
        if (kind!=null) {
            security.addFirst(new Event(now,"WARN",module,kind,1));
            if (security.size()>3000) security.removeLast();
        }
        if (path.startsWith("/api/super-admin/sistem-izleme")) return;
        if (status>=400) log(new Event(now,status>=500?"ERROR":"WARN",module,"HTTP "+status,1));
        if (request.getAttribute(COMPANY) instanceof Long company) {
            long minute = now/60000;
            traffic.merge(new Key(minute,company),new Usage(minute,company,1,nanos,status>=500?1:0),Usage::add);
            if (traffic.size()>50000) traffic.remove(traffic.keySet().iterator().next());
        }
    }
    synchronized void log(Event event) {
        logs.addFirst(event);
        if (logs.size()>5000) logs.removeLast();
    }
    @org.springframework.scheduling.annotation.Scheduled(fixedDelay=60000)
    synchronized void expire() {
        long cutoff = System.currentTimeMillis()-604800000L;
        logs.removeIf(e -> e.time<cutoff);
        security.removeIf(e -> e.time<cutoff);
        traffic.keySet().removeIf(k -> k.minute<cutoff/60000);
    }
    synchronized List<Event> events(boolean secure,long since) {
        return (secure ? security : logs).stream().filter(e -> e.time>=since).toList();
    }
    synchronized Map<Long,Usage> usage(long since) {
        Map<Long,Usage> result = new TreeMap<>();
        for (var u : traffic.values()) if (u.minute>=since/60000) result.merge(u.company,u,Usage::add);
        return result;
    }
}