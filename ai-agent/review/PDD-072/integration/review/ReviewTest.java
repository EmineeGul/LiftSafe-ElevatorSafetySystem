package com.liftsafe.service;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.mock.web.MockMultipartFile;
import com.liftsafe.exception.AsansorApiException;
class ReviewTest {
    @Test void integrationBoundary() throws Exception {
        var file = new MockMultipartFile("upload", "proof.pdf", "application/pdf", "%PDF-1.4 payload %%EOF".getBytes(java.nio.charset.StandardCharsets.US_ASCII));
        var error = assertThrows(AsansorApiException.class, () -> DosyaBicimi.dogrula(file.getOriginalFilename(), file.getBytes(), true));
        assertEquals(415, error.getDurum().value());
    }
}
