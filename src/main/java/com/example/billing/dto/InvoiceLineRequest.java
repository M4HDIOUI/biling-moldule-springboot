package com.example.billing.dto;

import com.example.billing.model.VatRate;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record InvoiceLineRequest(
        @NotBlank String description,
        @Min(1) int quantity,
        @NotNull BigDecimal unitPriceHt,
        @NotNull VatRate vatRate
) {}
