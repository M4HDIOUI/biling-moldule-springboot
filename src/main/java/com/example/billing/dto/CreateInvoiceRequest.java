package com.example.billing.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.util.List;

public record CreateInvoiceRequest(
        @NotNull Long clientId,
        @NotNull LocalDate date,
        @NotEmpty List<@Valid InvoiceLineRequest> lines
) {}
