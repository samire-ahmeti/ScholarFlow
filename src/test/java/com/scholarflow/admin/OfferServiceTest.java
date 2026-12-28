package com.scholarflow.admin;

import org.junit.jupiter.api.Test;
import java.time.*;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OfferServiceTest {
    private final OfferRepository repo = mock(OfferRepository.class);
    private final OfferService service = new OfferService(repo);

    @Test void rejectsReversedDates() {
        var start = LocalDateTime.of(2032,1,1,12,0);
        var form = new OfferForm(null,"Bursa","Meritë","Studime",BigDecimal.TEN,1,start,start.minusDays(1));
        assertFalse(form.validDates(Instant.EPOCH));
    }

    @Test void cannotDeleteNonDraft() {
        when(repo.lockDraft(2L)).thenReturn(false);
        assertFalse(service.change(2L,"delete",null,null,null));
        verify(repo,never()).delete(2L);
    }

    @Test void rejectsZeroPoints() {
        when(repo.lockDraft(2L)).thenReturn(true);
        assertFalse(service.change(2L,"add",null,"Mesatarja",BigDecimal.ZERO));
        verify(repo,never()).add(anyLong(),anyString(),any());
    }
}
