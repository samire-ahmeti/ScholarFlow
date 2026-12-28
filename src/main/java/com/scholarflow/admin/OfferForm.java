package com.scholarflow.admin;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;

public record OfferForm(
    Long id,
    @NotBlank @Size(max=160) String title,
    @NotBlank @Size(max=80) String category,
    @NotBlank @Size(max=4000) String description,
    @NotNull @Positive @Digits(integer=10,fraction=2) BigDecimal amount,
    @NotNull @Positive Integer quota,
    @NotNull @org.springframework.format.annotation.DateTimeFormat(iso=org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
    @NotNull @org.springframework.format.annotation.DateTimeFormat(iso=org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME) LocalDateTime deadline
) {
    public static final ZoneId ZONE = ZoneId.of("Europe/Belgrade");
    boolean validDates(Instant now) {
        if (start == null || deadline == null) return false;
        var end = deadline.atZone(ZONE).toInstant();
        return end.isAfter(now) && end.isAfter(start.atZone(ZONE).toInstant());
    }
}
