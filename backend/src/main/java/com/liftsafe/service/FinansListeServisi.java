package com.liftsafe.service;

import com.liftsafe.dto.OturumBilgisi;
import com.liftsafe.exception.AsansorApiException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
@Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
public class FinansListeServisi {
    public record Sorgu(Long sirketId,LocalDate baslangic,LocalDate bitis,int ay,String bolum,String ara,
                        String durum,int gun,String alan,int yon,int sayfa,int boyut) {}
    public record Sayfa(List<Map<String,Object>> kayitlar,int toplam,int sayfa,boolean yonetim) {}
    private final FinansServisi finans;
    private final JdbcTemplate db;
    private static final Locale TR=Locale.forLanguageTag("tr");
    public FinansListeServisi(FinansServisi finans,JdbcTemplate db) {
        this.finans=finans;
        this.db=db;
    }

    private static boolean dahil(String bolum,Map<String,Object> x,LocalDate ilk,LocalDate son,int gun) {
        boolean gecikti="Gecikti".equals(x.get("vadeDurumu"));
        return switch (bolum) {
            case "fatura" -> !gun(x,"tarih").isBefore(ilk);
            case "geciken","yas" -> gecikti;
            case "yaklasan" -> "Bekliyor".equals(x.get("vadeDurumu")) && !gun(x,"vade").isAfter(son.plusDays(gun));
            case "inceleme" -> Set.of("BEKLIYOR","BASARISIZ","REDDEDILDI").contains(x.get("durum"));
            case "odeme" -> true;
            default -> false;
        };
    }

    private static LocalDate gun(Map<String,Object> x,String k) {
        return ((java.sql.Date)x.get(k)).toLocalDate();
    }

    private static List<Map<String,Object>> yaslandir(List<Map<String,Object>> liste) {
        Map<Integer,Map<String,Object>> gruplar=new TreeMap<>();
        for (var x:liste) {
            int i=(int)Math.min(3,((long)x.get("gecikme")-1)/30);
            var grup=gruplar.computeIfAbsent(i,k->new HashMap<>(Map.of(
                "gecikme",k*30+1,"aralik",k==3?"91+ gün":(k*30+1)+"–"+(k*30+30)+" gün",
                "adet",0,"kalan",BigDecimal.ZERO)));
            grup.put("adet",(int)grup.get("adet")+1);
            grup.put("kalan",((BigDecimal)grup.get("kalan")).add((BigDecimal)x.get("kalan")));
        }
        return new ArrayList<>(gruplar.values());
    }

    private static int karsilastir(Object a,Object b) {
        if (a instanceof BigDecimal x && b instanceof BigDecimal y) return x.compareTo(y);
        if (a instanceof Number x && b instanceof Number y) return Long.compare(x.longValue(),y.longValue());
        return Objects.toString(a,"").toLowerCase(TR).compareTo(Objects.toString(b,"").toLowerCase(TR));
    }

    static List<Map<String,Object>> alacaklar(List<Map<String,Object>> veri,String bolum,LocalDate ilk,LocalDate son,int gun) {
        var liste=veri.stream().filter(x->dahil(bolum,x,ilk,son,gun)).toList();
        if (!"yas".equals(bolum)) return liste;
        for (var x:liste) x.put("gecikme",ChronoUnit.DAYS.between(gun(x,"vade"),son));
        return yaslandir(liste);
    }

    @SuppressWarnings("unchecked")
    public Sayfa liste(OturumBilgisi o,Sorgu q) {
        PlatformSirketServisi.yetki(o);
        if (q.bolum()==null || !Set.of("fatura","odeme","geciken","yas","yaklasan","inceleme").contains(q.bolum())
                || !Set.of(7,15,30).contains(q.gun()) || q.sayfa()<1 || !Set.of(10,25,50).contains(q.boyut())
                || q.alan()==null || !Set.of("ad","numara","belge","tarih","vade","tutar","alinan","kalan","durum",
                    "gecikme","adet","yontem","referans","donem","vergi","vergi_orani","vadeDurumu").contains(q.alan())
                || (q.yon()!=1 && q.yon()!=-1) || (q.ara()!=null && q.ara().length()>120))
            throw new AsansorApiException(BAD_REQUEST,"Liste seçeneklerini kontrol edin.");
        boolean odeme=Set.of("odeme","inceleme").contains(q.bolum());
        var son=q.bitis()==null?LocalDate.now(java.time.ZoneId.of("Europe/Istanbul")):q.bitis();
        var veri=(List<Map<String,Object>>)finans.oku(o,q.sirketId(),q.baslangic(),son,q.ay(),odeme?"odemeler":"faturalar");
        var ilk=q.baslangic()==null?son.withDayOfMonth(1).minusMonths(q.ay()-1):q.baslangic();
        var ara=Objects.toString(q.ara(),"").strip().toLowerCase(TR);
        List<Map<String,Object>> liste=new ArrayList<>();
        for (var x:veri) {
            if (!dahil(q.bolum(),x,ilk,son,q.gun())) continue;
            if (q.durum()!=null && !q.durum().isBlank() && !q.durum().equals(x.get("durum"))
                    && !q.durum().equals(x.get("vadeDurumu"))) continue;
            if (!ara.isEmpty() && x.values().stream().noneMatch(v->Objects.toString(v,"").toLowerCase(TR).contains(ara))) continue;
            if (!odeme) x.put("gecikme","Gecikti".equals(x.get("vadeDurumu"))?ChronoUnit.DAYS.between(gun(x,"vade"),son):0L);
            liste.add(x);
        }
        if ("yas".equals(q.bolum())) liste=yaslandir(liste);
        liste.sort((a,b)->q.yon()*karsilastir(a.get(q.alan()),b.get(q.alan())));
        int sayfa=Math.min(q.sayfa(),Math.max(1,(liste.size()+q.boyut()-1)/q.boyut()));
        int bas=(sayfa-1)*q.boyut();
        var kayitlar=liste.subList(bas,Math.min(bas+q.boyut(),liste.size()));
        boolean hazir=Boolean.TRUE.equals(db.queryForObject("select to_regclass('finans_dekont') is not null",Boolean.class));
        if (hazir && odeme) {
            var ids=kayitlar.stream().map(x->x.get("belge").toString()).filter(n->n.startsWith("ODM-"))
                .map(n->Long.valueOf(n.substring(4))).toList();
            if (!ids.isEmpty()) {
                String sql="select sirket_id,odeme_id,mime from finans_dekont where odeme_id in ("+
                    String.join(",",Collections.nCopies(ids.size(),"?"))+") and sirket_id=coalesce(?::bigint,sirket_id)";
                var args=new ArrayList<Long>(ids);
                args.add(q.sirketId());
                for (var d:db.queryForList(sql,args.toArray()))
                    for (var x:kayitlar)
                        if (x.get("kod").equals("LS-"+d.get("sirket_id")) && x.get("belge").equals("ODM-"+d.get("odeme_id")))
                            x.put("dekont",x.get("belge")+"."+switch((String)d.get("mime")) {
                                case "application/pdf" -> "pdf";
                                case "image/png" -> "png";
                                default -> "jpg";
                            });
            }
        }
        return new Sayfa(kayitlar,liste.size(),sayfa,hazir);
    }
}
