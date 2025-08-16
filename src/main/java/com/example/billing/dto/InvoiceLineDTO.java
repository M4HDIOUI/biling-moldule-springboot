package com.example.billing.dto;

import com.example.billing.model.VatRate;

import java.math.BigDecimal;

public record InvoiceLineDTO(
        Long id,
        String description,
        int quantity,
        BigDecimal unitPriceHt,
        VatRate vatRate,
        BigDecimal lineTotalHt,
        BigDecimal lineTva,
        BigDecimal lineTtc
) {}
