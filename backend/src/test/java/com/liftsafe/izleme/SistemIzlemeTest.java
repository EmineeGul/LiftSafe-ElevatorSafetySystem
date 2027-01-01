package com.liftsafe.izleme;

import com.fasterxml.jackson.databind.*;
import com.liftsafe.dto.OturumBilgisi;
import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.mock.web.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.HandlerInterceptor;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SistemIzlemeTest {
    private final ObjectMapper json = new ObjectMapper();
    private final TeknikKayitlar records = new TeknikKayitlar();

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
}