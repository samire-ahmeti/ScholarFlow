package com.scholarflow.student;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProfileForm(
    @NotBlank @Size(max=40) String studentNumber,
    @NotBlank @Size(max=120) String faculty,
    @NotBlank @Size(max=120) String studyProgram,
    @NotNull @DecimalMin("6") @DecimalMax("10") @Digits(integer=2,fraction=2) BigDecimal averageGrade
) {}
