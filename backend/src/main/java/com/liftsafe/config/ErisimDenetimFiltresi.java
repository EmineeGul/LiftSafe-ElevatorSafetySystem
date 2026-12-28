package com.liftsafe.config;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.service.ErisimDenetimi;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

final class ErisimDenetimFiltresi extends OncePerRequestFilter {
    private final ErisimDenetimi denetim;
    ErisimDenetimFiltresi(ErisimDenetimi denetim) { this.denetim=denetim; }

    @Override
    protected void doFilterInternal(HttpServletRequest req,HttpServletResponse res,FilterChain chain)
            throws ServletException,IOException {
        var auth=SecurityContextHolder.getContext().getAuthentication();
        var kim=auth!=null && auth.getPrincipal() instanceof OturumBilgisi o ? o : null;
        String yol=req.getRequestURI().substring(req.getContextPath().length());
        if (!yol.startsWith("/api/") || yol.equals("/api/auth/giris") || req.getMethod().equals("OPTIONS")) {
            chain.doFilter(req,res);
            return;
        }
        boolean yazma=switch(req.getMethod()) {
            case "PUT","POST","PATCH","DELETE" -> true;
            default -> false;
        };
        boolean bitti=false;
        try {
            chain.doFilter(req,res);
            bitti=true;
        } finally {
            int durum=bitti ? res.getStatus() : 500;
            if (durum==401 || durum==403 || (kim!=null && yazma && durum>=400)) {
                denetim.ret(kim,durum,yol);
            }
        }
    }
}
