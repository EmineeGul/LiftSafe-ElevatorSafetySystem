package com.liftsafe.unit.service;

import com.liftsafe.dto.*;
import com.liftsafe.entity.*;
import com.liftsafe.repository.AsansorRepository;
import com.liftsafe.service.AsansorServisi;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class AsansorArsivSorguTest extends ArsivTestVerisi {
    @Mock AsansorRepository repo;
    @Mock EntityManager em;
    AsansorServisi servis;

    @BeforeEach
    void hazirla() {
        servis = new AsansorServisi(repo, em, SAAT);
    }

    @Test
    @DisplayName("Boş arşiv varsayılan tarih sırası ve sıfır sayaçlarla döner")
    void bosArsivVarsayilanlari() {
        var sayfa = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "arsivTarihi").and(Sort.by("id")));
        when(repo.findAll(ArgumentMatchers.<Specification<Asansor>>any(), eq(sayfa))).thenReturn(Page.empty(sayfa));
        var sonuc = servis.arsiv(oturum, new Arsiv.Sorgu(null,null,null,null,null,null,null,null));
        assertEquals(new Arsiv.Liste(List.of(), 0, 0, 0, 0), sonuc);
    }
}
