package com.codeit.hr_bank.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;

public record CursorPageRequest(
        @Positive
        Long idAfter,

        String cursor,

        @Min(1)
        @Max(100)
        int size,

        String sortField,

        String sortDirection
) {
}