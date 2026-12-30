package com.scholarflow.admin;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OfferService {
    private final OfferRepository offers;
    public OfferService(OfferRepository offers) { this.offers = offers; }
    public List<Map<String,Object>> list() { return offers.list(); }
    public List<Map<String,Object>> criteria() { return offers.criteria(); }

    public boolean save(OfferForm form, String email) {
        return form.validDates(Instant.now()) && offers.save(form,email)==1;
    }

    @Transactional
    public boolean change(long id, String action, Long criterion, String name, BigDecimal points) {
        if ("close".equals(action)) return offers.close(id)==1;
        if (!offers.lockDraft(id)) return false;
        return switch (action) {
            case "open" -> offers.open(id)==1;
            case "delete" -> offers.delete(id)==1;
            case "remove" -> criterion!=null && offers.remove(id,criterion)==1;
            case "add" -> name!=null && !name.isBlank() && name.length()<=120
                && points!=null && points.signum()>0 && points.scale()<=2
                && points.compareTo(new BigDecimal("999999.99"))<=0
                && offers.add(id,name.strip(),points)==1;
            default -> false;
        };
    }
}
