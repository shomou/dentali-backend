package com.dentali.dentali_rest.citas.dto;

import java.time.OffsetDateTime;

import jakarta.validation.constraints.NotNull;

public record ReagendarCitaDTO(
    @NotNull OffsetDateTime inicio,
    OffsetDateTime fin
) {

}
