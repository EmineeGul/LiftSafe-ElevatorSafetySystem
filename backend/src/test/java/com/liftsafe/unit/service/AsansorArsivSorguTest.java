package com.liftsafe.unit.service;

import com.liftsafe.dto.*;
import com.liftsafe.entity.*;
import com.liftsafe.entity.Asansor.Neden;
import com.liftsafe.exception.AsansorApiException;
import com.liftsafe.repository.AsansorRepository;
import com.liftsafe.service.AsansorServisi;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.*;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import jakarta.persistence.criteria.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class AsansorArsivSorguTest extends ArsivTestVerisi {
    @Mock AsansorRepository repo;
    @Mock EntityManager em;
    AsansorServisi servis;

    @BeforeEach
    void hazirla() {
        servis = new AsansorServisi(repo, em, SAAT);
    }

    @Captor ArgumentCaptor<Specification<Asansor>> filtre;
    @Mock Root<Asansor> kok;
    @Mock CriteriaBuilder cb;
    @Mock Path<Sirket> firma;
    @Mock Path<Long> firmaId;
    @Mock Path<OffsetDateTime> tarih;
    @Mock Path<OffsetDateTime> son;
    @Mock Path<Neden> neden;
    @Mock Path<String> aramaAlani;

    private void kapsamHazirla() {
        when(kok.<Sirket>get("sirket")).thenReturn(firma);
        when(firma.<Long>get("id")).thenReturn(firmaId);
        when(kok.<OffsetDateTime>get("arsivTarihi")).thenReturn(tarih);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    @DisplayName("Arşiv filtresi oturum şirketi, gün, neden, kaçışlı arama ve süreyi birleştirir")
    void arsivKosullariVeSayfaAktarilir(boolean doldu) {
        var sorgu = new Arsiv.Sorgu(" İŞ%_ ", GUN, Neden.DEVIR, doldu, "kod", "asc", 2, 5);
        var sayfa = PageRequest.of(2, 5, Sort.by("kod").and(Sort.by("id")));
        arsivHazirla(doldu ? 0 : 1);
        when(repo.findAll(ArgumentMatchers.<Specification<Asansor>>any(), eq(sayfa)))
                .thenReturn(new PageImpl<>(List.of(kayit), sayfa, 11));
        when(repo.countBySirket_IdAndArsivTarihiIsNotNull(SIRKET)).thenReturn(18L);
        when(repo.countBySirket_IdAndSilmeTarihiLessThanEqual(SIRKET, AN)).thenReturn(6L);

        var liste = servis.arsiv(oturum, sorgu);

        assertEquals(11, liste.toplam());
        assertEquals(3, liste.sayfaSayisi());
        assertEquals(18, liste.arsivlenen());
        assertEquals(6, liste.dolmus());
        assertEquals(12, liste.arsivlenen() - liste.dolmus());
        var satir = liste.kayitlar().get(0);
        assertEquals("Arşivlenmiş", satir.kayitDurumu());
        assertEquals(ID, satir.id());
        assertEquals(3, satir.surum());
        assertThat(satir.arsiv()).extracting("tarih","neden","aciklama","kullanici","silmeTarihi","doldu")
                .containsExactly(AN, "Bakım hizmeti başka firmaya geçti", "Firma değişti", "Ada Test", AN.plusDays(doldu ? 0 : 1), doldu);
        assertFalse(satir.arsiv().silme().uygun());

        // Gerçek Specification çalışır. Criteria çağrıları SQL yürütmeden incelenir.
        verify(repo).findAll(filtre.capture(), eq(sayfa));
        kapsamHazirla();
        when(kok.<OffsetDateTime>get("silmeTarihi")).thenReturn(son);
        when(kok.<Neden>get("arsivNedeni")).thenReturn(neden);
        var alanlar = List.of("kod", "ad", "bina", "adres", "il", "ilce");
        for (String alan : alanlar) when(kok.<String>get(alan)).thenReturn(aramaAlani);
        var sirketKosulu = mock(Predicate.class);
        var arsivKosulu = mock(Predicate.class);
        when(cb.equal(firmaId, SIRKET)).thenReturn(sirketKosulu);
        when(cb.isNotNull(tarih)).thenReturn(arsivKosulu);

        filtre.getValue().toPredicate(kok, null, cb);

        var kosullar = ArgumentCaptor.forClass(Predicate[].class);
        verify(cb).and(kosullar.capture());
        assertThat(kosullar.getValue()).hasSize(7).contains(sirketKosulu, arsivKosulu);
        verify(cb).equal(neden, Neden.DEVIR);
        verify(cb).greaterThanOrEqualTo(tarih, OffsetDateTime.parse("2024-02-29T00:00:00+03:00"));
        verify(cb).lessThan(tarih, OffsetDateTime.parse("2024-03-01T00:00:00+03:00"));
        for (String alan : alanlar) verify(kok).get(alan);
        verify(cb, times(6)).like(any(), eq("%is!%!_%"), eq('!'));
        if (doldu) verify(cb).lessThanOrEqualTo(son, AN);
        else verify(cb).greaterThan(son, AN);
    }

    @Test
    @DisplayName("Normal liste oturum şirketinde yalnızca arşiv tarihi boş kayıtları ister")
    void operasyonArsiviDislar() {
        var sorgu = new AsansorListeSorgusu(null,null,null,null,null,null,null,null,null,null,null,null);
        when(repo.findAll(ArgumentMatchers.<Specification<Asansor>>any(), any(Pageable.class))).thenReturn(Page.empty());
        servis.listele(oturum, sorgu);
        verify(repo).findAll(filtre.capture(), any(Pageable.class));
        kapsamHazirla();
        var firmaKosulu = mock(Predicate.class);
        var normal = mock(Predicate.class);
        when(cb.equal(firmaId, SIRKET)).thenReturn(firmaKosulu);
        when(cb.isNull(tarih)).thenReturn(normal);
        filtre.getValue().toPredicate(kok, null, cb);
        verify(cb).and(new Predicate[]{firmaKosulu, normal});
    }

    @Test
    @DisplayName("Boş arşiv varsayılan tarih sırası ve sıfır sayaçlarla döner")
    void bosArsivVarsayilanlari() {
        var sayfa = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "arsivTarihi").and(Sort.by("id")));
        when(repo.findAll(ArgumentMatchers.<Specification<Asansor>>any(), eq(sayfa))).thenReturn(Page.empty(sayfa));
        var sonuc = servis.arsiv(oturum, new Arsiv.Sorgu(null,null,null,null,null,null,null,null));
        assertEquals(new Arsiv.Liste(List.of(), 0, 0, 0, 0), sonuc);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 10000})
    @DisplayName("Desteklenmeyen arşiv yılı sorgu çalıştırmadan reddedilir")
    void gecersizYilReddedilir(int yil) {
        var sorgu = new Arsiv.Sorgu(null, LocalDate.of(yil, 1, 1), null,null,null,null,null,null);
        var hata = assertThrows(AsansorApiException.class, () -> servis.arsiv(oturum, sorgu));
        assertEquals(HttpStatus.BAD_REQUEST, hata.getDurum());
        verifyNoInteractions(repo);
    }

    @Test
    @DisplayName("Arşivlenmiş asansörün geçmişi aynı şirket ve İstanbul gün sınırlarıyla okunur")
    void arsivGecmisiOkunur() {
        arsivHazirla(365);
        when(repo.findByIdAndSirket_Id(ID, SIRKET)).thenReturn(Optional.of(kayit));
        var satir = new AsansorGecmisYaniti.Satir(1L, AN, "Asansör arşivlendi", "Ada Test", "Firma değişti");
        var ilk = GUN.atStartOfDay(SAAT.getZone()).toOffsetDateTime();
        when(repo.gecmis(ID, SIRKET, satir.tur(), ilk, ilk.plusDays(1), PageRequest.of(0,10)))
                .thenReturn(new PageImpl<>(List.of(satir)));
        var sonuc = servis.gecmis(oturum, ID, satir.tur(), GUN, GUN, 0);
        assertThat(sonuc.kayitlar()).containsExactly(satir);
        verifyNoInteractions(em);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    @DisplayName("Panel şirketin operasyon ve bakım sayaçlarını arşiv sayısından ayrı aktarır")
    void panelSayaclariAyriKalir(boolean bos) {
        var sayac = mock(AsansorRepository.Sayaclar.class);
        when(repo.sayaclar(SIRKET, GUN, GUN.plusDays(7))).thenReturn(sayac);
        if (!bos) {
            when(sayac.getToplam()).thenReturn(8L);
            when(sayac.getAktif()).thenReturn(6L);
            when(sayac.getGeciken()).thenReturn(2L);
            when(sayac.getYaklasan()).thenReturn(1L);
            when(repo.countBySirket_IdAndArsivTarihiIsNotNull(SIRKET)).thenReturn(4L);
        }
        var sonuc = servis.istatistikler(oturum);
        assertEquals(bos ? 0 : 8, sonuc.toplam());
        assertEquals(bos ? 0 : 6, sonuc.aktif());
        assertEquals(bos ? 0 : 4, sonuc.arsivlenen());
        assertEquals(bos ? 0 : 2, sonuc.geciken());
        assertEquals(bos ? 0 : 1, sonuc.yaklasan());
        verify(repo).konumlar(SIRKET);
        verify(repo).countBySirket_IdAndArsivTarihiIsNotNull(SIRKET);
    }
}
